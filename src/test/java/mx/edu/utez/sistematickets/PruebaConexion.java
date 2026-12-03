package mx.edu.utez.sistematickets;

import mx.edu.utez.sistematickets.repository.ConexionBD;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Prueba rapida de conexion con la base de datos.
 * Ejecutar en IntelliJ con el boton verde junto a main (no necesita Tomcat).
 * Esta en src/test, asi que NO se incluye en el .war del sistema.
 */
public class PruebaConexion {

    public static void main(String[] args) {
        System.out.println("Conectando a Oracle...");

        try (Connection cn = ConexionBD.obtenerConexion();
             Statement st = cn.createStatement()) {

            try (ResultSet rs = st.executeQuery(
                    "SELECT USER, TO_CHAR(SYSTIMESTAMP, 'YYYY-MM-DD HH24:MI:SS') FROM DUAL")) {
                rs.next();
                System.out.println("OK  Conexion exitosa");
                System.out.println("    Usuario: " + rs.getString(1));
                System.out.println("    Hora del servidor: " + rs.getString(2));
            }

            System.out.println("    Tablas del esquema:");
            try (ResultSet rs = st.executeQuery("SELECT TABLE_NAME FROM USER_TABLES ORDER BY TABLE_NAME")) {
                while (rs.next()) {
                    System.out.println("      - " + rs.getString(1));
                }
            }

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM USUARIOS")) {
                rs.next();
                System.out.println("    Usuarios registrados: " + rs.getInt(1));
            }

        } catch (SQLException e) {
            System.out.println("ERROR de conexion: " + e.getMessage());
            System.out.println("Revisa: la BD esta AVAILABLE, la ruta del wallet en db.url,");
            System.out.println("        el usuario/contrasena y que tu red permita el puerto 1522.");
        }
    }
}
