package mx.edu.utez.sistematickets.controller.tecnico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import mx.edu.utez.sistematickets.dao.TicketDAO;
import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.repository.AppData;
import java.io.IOException;

@WebServlet("/tecnico/resolver")
public class ResolverTicketServlet extends HttpServlet {
    private final TicketDAO ticketDAO = new TicketDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String folio = req.getParameter("folio");
        Ticket objetivo = null;

        for (Ticket t : AppData.listaGeneral) {
            if (t.getFolio().equals(folio)) {
                objetivo = t;
                break;
            }
        }

        if (objetivo == null || !Ticket.EN_PROCESO.equals(objetivo.getEstado())) {
            resp.sendRedirect(req.getContextPath() + "/tecnico/pendientes?msg=error");
            return;
        }

        try {
            if (ticketDAO.actualizarEstado(folio, Ticket.RESUELTO)) {
                objetivo.setEstado(Ticket.RESUELTO);
                resp.sendRedirect(req.getContextPath() + "/tecnico/pendientes?msg=resuelto");
            } else {
                resp.sendRedirect(req.getContextPath() + "/tecnico/pendientes?msg=error");
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/tecnico/pendientes?msg=error");
        }
    }
}