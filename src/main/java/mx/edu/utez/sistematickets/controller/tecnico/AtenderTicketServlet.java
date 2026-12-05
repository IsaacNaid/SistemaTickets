package mx.edu.utez.sistematickets.controller.tecnico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.repository.AppData;
import mx.edu.utez.sistematickets.repository.TicketDAO;
import mx.edu.utez.sistematickets.structure.ColaTickets;

import java.io.IOException;

@WebServlet("/tecnico/atender")
public class AtenderTicketServlet extends HttpServlet {

    private final TicketDAO ticketDAO = new TicketDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        ColaTickets cola = AppData.getColaPendientes();
        Ticket primero = cola.consultarPrimero();

        if (primero == null) {
            resp.sendRedirect(req.getContextPath()
                    + "/tecnico/pendientes?msg=vacia");
            return;
        }

        try {
            boolean actualizado = ticketDAO.actualizarEstado(
                    primero.getFolio(),
                    Ticket.EN_PROCESO
            );

            if (!actualizado) {
                resp.sendRedirect(req.getContextPath()
                        + "/tecnico/pendientes?msg=error");
                return;
            }

            Ticket atendido = cola.desencolar();

            if (atendido != null) {
                atendido.setEstado(Ticket.EN_PROCESO);

                // Guardamos el último ticket atendido en la pila LIFO
                AppData.getPilaHistorial().apilar(atendido);
            }

            resp.sendRedirect(req.getContextPath()
                    + "/tecnico/pendientes?msg=atendido");

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath()
                    + "/tecnico/pendientes?msg=error");
        }
    }
}
