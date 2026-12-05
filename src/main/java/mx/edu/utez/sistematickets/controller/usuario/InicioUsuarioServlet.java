package mx.edu.utez.sistematickets.controller.usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.repository.AppData;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "InicioUsuarioServlet", value = "/usuario/inicio")
public class InicioUsuarioServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Si no existe sesión, regresamos al login.
        if (session == null || session.getAttribute("correo") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String correoUsuario =
                session.getAttribute("correo").toString();

        List<Ticket> tickets =
                AppData.getListaGeneral();

        int totalTickets = 0;
        int pendientes = 0;
        int resueltos = 0;

        /*
         * Recorremos la lista general y contamos solamente
         * los tickets pertenecientes al usuario que inició sesión.
         */
        for (Ticket ticket : tickets) {

            if (ticket.getUsuario() != null
                    && ticket.getUsuario()
                    .equalsIgnoreCase(correoUsuario)) {

                totalTickets++;

                if (Ticket.PENDIENTE.equals(ticket.getEstado())) {
                    pendientes++;
                }

                if (Ticket.RESUELTO.equals(ticket.getEstado())) {
                    resueltos++;
                }
            }
        }

        request.setAttribute(
                "totalTickets",
                totalTickets
        );

        request.setAttribute(
                "pendientes",
                pendientes
        );

        request.setAttribute(
                "resueltos",
                resueltos
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/usuario/inicio.jsp"
        ).forward(request, response);
    }
}