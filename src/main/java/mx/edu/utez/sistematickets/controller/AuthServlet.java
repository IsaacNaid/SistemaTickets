package mx.edu.utez.sistematickets.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "AuthServlet", value = "/login")
public class AuthServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String correo = request.getParameter("correo");
        String password = request.getParameter("password");
        String rol = request.getParameter("rol");

        if (correo == null || correo.isBlank()
                || password == null || password.isBlank()
                || rol == null || rol.isBlank()) {

            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        // Guardamos los datos básicos del usuario durante su sesión.
        HttpSession session = request.getSession();

        session.setAttribute("correo", correo.trim());
        session.setAttribute("rol", rol);

        if ("usuario".equals(rol)) {

            response.sendRedirect(
                    request.getContextPath() + "/usuario/inicio"
            );

        } else if ("tecnico".equals(rol)) {

            response.sendRedirect(
                    request.getContextPath() + "/tecnico/inicio"
            );

        } else {

            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/");
        }
    }
}