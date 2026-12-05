package mx.edu.utez.sistematickets.repository;

import mx.edu.utez.sistematickets.model.Ticket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso al historial de atención guardado en Oracle.
 *
 * La tabla HISTORIAL_ATENCION permite conservar qué tickets
 * fueron atendidos aunque el servidor Tomcat se reinicie.
 */
public class HistorialDAO {

    /**
     * Guarda una acción realizada sobre un ticket.
     *
     * Ejemplos de acción:
     * ATENDIDO
     * RESUELTO
     */
    public boolean registrar(String folio, Integer idTecnico, String accion) {

        String sql = """
                INSERT INTO HISTORIAL_ATENCION
                    (FOLIO, ID_TECNICO, ACCION)
                VALUES (?, ?, ?)
                """;

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, folio);

            if (idTecnico != null) {
                ps.setInt(2, idTecnico);
            } else {
                ps.setNull(2, java.sql.Types.NUMERIC);
            }

            ps.setString(3, accion);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println(
                    "Error al registrar historial de " + folio
                            + ": " + e.getMessage()
            );
            return false;
        }
    }


    /**
     * Recupera los tickets que fueron atendidos.
     *
     * Se toma la primera acción ATENDIDO de cada ticket y
     * se ordena del más antiguo al más reciente.
     *
     * AppData los apilará en este orden, por lo que el último
     * atendido terminará correctamente en la cima de la pila.
     */
    public List<Ticket> listarAtendidos() {

        List<Ticket> tickets = new ArrayList<>();

        String sql = """
                SELECT
                    T.FOLIO,
                    T.TITULO,
                    T.DESCRIPCION,
                    T.CATEGORIA,
                    T.PRIORIDAD,
                    T.ESTADO,
                    U.CORREO,
                    U.NOMBRE,
                    MIN(H.FECHA) AS FECHA_ATENCION
                FROM HISTORIAL_ATENCION H
                INNER JOIN TICKETS T
                    ON T.FOLIO = H.FOLIO
                INNER JOIN USUARIOS U
                    ON U.ID_USUARIO = T.ID_USUARIO
                WHERE H.ACCION = 'ATENDIDO'
                GROUP BY
                    T.FOLIO,
                    T.TITULO,
                    T.DESCRIPCION,
                    T.CATEGORIA,
                    T.PRIORIDAD,
                    T.ESTADO,
                    U.CORREO,
                    U.NOMBRE
                ORDER BY FECHA_ATENCION ASC
                """;

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Ticket ticket = new Ticket(
                        rs.getString("FOLIO"),
                        rs.getString("TITULO"),
                        rs.getString("DESCRIPCION"),
                        rs.getString("CATEGORIA"),
                        rs.getString("PRIORIDAD"),
                        rs.getString("ESTADO"),
                        rs.getString("CORREO")
                );

                ticket.setNombreUsuario(
                        rs.getString("NOMBRE")
                );

                tickets.add(ticket);
            }

        } catch (SQLException e) {
            System.err.println(
                    "Error al cargar historial: " + e.getMessage()
            );
        }

        return tickets;
    }
}
