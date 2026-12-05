package mx.edu.utez.sistematickets.controller.usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.repository.AppData;
import mx.edu.utez.sistematickets.repository.TicketDAO;

import java.io.IOException;

@WebServlet(name = "nuevoTicketServlet", value = "/usuario/nuevo-ticket")
public class NuevoTicketServlet extends HttpServlet {

    private static final String VISTA =
            "/WEB-INF/views/usuario/nuevo-ticket.jsp";

    private final TicketDAO ticketDAO = new TicketDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("correo") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String registrado = request.getParameter("registrado");

        if (registrado != null
                && AppData.buscarPorFolio(registrado) != null) {

            request.setAttribute(
                    "mensaje",
                    "Ticket " + registrado + " registrado exitosamente"
            );
        }

        request.setAttribute(
                "totalLista",
                AppData.getListaGeneral().size()
        );

        request.setAttribute(
                "totalCola",
                AppData.getColaPendientes().tamanio()
        );

        request.getRequestDispatcher(VISTA)
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("correo") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        // El usuario se obtiene de la sesión.
        String usuario = session.getAttribute("correo").toString();

        String titulo =
                limpiar(request.getParameter("titulo"));

        String descripcion =
                limpiar(request.getParameter("descripcion"));

        String categoria =
                limpiar(request.getParameter("categoria"));

        String prioridad =
                limpiar(request.getParameter("prioridad"));

        if (titulo.isEmpty()
                || descripcion.isEmpty()
                || categoria.isEmpty()
                || prioridad.isEmpty()) {

            request.setAttribute(
                    "error",
                    "Todos los campos son obligatorios"
            );

            request.setAttribute(
                    "totalLista",
                    AppData.getListaGeneral().size()
            );

            request.setAttribute(
                    "totalCola",
                    AppData.getColaPendientes().tamanio()
            );

            request.getRequestDispatcher(VISTA)
                    .forward(request, response);

            return;
        }

        String folio = AppData.generarFolio();

        Ticket ticket = new Ticket(
                folio,
                titulo,
                descripcion,
                categoria,
                prioridad,
                Ticket.PENDIENTE,
                usuario
        );

        // Primero persistimos en Oracle.
        boolean guardado = ticketDAO.insertar(ticket);

        if (!guardado) {

            request.setAttribute(
                    "error",
                    "No se pudo registrar el ticket en la base de datos"
            );

            request.setAttribute(
                    "totalLista",
                    AppData.getListaGeneral().size()
            );

            request.setAttribute(
                    "totalCola",
                    AppData.getColaPendientes().tamanio()
            );

            request.getRequestDispatcher(VISTA)
                    .forward(request, response);

            return;
        }

        // Si Oracle respondió correctamente,
        // actualizamos las estructuras en memoria.
        synchronized (AppData.class) {

            AppData.getListaGeneral().add(ticket);
            AppData.getColaPendientes().encolar(ticket);
        }

        response.sendRedirect(
                request.getContextPath() + "/usuario/mis-tickets"
        );
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}