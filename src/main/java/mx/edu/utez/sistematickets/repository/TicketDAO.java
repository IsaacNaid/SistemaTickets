package mx.edu.utez.sistematickets.repository;

import mx.edu.utez.sistematickets.model.Ticket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TicketDAO {

    // Guarda el ticket, el ID del usuario se busca por su correo
    public boolean insertar(Ticket ticket) {

        String sql = """
                INSERT INTO TICKETS
                (FOLIO, TITULO, DESCRIPCION, CATEGORIA, PRIORIDAD, ESTADO, ID_USUARIO)
                VALUES (?, ?, ?, ?, ?, ?, 
                    (SELECT ID_USUARIO FROM USUARIOS WHERE CORREO = ?))
                """;

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, ticket.getFolio());
            ps.setString(2, ticket.getTitulo());
            ps.setString(3, ticket.getDescripcion());
            ps.setString(4, ticket.getCategoria());
            ps.setString(5, ticket.getPrioridad());
            ps.setString(6, ticket.getEstado());
            ps.setString(7, ticket.getUsuario());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Error al insertar ticket: " + e.getMessage());
            return false;
        }
    }

    // Todos los tickets
    public List<Ticket> listarTodos() {

        List<Ticket> tickets = new ArrayList<>();

        String sql = """
                SELECT T.FOLIO,
                       T.TITULO,
                       T.DESCRIPCION,
                       T.CATEGORIA,
                       T.PRIORIDAD,
                       T.ESTADO,
                       U.CORREO,
                       U.NOMBRE
                FROM TICKETS T
                INNER JOIN USUARIOS U
                    ON T.ID_USUARIO = U.ID_USUARIO
                ORDER BY T.FECHA_CREACION
                """;

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tickets.add(convertirTicket(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar tickets: " + e.getMessage());
        }

        return tickets;
    }

    // Pendientes en orden de llegada
    public List<Ticket> listarPendientes() {

        List<Ticket> tickets = new ArrayList<>();

        String sql = """
                SELECT T.FOLIO,
                       T.TITULO,
                       T.DESCRIPCION,
                       T.CATEGORIA,
                       T.PRIORIDAD,
                       T.ESTADO,
                       U.CORREO,
                       U.NOMBRE
                FROM TICKETS T
                INNER JOIN USUARIOS U
                    ON T.ID_USUARIO = U.ID_USUARIO
                WHERE T.ESTADO = ?
                ORDER BY T.FECHA_CREACION
                """;

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, Ticket.PENDIENTE);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tickets.add(convertirTicket(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al listar pendientes: " + e.getMessage());
        }

        return tickets;
    }

    //Cambia el estado del ticket
    public boolean actualizarEstado(String folio, String estado) {

        String sql = """
                UPDATE TICKETS
                SET ESTADO = ?
                WHERE FOLIO = ?
                """;

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setString(2, folio);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Error al actualizar estado: " + e.getMessage());
            return false;
        }
    }

    // Folio mas alto
    public int obtenerUltimoNumeroFolio() {

        String sql = """
                SELECT NVL(MAX(TO_NUMBER(SUBSTR(FOLIO, 3))), 0) AS ULTIMO
                FROM TICKETS
                """;

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("ULTIMO");
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener ultimo folio: " + e.getMessage());
        }

        return 0;
    }

    // Pasa una fila a Ticket
    private Ticket convertirTicket(ResultSet rs) throws SQLException {

        Ticket ticket = new Ticket(
                rs.getString("FOLIO"),
                rs.getString("TITULO"),
                rs.getString("DESCRIPCION"),
                rs.getString("CATEGORIA"),
                rs.getString("PRIORIDAD"),
                rs.getString("ESTADO"),
                rs.getString("CORREO")
        );

        ticket.setNombreUsuario(rs.getString("NOMBRE"));

        return ticket;
    }
}
