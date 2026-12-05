package mx.edu.utez.sistematickets.controller.tecnico;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.repository.AppData;
import mx.edu.utez.sistematickets.repository.HistorialDAO;
import mx.edu.utez.sistematickets.repository.TicketDAO;

import java.io.IOException;

@WebServlet(name = "AtenderTicketServlet", value = "/tecnico/atender")
public class AtenderTicketServlet extends HttpServlet {

    private final TicketDAO ticketDAO = new TicketDAO();
    private final HistorialDAO historialDAO = new HistorialDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        Ticket siguiente = AppData.getColaPendientes().consultarPrimero();

        if (siguiente == null) {
            response.sendRedirect(
                    request.getContextPath()
                            + "/tecnico/pendientes?msg=vacia"
            );
            return;
        }

        boolean actualizado =
                ticketDAO.actualizarEstado(
                        siguiente.getFolio(),
                        Ticket.EN_PROCESO
                );

        if (!actualizado) {
            response.sendRedirect(
                    request.getContextPath()
                            + "/tecnico/pendientes?msg=error"
            );
            return;
        }

        Ticket atendido =
                AppData.getColaPendientes().desencolar();

        if (atendido != null) {

            atendido.setEstado(Ticket.EN_PROCESO);

            AppData.getPilaHistorial().apilar(atendido);

            HttpSession session = request.getSession(false);

            Integer idTecnico = null;

            if (session != null
                    && session.getAttribute("idUsuario") != null) {

                Object id = session.getAttribute("idUsuario");

                if (id instanceof Integer) {
                    idTecnico = (Integer) id;
                } else if (id instanceof Number) {
                    idTecnico = ((Number) id).intValue();
                }
            }

            historialDAO.registrar(
                    atendido.getFolio(),
                    idTecnico,
                    "ATENDIDO"
            );
        }

        response.sendRedirect(
                request.getContextPath()
                        + "/tecnico/pendientes?msg=atendido"
        );
    }
}
