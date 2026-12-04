package mx.edu.utez.sistematickets.controller.usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sistematickets.algorithm.BusquedaBinariaTickets;
import mx.edu.utez.sistematickets.algorithm.OrdenamientoTickets;
import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.repository.AppData;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/usuario/mis-tickets")
public class MisTicketsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String folioBuscado = request.getParameter("folio");
        String ordenar = request.getParameter("ordenar");
        List<Ticket> ticketsAMostrar;

        // Lista cargada desde el flujo acordado (AppData / BD cuando Brian integre)
        List<Ticket> listaBase = AppData.getListaGeneral();

        if (folioBuscado != null && !folioBuscado.trim().isEmpty()) {
            // BÚSQUEDA BINARIA sobre una COPIA ordenada por folio
            ticketsAMostrar = new ArrayList<>();
            Ticket encontrado = BusquedaBinariaTickets.buscarPorFolio(listaBase, folioBuscado.trim());
            if (encontrado != null) {
                ticketsAMostrar.add(encontrado);
            }
        } else if ("prioridad".equalsIgnoreCase(ordenar)) {
            // ORDENAMIENTO POR SELECCIÓN (ALTA -> MEDIA -> BAJA) sobre una COPIA
            ticketsAMostrar = OrdenamientoTickets.ordenarPorPrioridadSeleccion(listaBase);
        } else {
            // Orden normal sin modificar la lista original ni la cola FIFO
            ticketsAMostrar = listaBase;
        }

        request.setAttribute("tickets", ticketsAMostrar);
        request.setAttribute("folioBuscado", folioBuscado != null ? folioBuscado : "");
        request.setAttribute("ordenActual", ordenar != null ? ordenar : "");

        request.getRequestDispatcher("/WEB-INF/views/usuario/mis-tickets.jsp").forward(request, response);
    }
}