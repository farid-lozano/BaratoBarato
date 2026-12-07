package pe.edu.utp.inventario.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabrica de conexiones a MySQL. Lee db.properties y permite
 * sobreescribir los valores con variables de entorno (no dejar
 * credenciales reales en el repositorio).
 */
public final class ConexionBD {

    private static final Logger log = LoggerFactory.getLogger(ConexionBD.class);
    private static final Properties props = new Properties();

    static {
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontro db.properties en el classpath");
            }
            props.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static final ThreadLocal<String> ACTOR = new ThreadLocal<>();

    private ConexionBD() {
    }

    private static String valor(String envKey, String propKey) {
        String env = System.getenv(envKey);
        return (env != null && !env.isBlank()) ? env : props.getProperty(propKey, "");
    }

    public static Connection obtener() throws SQLException {
        String url = valor("DB_URL", "db.url");
        String user = valor("DB_USER", "db.user");
        String pass = valor("DB_PASSWORD", "db.password");
        log.debug("Abriendo conexion a la base de datos");
        Connection c = DriverManager.getConnection(url, user, pass);
        try (var p = c.prepareStatement("SET @actor = ?")) {
            p.setString(1, ACTOR.get());
            p.execute();
        } catch (SQLException e) {
            c.close();
            throw e;
        }
        return c;
    }
}
