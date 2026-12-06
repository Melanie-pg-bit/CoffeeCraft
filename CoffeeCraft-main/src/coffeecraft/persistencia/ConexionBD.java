package coffeecraft.persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Conexión JDBC configurable. Los datos (url, usuario y clave) se leen del archivo de texto
 * bd.properties; si no existe se usan valores por defecto para PostgreSQL.
 *
 * Ejemplos de URL:
 *   PostgreSQL: jdbc:postgresql://localhost:5432/coffeecraft
 *   MySQL:      jdbc:mysql://localhost:3306/coffeecraft
 *
 * Hace falta agregar al proyecto el .jar del driver correspondiente (ver README).
 */
public class ConexionBD {
    public static final String ARCHIVO = "bd.properties";
    public static final String URL_POR_DEFECTO = "jdbc:postgresql://localhost:5432/coffeecraft";

    private String url = URL_POR_DEFECTO;
    private String usuario = "postgres";
    private String clave = "";

    /** Lee bd.properties de la carpeta de ejecución (si existe). */
    public ConexionBD() {
        this(new File(ARCHIVO));
    }

    public ConexionBD(File archivoConfig) {
        if (archivoConfig.exists()) {
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream(archivoConfig)) {
                p.load(in);
                url = p.getProperty("url", url);
                usuario = p.getProperty("usuario", usuario);
                clave = p.getProperty("clave", clave);
            } catch (IOException e) {
                System.out.println("No se pudo leer " + archivoConfig + ": " + e.getMessage());
            }
        }
    }

    public ConexionBD(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    public String getUrl() {
        return url;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getClave() {
        return clave;
    }

    /** Nombre corto del motor según la URL: "PostgreSQL", "MySQL" u "otro". */
    public String motor() {
        if (url.startsWith("jdbc:postgresql")) {
            return "PostgreSQL";
        }
        if (url.startsWith("jdbc:mysql") || url.startsWith("jdbc:mariadb")) {
            return "MySQL";
        }
        return "otro";
    }

    /** Abre una conexión nueva. Quien la pida debe cerrarla (try-with-resources). */
    public Connection abrir() throws SQLException {
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            String m = String.valueOf(e.getMessage());
            if (m.contains("No suitable driver")) {
                throw new SQLException("No se encontró el driver JDBC para " + url
                        + ".\nAgrega el archivo .jar del driver al proyecto (carpeta lib).", e);
            }
            throw e;
        }
    }

    /** Intenta conectarse y devuelve un texto como "PostgreSQL 16.4". */
    public String probar() throws SQLException {
        try (Connection c = abrir()) {
            return c.getMetaData().getDatabaseProductName() + " " + c.getMetaData().getDatabaseProductVersion();
        }
    }

    /** Guarda url, usuario y clave en bd.properties (texto plano: solo para uso académico). */
    public void guardarConfig(File archivoConfig) throws IOException {
        Properties p = new Properties();
        p.setProperty("url", url);
        p.setProperty("usuario", usuario);
        p.setProperty("clave", clave);
        try (FileOutputStream out = new FileOutputStream(archivoConfig)) {
            p.store(out, "Conexion a la base de datos de CoffeeCraft");
        }
    }
}