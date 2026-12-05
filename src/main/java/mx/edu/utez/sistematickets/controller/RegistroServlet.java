package mx.edu.utez.sistematickets.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sistematickets.model.Usuario;
import mx.edu.utez.sistematickets.repository.UsuarioDAO;
import mx.edu.utez.sistematickets.security.PasswordHash;

import java.io.IOException;

@WebServlet(name = "RegistroServlet", value = "/registro")
public class RegistroServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Muestra la pantalla de registro.
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/WEB-INF/views/auth/registro.jsp")
                .forward(request, response);
    }


    // Procesa el formulario de registro.
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        String password = request.getParameter("password");
        String confirmarPassword = request.getParameter("confirmarPassword");


        // Validamos campos vacíos.
        if (nombre == null || nombre.isBlank()
                || correo == null || correo.isBlank()
                || password == null || password.isBlank()
                || confirmarPassword == null || confirmarPassword.isBlank()) {

            response.sendRedirect(
                    request.getContextPath() + "/registro?error=campos"
            );
            return;
        }


        nombre = nombre.trim();
        correo = correo.trim();


        // Validamos que las contraseñas coincidan.
        if (!password.equals(confirmarPassword)) {

            response.sendRedirect(
                    request.getContextPath() + "/registro?error=password"
            );
            return;
        }


        // Evitamos registrar dos cuentas con el mismo correo.
        if (usuarioDAO.buscarPorCorreo(correo) != null) {

            response.sendRedirect(
                    request.getContextPath() + "/registro?error=correo"
            );
            return;
        }


        // Creamos el usuario.
        Usuario usuario = new Usuario();

        usuario.setNombre(nombre);
        usuario.setCorreo(correo);

        // La contraseña se guarda con hash, nunca en texto plano.
        usuario.setPasswordHash(
                PasswordHash.generar(password)
        );


        // UsuarioDAO registra automáticamente el rol como USUARIO.
        boolean registrado = usuarioDAO.registrar(usuario);


        if (registrado) {

            // Regresamos al login mostrando que el registro fue exitoso.
            response.sendRedirect(
                    request.getContextPath() + "/?registro=ok"
            );

        } else {

            response.sendRedirect(
                    request.getContextPath() + "/registro?error=registro"
            );
        }
    }
}