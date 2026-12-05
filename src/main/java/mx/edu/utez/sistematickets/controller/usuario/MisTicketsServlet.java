package mx.edu.utez.sistematickets.controller.usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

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

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("correo") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String correoUsuario = session.getAttribute("correo").toString();

        String folioBuscado = request.getParameter("folio");
        String ordenar = request.getParameter("ordenar");

        // Lista general con todos los tickets del sistema.
        List<Ticket> listaGeneral = AppData.getListaGeneral();

        // Creamos una lista solamente con los tickets
        // pertenecientes al usuario que inicio sesion.
        List<Ticket> listaBase = new ArrayList<>();

        for (Ticket ticket : listaGeneral) {
            if (ticket.getUsuario() != null
                    && ticket.getUsuario().equalsIgnoreCase(correoUsuario)) {

                listaBase.add(ticket);
            }
        }

        List<Ticket> ticketsAMostrar;

        if (folioBuscado != null && !folioBuscado.trim().isEmpty()) {

            // Busqueda binaria solamente entre los tickets del usuario.
            ticketsAMostrar = new ArrayList<>();

            Ticket encontrado =
                    BusquedaBinariaTickets.buscarPorFolio(
                            listaBase,
                            folioBuscado.trim()
                    );

            if (encontrado != null) {
                ticketsAMostrar.add(encontrado);
            }

        } else if ("prioridad".equalsIgnoreCase(ordenar)) {

            // Selection Sort solamente sobre los tickets del usuario.
            ticketsAMostrar =
                    OrdenamientoTickets.ordenarPorPrioridadSeleccion(listaBase);

        } else {

            // Orden original de los tickets del usuario.
            ticketsAMostrar = listaBase;
        }

        request.setAttribute("tickets", ticketsAMostrar);
        request.setAttribute(
                "folioBuscado",
                folioBuscado != null ? folioBuscado : ""
        );
        request.setAttribute(
                "ordenActual",
                ordenar != null ? ordenar : ""
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/usuario/mis-tickets.jsp"
        ).forward(request, response);
    }
}
