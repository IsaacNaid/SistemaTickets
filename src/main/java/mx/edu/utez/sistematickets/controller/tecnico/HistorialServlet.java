package mx.edu.utez.sistematickets.controller.tecnico;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sistematickets.repository.AppData;
import mx.edu.utez.sistematickets.structure.PilaHistorial;

import java.io.IOException;

/**
 * Mostramos el historial reciente de tickets atendidos.
 * Solo se lee la pila con recorrer() y consultarCima(): navegar aquí no apila ni desapila nada.
 */
@WebServlet(name = "HistorialServlet", value = "/tecnico/historial")
public class HistorialServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        PilaHistorial pila = AppData.getPilaHistorial();

        request.setAttribute("historial", pila.recorrer());       // cima a fondo (más reciente primero)
        request.setAttribute("totalHistorial", pila.tamanio());
        request.setAttribute("cima", pila.consultarCima());

        request.getRequestDispatcher("/WEB-INF/views/tecnico/historial.jsp")
                .forward(request, response);
    }
}
