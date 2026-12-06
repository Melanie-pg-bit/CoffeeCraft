package coffeecraft.persistencia;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Sentencias DDL (CREATE / DROP TABLE) de la base de datos de CoffeeCraft.
 * Son las mismas que el script bd/01_esquema.sql; están escritas en SQL estándar
 * para que funcionen igual en PostgreSQL y en MySQL.
 *
 * Relaciones:  cliente 1-N pedido   |   pedido 1-N bebida   |   bebida N-N agregado (tabla bebida_agregado)
 *              grano 1-N bebida
 */
public class EsquemaBD {

    /** Orden de creación: primero las tablas que no dependen de otras. */
    static final String[] CREAR = {
        "CREATE TABLE IF NOT EXISTS cliente ("
            + "id INT NOT NULL, "
            + "nombre VARCHAR(100) NOT NULL, "
            + "email VARCHAR(100), "
            + "telefono VARCHAR(30), "
            + "direccion VARCHAR(150), "
            + "PRIMARY KEY (id))",

        "CREATE TABLE IF NOT EXISTS grano ("
            + "nombre VARCHAR(40) NOT NULL, "
            + "origen VARCHAR(40) NOT NULL, "
            + "precio_extra DECIMAL(6,2) NOT NULL CHECK (precio_extra >= 0), "
            + "tiempo_extra INT NOT NULL CHECK (tiempo_extra >= 0), "
            + "PRIMARY KEY (nombre))",

        "CREATE TABLE IF NOT EXISTS agregado ("
            + "nombre VARCHAR(40) NOT NULL, "
            + "categoria VARCHAR(20) NOT NULL, "
            + "precio DECIMAL(6,2) NOT NULL CHECK (precio >= 0), "
            + "tiempo INT NOT NULL CHECK (tiempo >= 0), "
            + "PRIMARY KEY (nombre))",

        "CREATE TABLE IF NOT EXISTS pedido ("
            + "id INT NOT NULL, "
            + "id_cliente INT NOT NULL, "
            + "fecha TIMESTAMP NOT NULL, "
            + "estado VARCHAR(20) NOT NULL "
            + "CHECK (estado IN ('PENDIENTE', 'EN_PREPARACION', 'LISTO', 'ENTREGADO')), "
            + "descuento_pct DECIMAL(5,2) NOT NULL CHECK (descuento_pct BETWEEN 0 AND 100), "
            + "PRIMARY KEY (id), "
            + "FOREIGN KEY (id_cliente) REFERENCES cliente (id) ON DELETE CASCADE)",

        "CREATE TABLE IF NOT EXISTS bebida ("
            + "id INT NOT NULL, "
            + "id_pedido INT NOT NULL, "
            + "tipo VARCHAR(20) NOT NULL "
            + "CHECK (tipo IN ('ESPRESSO', 'LATTE', 'CAPPUCCINO', 'AMERICANO', 'FRAPPE')), "
            + "tamano VARCHAR(10) NOT NULL, "
            + "temperatura VARCHAR(10) NOT NULL, "
            + "grano VARCHAR(40) NOT NULL, "
            + "valor_extra INT NOT NULL, "
            + "precio DECIMAL(8,2) NOT NULL CHECK (precio > 0), "
            + "tiempo INT NOT NULL, "
            + "PRIMARY KEY (id), "
            + "FOREIGN KEY (id_pedido) REFERENCES pedido (id) ON DELETE CASCADE, "
            + "FOREIGN KEY (grano) REFERENCES grano (nombre))",

        "CREATE TABLE IF NOT EXISTS bebida_agregado ("
            + "id_bebida INT NOT NULL, "
            + "agregado VARCHAR(40) NOT NULL, "
            + "cantidad INT NOT NULL CHECK (cantidad > 0), "
            + "PRIMARY KEY (id_bebida, agregado), "
            + "FOREIGN KEY (id_bebida) REFERENCES bebida (id) ON DELETE CASCADE, "
            + "FOREIGN KEY (agregado) REFERENCES agregado (nombre))"
    };

    /** Orden inverso al de creación, para no romper las claves foráneas. */
    static final String[] BORRAR = {
        "DROP TABLE IF EXISTS bebida_agregado",
        "DROP TABLE IF EXISTS bebida",
        "DROP TABLE IF EXISTS pedido",
        "DROP TABLE IF EXISTS agregado",
        "DROP TABLE IF EXISTS grano",
        "DROP TABLE IF EXISTS cliente"
    };

    private EsquemaBD() {
    }

    public static void crear(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            for (String sql : CREAR) {
                st.executeUpdate(sql);
            }
        }
    }

    /** Borra todas las tablas (¡y sus datos!) y las vuelve a crear vacías. */
    public static void reiniciar(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            for (String sql : BORRAR) {
                st.executeUpdate(sql);
            }
        }
        crear(c);
    }
}
