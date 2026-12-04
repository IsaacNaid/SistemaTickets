package mx.edu.utez.sistematickets.controller.tecnico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.repository.AppData;
import mx.edu.utez.sistematickets.structure.ColaTickets;

import java.io.IOException;


@WebServlet("/tecnico/atender")
public class AtenderTicketServlet extends HttpServlet {
    private final TicketDAO ticketDAO = new TicketDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Ticket primero = AppData.colaTickets.consultarPrimero();

        if (primero == null) {
            resp.sendRedirect(req.getContextPath() + "/tecnico/pendientes?msg=vacia");
            return;
        }

        try {
            boolean ok = ticketDAO.actualizarEstado(primero.getFolio(), Ticket.EN_PROCESO);
            if (!ok) {
                resp.sendRedirect(req.getContextPath() + "/tecnico/pendientes?msg=error");
                return;
            }
            Ticket atendido = AppData.colaTickets.desencolar();
            atendido.setEstado(Ticket.EN_PROCESO);
            AppData.pilaHistorial.apilar(atendido);
            resp.sendRedirect(req.getContextPath() + "/tecnico/pendientes?msg=atendido");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/tecnico/pendientes?msg=error");
        }
    }
}
