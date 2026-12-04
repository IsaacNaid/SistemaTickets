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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/tecnico/pendientes")
public class PendientesServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("pendientes", AppData.colaTickets.recorrer());
        req.setAttribute("colaVacia", AppData.colaTickets.estaVacia());
        req.setAttribute("tamanioCola", AppData.colaTickets.tamanio());
        List<Ticket> enProceso = new ArrayList<>();
        for (Ticket t : AppData.listaGeneral) {
            if (Ticket.EN_PROCESO.equals(t.getEstado())) {
                enProceso.add(t);
            }
        }
        req.setAttribute("enProceso", enProceso);
        req.getRequestDispatcher("/WEB-INF/views/tecnico/pendientes.jsp")
        .forward(req, resp);
    }
}
