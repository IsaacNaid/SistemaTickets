package mx.edu.utez.sistematickets.repository;

import mx.edu.utez.sistematickets.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    // Busca un usuario por su correo.
    public Usuario buscarPorCorreo(String correo) {

        String sql = """
                SELECT ID_USUARIO, NOMBRE, CORREO, ROL, PASSWORD_HASH
                FROM USUARIOS
                WHERE LOWER(CORREO) = LOWER(?)
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, correo.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Usuario usuario = new Usuario();

                    usuario.setIdUsuario(rs.getInt("ID_USUARIO"));
                    usuario.setNombre(rs.getString("NOMBRE"));
                    usuario.setCorreo(rs.getString("CORREO"));
                    usuario.setRol(rs.getString("ROL"));
                    usuario.setPasswordHash(rs.getString("PASSWORD_HASH"));

                    return usuario;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }


    // Registra un usuario nuevo.
    // Todas las cuentas nuevas se registran como USUARIO.
    public boolean registrar(Usuario usuario) {

        String sql = """
                INSERT INTO USUARIOS
                (NOMBRE, CORREO, ROL, PASSWORD_HASH)
                VALUES (?, ?, 'USUARIO', ?)
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getPasswordHash());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}