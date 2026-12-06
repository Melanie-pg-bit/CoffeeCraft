package coffeecraft.persistencia;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas SELECT de ejemplo (JOIN, GROUP BY, HAVING, ORDER BY, LIKE, BETWEEN...) y un ejecutor
 * que devuelve cualquier resultado como columnas + filas, para mostrarlo en una tabla.
 */
public class ConsultasBD {
    public static final int MAXIMO_FILAS = 500;

    private ConsultasBD() {
    }

    /** Una consulta con nombre y una explicación de qué técnica de SQL usa. */
    public static class Consulta {
        public final String nombre;
        public final String tecnica;
        public final String sql;

        Consulta(String nombre, String tecnica, String sql) {
            this.nombre = nombre;
            this.tecnica = tecnica;
            this.sql = sql;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    /** Resultado de una consulta. */
    public static class Resultado {
        public final String[] columnas;
        public final List<Object[]> filas;

        Resultado(String[] columnas, List<Object[]> filas) {
            this.columnas = columnas;
            this.filas = filas;
        }
    }

    public static final Consulta[] EJEMPLOS = {
        new Consulta("1. Todos los clientes", "SELECT básico con ORDER BY",
            "SELECT id, nombre, email, telefono\nFROM cliente\nORDER BY nombre"),

        new Consulta("2. Pedidos con el nombre del cliente", "INNER JOIN entre 2 tablas",
            "SELECT p.id AS pedido, c.nombre AS cliente, p.fecha, p.estado\n"
            + "FROM pedido p\nINNER JOIN cliente c ON c.id = p.id_cliente\nORDER BY p.id DESC"),

        new Consulta("3. Gasto por cliente", "JOIN de 3 tablas + GROUP BY + SUM + ORDER BY",
            "SELECT c.nombre AS cliente, COUNT(DISTINCT p.id) AS pedidos, SUM(b.precio) AS gastado\n"
            + "FROM cliente c\nINNER JOIN pedido p ON p.id_cliente = c.id\n"
            + "INNER JOIN bebida b ON b.id_pedido = p.id\n"
            + "GROUP BY c.nombre\nORDER BY gastado DESC"),

        new Consulta("4. Bebidas vendidas por tipo", "Funciones de grupo: COUNT, SUM, AVG, MIN, MAX",
            "SELECT tipo, COUNT(*) AS cantidad, SUM(precio) AS total,\n"
            + "       ROUND(AVG(precio), 2) AS promedio, MIN(precio) AS minimo, MAX(precio) AS maximo\n"
            + "FROM bebida\nGROUP BY tipo\nORDER BY cantidad DESC"),

        new Consulta("5. Clientes con bebida promedio mayor a S/ 12", "GROUP BY + HAVING",
            "SELECT c.nombre AS cliente, ROUND(AVG(b.precio), 2) AS promedio_bebida\n"
            + "FROM cliente c\nINNER JOIN pedido p ON p.id_cliente = c.id\n"
            + "INNER JOIN bebida b ON b.id_pedido = p.id\n"
            + "GROUP BY c.nombre\nHAVING AVG(b.precio) > 12\nORDER BY promedio_bebida DESC"),

        new Consulta("6. Granos más usados", "JOIN + GROUP BY con 2 columnas",
            "SELECT g.nombre AS grano, g.origen, COUNT(*) AS veces\n"
            + "FROM bebida b\nINNER JOIN grano g ON g.nombre = b.grano\n"
            + "GROUP BY g.nombre, g.origen\nORDER BY veces DESC"),

        new Consulta("7. Agregados más pedidos (tabla N a N)", "JOIN a través de bebida_agregado",
            "SELECT a.nombre AS agregado, a.categoria, SUM(ba.cantidad) AS veces\n"
            + "FROM bebida_agregado ba\nINNER JOIN agregado a ON a.nombre = ba.agregado\n"
            + "GROUP BY a.nombre, a.categoria\nORDER BY veces DESC, a.nombre\nLIMIT 5"),

        new Consulta("8. Pedidos por atender", "WHERE con IN",
            "SELECT id, id_cliente, fecha, estado\nFROM pedido\n"
            + "WHERE estado IN ('PENDIENTE', 'EN_PREPARACION')\nORDER BY fecha"),

        new Consulta("9. Clientes que aún no han pedido", "LEFT JOIN + IS NULL",
            "SELECT c.id, c.nombre\nFROM cliente c\nLEFT JOIN pedido p ON p.id_cliente = c.id\n"
            + "WHERE p.id IS NULL"),

        new Consulta("10. Clientes con correo @correo.com", "LIKE con comodín %",
            "SELECT nombre, email\nFROM cliente\nWHERE email LIKE '%@correo.com'\nORDER BY nombre"),

        new Consulta("11. Bebidas entre S/ 10 y S/ 14", "BETWEEN",
            "SELECT id, tipo, tamano, precio\nFROM bebida\nWHERE precio BETWEEN 10 AND 14\nORDER BY precio"),

        new Consulta("12. Tamaños distintos vendidos", "DISTINCT",
            "SELECT DISTINCT tamano\nFROM bebida\nORDER BY tamano")
    };

    /** Solo se permiten consultas de lectura: una única sentencia que empiece con SELECT. */
    public static boolean esSoloLectura(String sql) {
        if (sql == null) {
            return false;
        }
        String s = sql.trim();
        while (s.endsWith(";")) {
            s = s.substring(0, s.length() - 1).trim();
        }
        return s.toLowerCase().startsWith("select") && !s.contains(";");
    }

    public static Resultado ejecutar(ConexionBD conexion, String sql) throws SQLException {
        if (!esSoloLectura(sql)) {
            throw new SQLException("Solo se permiten consultas SELECT (una sola sentencia).");
        }
        try (Connection c = conexion.abrir(); Statement st = c.createStatement()) {
            st.setMaxRows(MAXIMO_FILAS);
            try (ResultSet rs = st.executeQuery(sql)) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                String[] columnas = new String[n];
                for (int i = 0; i < n; i++) {
                    columnas[i] = md.getColumnLabel(i + 1);
                }
                List<Object[]> filas = new ArrayList<>();
                while (rs.next()) {
                    Object[] fila = new Object[n];
                    for (int i = 0; i < n; i++) {
                        Object v = rs.getObject(i + 1);
                        if (v instanceof BigDecimal) {
                            v = ((BigDecimal) v).setScale(2, RoundingMode.HALF_UP).toPlainString();
                        }
                        fila[i] = v == null ? "NULL" : v.toString();
                    }
                    filas.add(fila);
                }
                return new Resultado(columnas, filas);
            }
        }
    }
}