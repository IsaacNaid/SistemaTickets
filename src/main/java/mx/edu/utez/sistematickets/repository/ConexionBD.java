package mx.edu.utez.sistematickets.repository;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre conexiones JDBC a la base de datos Oracle (Autonomous AI Database).
 * Uso:
 *   try (Connection cn = ConexionBD.obtenerConexion()) { ... }
 * El try-with-resources cierra la conexion automaticamente.
 */
public final class ConexionBD {

    private static final String ARCHIVO = "db.properties";
    private static final Properties CONFIG = cargarConfiguracion();

    static {
        try {
            // Registra el driver de Oracle (en Tomcat a veces no se registra solo)
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "No se encontro el driver de Oracle. Recarga Maven (dependencia ojdbc11-production).", e);
        }
    }

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.user"),
                CONFIG.getProperty("db.password"));
    }

    private static Properties cargarConfiguracion() {
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO)) {
            if (in == null) {
                throw new IllegalStateException(
                        "No existe src/main/resources/" + ARCHIVO
                                + ". Copia db.properties.example como db.properties y llena tus datos.");
            }
            Properties p = new Properties();
            p.load(in);
            for (String clave : new String[]{"db.url", "db.user", "db.password"}) {
                if (p.getProperty(clave) == null || p.getProperty(clave).isBlank()) {
                    throw new IllegalStateException("Falta la propiedad " + clave + " en " + ARCHIVO);
                }
            }
            return p;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO, e);
        }
    }
}
