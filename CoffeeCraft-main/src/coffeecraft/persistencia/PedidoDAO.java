package coffeecraft.persistencia;

import coffeecraft.modelo.Agregado;
import coffeecraft.modelo.Bebida;
import coffeecraft.modelo.Catalogo;
import coffeecraft.modelo.Descuento;
import coffeecraft.modelo.DescuentoFrecuente;
import coffeecraft.modelo.EstadoPedido;
import coffeecraft.modelo.Grano;
import coffeecraft.modelo.Pedido;
import coffeecraft.modelo.SinDescuento;
import coffeecraft.modelo.Tamano;
import coffeecraft.modelo.Temperatura;
import coffeecraft.modelo.TipoBebida;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO de pedidos. Un pedido ocupa varias tablas: pedido, bebida y bebida_agregado,
 * por eso insertar() se debe llamar dentro de una transacción (commit / rollback).
 */
public class PedidoDAO {

    /** Inserta el pedido con todas sus bebidas y agregados. */
    public void insertar(Connection c, Pedido p, int idCliente) throws SQLException {
        double pct = 0;
        Descuento d = p.getDescuento();
        if (d instanceof DescuentoFrecuente) {
            pct = ((DescuentoFrecuente) d).getPorcentaje();
        }
        String sqlPedido = "INSERT INTO pedido (id, id_cliente, fecha, estado, descuento_pct) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sqlPedido)) {
            ps.setInt(1, p.getId());
            ps.setInt(2, idCliente);
            ps.setTimestamp(3, new Timestamp(p.getFecha().getTime()));
            ps.setString(4, p.getEstado().name());
            ps.setDouble(5, pct);
            ps.executeUpdate();
        }
        for (Bebida b : p.getBebidas()) {
            insertarBebida(c, b, p.getId());
        }
    }

    private void insertarBebida(Connection c, Bebida b, int idPedido) throws SQLException {
        int idBebida = siguienteIdBebida(c);
        String sql = "INSERT INTO bebida (id, id_pedido, tipo, tamano, temperatura, grano, valor_extra, precio, tiempo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBebida);
            ps.setInt(2, idPedido);
            ps.setString(3, b.getTipo().name());
            ps.setString(4, b.getTamano().name());
            ps.setString(5, b.getTemperatura().name());
            ps.setString(6, b.getGrano().getNombre());
            ps.setInt(7, b.getExtra());
            ps.setDouble(8, b.calcularPrecio());
            ps.setInt(9, b.calcularTiempo());
            ps.executeUpdate();
        }
        // Cuenta cuántas veces se repite cada agregado: la tabla guarda (bebida, agregado, cantidad)
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (Agregado a : b.getAgregados()) {
            Integer n = cantidades.get(a.getNombre());
            cantidades.put(a.getNombre(), n == null ? 1 : n + 1);
        }
        String sqlAg = "INSERT INTO bebida_agregado (id_bebida, agregado, cantidad) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sqlAg)) {
            for (Map.Entry<String, Integer> e : cantidades.entrySet()) {
                ps.setInt(1, idBebida);
                ps.setString(2, e.getKey());
                ps.setInt(3, e.getValue());
                ps.executeUpdate();
            }
        }
    }

    private int siguienteIdBebida(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM bebida");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Cambia solo el estado de un pedido. @return true si el pedido existía */
    public boolean actualizarEstado(Connection c, int idPedido, EstadoPedido estado) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE pedido SET estado = ? WHERE id = ?")) {
            ps.setString(1, estado.name());
            ps.setInt(2, idPedido);
            return ps.executeUpdate() > 0;
        }
    }

    /** Borra el pedido; sus bebidas se borran solas (ON DELETE CASCADE). */
    public boolean eliminar(Connection c, int idPedido) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM pedido WHERE id = ?")) {
            ps.setInt(1, idPedido);
            return ps.executeUpdate() > 0;
        }
    }

    /** Reconstruye los pedidos de un cliente (con sus bebidas y agregados) a partir de las tablas. */
    public List<Pedido> listarPorCliente(Connection c, int idCliente, Catalogo catalogo) throws SQLException {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT id, fecha, estado, descuento_pct FROM pedido WHERE id_cliente = ? ORDER BY id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double pct = rs.getDouble("descuento_pct");
                    Descuento d = pct > 0 ? new DescuentoFrecuente(pct) : new SinDescuento();
                    Pedido p = new Pedido(rs.getInt("id"), d, new java.util.Date(rs.getTimestamp("fecha").getTime()));
                    cargarBebidas(c, p, catalogo);
                    // las bebidas se agregan mientras está PENDIENTE; el estado real se pone al final
                    p.cambiarEstado(EstadoPedido.valueOf(rs.getString("estado")));
                    pedidos.add(p);
                }
            }
        }
        return pedidos;
    }

    private void cargarBebidas(Connection c, Pedido p, Catalogo catalogo) throws SQLException {
        String sql = "SELECT id, tipo, tamano, temperatura, grano, valor_extra FROM bebida WHERE id_pedido = ? ORDER BY id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Grano g = catalogo.getGrano(rs.getString("grano"));
                    if (g == null) {
                        throw new SQLException("El grano \"" + rs.getString("grano") + "\" no está en el catálogo.");
                    }
                    Bebida b = TipoBebida.valueOf(rs.getString("tipo")).crear(
                            Tamano.valueOf(rs.getString("tamano")),
                            Temperatura.valueOf(rs.getString("temperatura")),
                            g, rs.getInt("valor_extra"));
                    cargarAgregados(c, b, rs.getInt("id"), catalogo);
                    p.agregarBebida(b);
                }
            }
        }
    }

    private void cargarAgregados(Connection c, Bebida b, int idBebida, Catalogo catalogo) throws SQLException {
        String sql = "SELECT agregado, cantidad FROM bebida_agregado WHERE id_bebida = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBebida);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Agregado a = catalogo.getAgregado(rs.getString("agregado"));
                    if (a == null) {
                        throw new SQLException("El agregado \"" + rs.getString("agregado") + "\" no está en el catálogo.");
                    }
                    for (int i = 0; i < rs.getInt("cantidad"); i++) {
                        b.agregarAgregado(a);
                    }
                }
            }
        }
    }
}