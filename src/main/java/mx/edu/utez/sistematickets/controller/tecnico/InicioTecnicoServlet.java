package mx.edu.utez.sistematickets.controller.tecnico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.repository.AppData;

import java.io.IOException;

@WebServlet(name = "InicioTecnicoServlet", value = "/tecnico/inicio")
public class InicioTecnicoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int pendientes = 0;
        int enProceso = 0;
        int resueltos = 0;

        Ticket proximoTicket = AppData.getColaPendientes().consultarPrimero();

        for (Ticket ticket : AppData.getListaGeneral()) {

            if (Ticket.PENDIENTE.equals(ticket.getEstado())) {
                pendientes++;
            } else if (Ticket.EN_PROCESO.equals(ticket.getEstado())) {
                enProceso++;
            } else if (Ticket.RESUELTO.equals(ticket.getEstado())) {
                resueltos++;
            }
        }

        request.setAttribute("pendientes", pendientes);
        request.setAttribute("enProceso", enProceso);
        request.setAttribute("resueltos", resueltos);
        request.setAttribute("proximoTicket", proximoTicket);

        request.getRequestDispatcher("/WEB-INF/views/tecnico/inicio.jsp")
                .forward(request, response);
    }
}
