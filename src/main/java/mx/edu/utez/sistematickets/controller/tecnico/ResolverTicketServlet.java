package mx.edu.utez.sistematickets.controller.tecnico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.repository.AppData;
import mx.edu.utez.sistematickets.repository.TicketDAO;

import java.io.IOException;

@WebServlet("/tecnico/resolver")
public class ResolverTicketServlet extends HttpServlet {

    private final TicketDAO ticketDAO = new TicketDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String folio = req.getParameter("folio");

        if (folio == null || folio.isBlank()) {
            resp.sendRedirect(req.getContextPath()
                    + "/tecnico/pendientes?msg=error");
            return;
        }

        Ticket objetivo = null;

        for (Ticket ticket : AppData.getListaGeneral()) {
            if (folio.equals(ticket.getFolio())) {
                objetivo = ticket;
                break;
            }
        }

        if (objetivo == null
                || !Ticket.EN_PROCESO.equals(objetivo.getEstado())) {

            resp.sendRedirect(req.getContextPath()
                    + "/tecnico/pendientes?msg=error");
            return;
        }

        try {
            boolean actualizado = ticketDAO.actualizarEstado(
                    folio,
                    Ticket.RESUELTO
            );

            if (actualizado) {
                objetivo.setEstado(Ticket.RESUELTO);

                resp.sendRedirect(req.getContextPath()
                        + "/tecnico/pendientes?msg=resuelto");
            } else {
                resp.sendRedirect(req.getContextPath()
                        + "/tecnico/pendientes?msg=error");
            }

        } catch (Exception e) {
            e.printStackTrace();

            resp.sendRedirect(req.getContextPath()
                    + "/tecnico/pendientes?msg=error");
        }
    }
}
