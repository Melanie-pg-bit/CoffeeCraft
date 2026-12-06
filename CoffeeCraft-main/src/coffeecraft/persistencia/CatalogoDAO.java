package coffeecraft.persistencia;

import coffeecraft.modelo.Agregado;
import coffeecraft.modelo.Catalogo;
import coffeecraft.modelo.Grano;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Guarda en la base de datos los granos y agregados del catálogo (las bebidas los referencian). */
public class CatalogoDAO {

    /** Vacía y vuelve a llenar las tablas grano y agregado. Antes deben estar vacías bebida y bebida_agregado. */
    public int guardar(Connection c, Catalogo catalogo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM agregado")) {
            ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM grano")) {
            ps.executeUpdate();
        }
        int total = 0;
        String sqlGrano = "INSERT INTO grano (nombre, origen, precio_extra, tiempo_extra) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sqlGrano)) {
            for (Grano g : catalogo.getGranos()) {
                ps.setString(1, g.getNombre());
                ps.setString(2, g.getOrigen());
                ps.setDouble(3, g.getPrecioExtra());
                ps.setInt(4, g.getTiempoExtra());
                ps.executeUpdate();
                total++;
            }
        }
        String sqlAgregado = "INSERT INTO agregado (nombre, categoria, precio, tiempo) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sqlAgregado)) {
            for (Agregado a : catalogo.getAgregados()) {
                ps.setString(1, a.getNombre());
                ps.setString(2, a.getCategoria());
                ps.setDouble(3, a.calcularPrecio());
                ps.setInt(4, a.calcularTiempo());
                ps.executeUpdate();
                total++;
            }
        }
        return total;
    }
}
