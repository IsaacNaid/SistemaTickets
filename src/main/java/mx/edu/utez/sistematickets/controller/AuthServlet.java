package mx.edu.utez.sistematickets.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.sistematickets.model.Usuario;
import mx.edu.utez.sistematickets.repository.UsuarioDAO;
import mx.edu.utez.sistematickets.security.PasswordHash;

import java.io.IOException;

@WebServlet(name = "AuthServlet", value = "/login")
public class AuthServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String correo = request.getParameter("correo");
        String password = request.getParameter("password");

        // Campos vacios
        if (correo == null || correo.isBlank()
                || password == null || password.isBlank()) {

            response.sendRedirect(
                    request.getContextPath() + "/?error=campos"
            );
            return;
        }

        Usuario usuario = usuarioDAO.buscarPorCorreo(correo);

        // Correo o contraseña incorrectos
        if (usuario == null
                || !PasswordHash.verificar(password, usuario.getPasswordHash())) {

            response.sendRedirect(
                    request.getContextPath() + "/?error=credenciales"
            );
            return;
        }

        //creamos la sesion
        HttpSession session = request.getSession();

        session.setAttribute("idUsuario", usuario.getIdUsuario());
        session.setAttribute("nombre", usuario.getNombre());
        session.setAttribute("correo", usuario.getCorreo());
        session.setAttribute("rol", usuario.getRol());

        // El rol viene de Oracle
        if ("USUARIO".equalsIgnoreCase(usuario.getRol())) {

            response.sendRedirect(
                    request.getContextPath() + "/usuario/inicio"
            );

        } else if ("TECNICO".equalsIgnoreCase(usuario.getRol())) {

            response.sendRedirect(
                    request.getContextPath() + "/tecnico/inicio"
            );

        } else {

            // Rol desconocido, cerramos la sesion
            session.invalidate();

            response.sendRedirect(
                    request.getContextPath() + "/?error=rol"
            );
        }
    }
}