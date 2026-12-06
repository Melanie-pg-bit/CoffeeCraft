package coffeecraft.persistencia;

import coffeecraft.modelo.Catalogo;
import coffeecraft.modelo.Pedido;
import coffeecraft.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Pasa los datos de la aplicación a la base de datos y viceversa. Cada operación es una
 * transacción: o se guarda todo o no se guarda nada (rollback si algo falla).
 */
public class SincronizadorBD {
    private static final String[] TABLAS = {"cliente", "grano", "agregado", "pedido", "bebida", "bebida_agregado"};

    private final ConexionBD conexion;
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();

    public SincronizadorBD(ConexionBD conexion) {
        this.conexion = conexion;
    }

    /** Crea las tablas que falten (no borra nada). */
    public void crearTablas() throws SQLException {
        try (Connection c = conexion.abrir()) {
            EsquemaBD.crear(c);
        }
    }

    /** Borra las tablas y las crea vacías. */
    public void reiniciarTablas() throws SQLException {
        try (Connection c = conexion.abrir()) {
            EsquemaBD.reiniciar(c);
        }
    }

    /** Reemplaza el contenido de la base de datos por los datos de la aplicación. */
    public String guardarTodo(List<Usuario> usuarios, Catalogo catalogo) throws SQLException {
        int clientes = 0;
        int pedidos = 0;
        try (Connection c = conexion.abrir()) {
            EsquemaBD.crear(c);
            c.setAutoCommit(false);
            try {
                try (Statement st = c.createStatement()) { // primero lo que depende de otras tablas
                    st.executeUpdate("DELETE FROM bebida_agregado");
                    st.executeUpdate("DELETE FROM bebida");
                    st.executeUpdate("DELETE FROM pedido");
                    st.executeUpdate("DELETE FROM cliente");
                }
                catalogoDAO.guardar(c, catalogo);
                for (Usuario u : usuarios) {
                    clienteDAO.insertar(c, u);
                    clientes++;
                }
                for (Usuario u : usuarios) {
                    for (Pedido p : u.verHistorial()) {
                        pedidoDAO.insertar(c, p, u.getId());
                        pedidos++;
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
        return clientes + " cliente(s) y " + pedidos + " pedido(s) guardados en la base de datos.";
    }

    /** Lee clientes con sus pedidos desde la base de datos. No modifica nada de la aplicación. */
    public List<Usuario> cargarTodo(Catalogo catalogo) throws SQLException {
        List<Usuario> usuarios;
        try (Connection c = conexion.abrir()) {
            usuarios = clienteDAO.listar(c);
            for (Usuario u : usuarios) {
                for (Pedido p : pedidoDAO.listarPorCliente(c, u.getId(), catalogo)) {
                    u.registrarPedido(p);
                }
            }
        }
        return new ArrayList<>(usuarios);
    }

    /** Cantidad de filas de cada tabla, una línea por tabla (tabla = 0 si todavía no existe). */
    public String resumen() throws SQLException {
        StringBuilder sb = new StringBuilder();
        try (Connection c = conexion.abrir()) {
            for (String tabla : TABLAS) {
                sb.append(String.format("%-16s", tabla));
                try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM " + tabla);
                     ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    sb.append(rs.getInt(1)).append(" fila(s)\n");
                } catch (SQLException e) {
                    sb.append("no existe\n");
                    if (!c.getAutoCommit()) {
                        c.rollback();
                    }
                }
            }
        }
        return sb.toString();
    }
}