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

@WebServlet(name = "ResolverTicketServlet", value = "/tecnico/resolver")
public class ResolverTicketServlet extends HttpServlet {

    private final TicketDAO ticketDAO = new TicketDAO();
    private final HistorialDAO historialDAO = new HistorialDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        String folio = request.getParameter("folio");

        if (folio == null || folio.isBlank()) {
            response.sendRedirect(
                    request.getContextPath()
                            + "/tecnico/pendientes?msg=error"
            );
            return;
        }

        Ticket objetivo = AppData.buscarPorFolio(folio);

        if (objetivo == null
                || !Ticket.EN_PROCESO.equals(objetivo.getEstado())) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/tecnico/pendientes?msg=error"
            );
            return;
        }

        boolean actualizado =
                ticketDAO.actualizarEstado(
                        folio,
                        Ticket.RESUELTO
                );

        if (!actualizado) {
            response.sendRedirect(
                    request.getContextPath()
                            + "/tecnico/pendientes?msg=error"
            );
            return;
        }

        objetivo.setEstado(Ticket.RESUELTO);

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
                folio,
                idTecnico,
                "RESUELTO"
        );

        response.sendRedirect(
                request.getContextPath()
                        + "/tecnico/pendientes?msg=resuelto"
        );
    }
}
