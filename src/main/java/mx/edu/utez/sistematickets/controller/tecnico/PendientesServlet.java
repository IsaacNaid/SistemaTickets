package mx.edu.utez.sistematickets.controller.tecnico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

        ColaTickets cola = AppData.getColaPendientes();

        req.setAttribute("pendientes", cola.recorrer());
        req.setAttribute("colaVacia", cola.estaVacia());
        req.setAttribute("tamanioCola", cola.tamanio());

        List<Ticket> enProceso = new ArrayList<>();

        for (Ticket ticket : AppData.getListaGeneral()) {
            if (Ticket.EN_PROCESO.equals(ticket.getEstado())) {
                enProceso.add(ticket);
            }
        }

        req.setAttribute("enProceso", enProceso);

        req.getRequestDispatcher("/WEB-INF/views/tecnico/pendientes.jsp")
                .forward(req, resp);
    }
}
