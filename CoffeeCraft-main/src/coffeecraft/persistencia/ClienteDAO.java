package coffeecraft.persistencia;

import coffeecraft.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (objeto de acceso a datos) de la tabla cliente. Cada método recibe la conexión,
 * así varios DAO pueden compartir una transacción. Siempre usa PreparedStatement.
 */
public class ClienteDAO {

    public void insertar(Connection c, Usuario u) throws SQLException {
        String sql = "INSERT INTO cliente (id, nombre, email, telefono, direccion) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, u.getId());
            ps.setString(2, u.getNombre());
            ps.setString(3, vacioANulo(u.getEmail()));
            ps.setString(4, vacioANulo(u.getTelefono()));
            ps.setString(5, vacioANulo(u.getDireccion()));
            ps.executeUpdate();
        }
    }

    /** @return true si el cliente existía y se actualizó */
    public boolean actualizar(Connection c, Usuario u) throws SQLException {
        String sql = "UPDATE cliente SET nombre = ?, email = ?, telefono = ?, direccion = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, vacioANulo(u.getEmail()));
            ps.setString(3, vacioANulo(u.getTelefono()));
            ps.setString(4, vacioANulo(u.getDireccion()));
            ps.setInt(5, u.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Borra al cliente; sus pedidos y bebidas se borran solos (ON DELETE CASCADE). */
    public boolean eliminar(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM cliente WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Devuelve el cliente sin su historial, o null si no existe. */
    public Usuario buscarPorId(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, nombre, email, telefono, direccion FROM cliente WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? aUsuario(rs) : null;
            }
        }
    }

    /** Busca clientes cuyo nombre contenga el texto (LIKE), sin distinguir mayúsculas. */
    public List<Usuario> buscarPorNombre(Connection c, String texto) throws SQLException {
        String sql = "SELECT id, nombre, email, telefono, direccion FROM cliente "
                + "WHERE LOWER(nombre) LIKE ? ORDER BY nombre";
        List<Usuario> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + texto.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(aUsuario(rs));
                }
            }
        }
        return lista;
    }

    public List<Usuario> listar(Connection c) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, nombre, email, telefono, direccion FROM cliente ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(aUsuario(rs));
            }
        }
        return lista;
    }

    public int contar(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM cliente");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static Usuario aUsuario(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("id"), rs.getString("nombre"),
                nuloAVacio(rs.getString("email")), nuloAVacio(rs.getString("telefono")),
                nuloAVacio(rs.getString("direccion")));
    }

    /** En la BD un dato que falta se guarda como NULL, no como texto vacío. */
    static String vacioANulo(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s;
    }

    static String nuloAVacio(String s) {
        return s == null ? "" : s;
    }
}