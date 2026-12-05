<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Crear cuenta | Sistema de Tickets</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/styles.css">
</head>

<body class="login-body">

<div class="login-container">

    <!-- Lado izquierdo -->
    <section class="login-info">

        <div class="login-brand">
            <div class="brand-logo">ST</div>

            <div>
                <h1>Sistema de Tickets</h1>
                <span>Soporte Técnico</span>
            </div>
        </div>

        <div class="login-description">

            <h2>Crea tu cuenta</h2>

            <p>
                Regístrate para enviar solicitudes de soporte y consultar
                el seguimiento de tus tickets.
            </p>

            <div class="feature">
                <span>✓</span>
                <p>Registra problemas de soporte.</p>
            </div>

            <div class="feature">
                <span>✓</span>
                <p>Consulta tus tickets registrados.</p>
            </div>

            <div class="feature">
                <span>✓</span>
                <p>Revisa el estado de cada solicitud.</p>
            </div>

        </div>

        <p class="login-footer">
            Sistema Web de Tickets de Soporte Técnico
        </p>

    </section>


    <!-- Lado derecho -->
    <section class="login-form-section">

        <div class="login-form-container">

            <div class="login-header">
                <h2>Crear cuenta</h2>
                <p>Ingresa tus datos para registrarte</p>
            </div>


            <!-- Mensajes de error -->
            <%
                String error = request.getParameter("error");

                if ("campos".equals(error)) {
            %>

            <div class="alert alert-error">
                Completa todos los campos.
            </div>

            <%
            } else if ("password".equals(error)) {
            %>

            <div class="alert alert-error">
                Las contraseñas no coinciden.
            </div>

            <%
            } else if ("correo".equals(error)) {
            %>

            <div class="alert alert-error">
                Ya existe una cuenta con ese correo.
            </div>

            <%
            } else if ("registro".equals(error)) {
            %>

            <div class="alert alert-error">
                No se pudo crear la cuenta. Intenta nuevamente.
            </div>

            <%
                }
            %>


            <!-- Formulario -->
            <form class="login-form"
                  action="${pageContext.request.contextPath}/registro"
                  method="post">


                <!-- Nombre -->
                <div class="form-group">

                    <label for="nombre">
                        Nombre completo
                    </label>

                    <input
                            type="text"
                            id="nombre"
                            name="nombre"
                            placeholder="Ingresa tu nombre"
                            autocomplete="name"
                            required>

                </div>


                <!-- Correo -->
                <div class="form-group">

                    <label for="correo">
                        Correo electrónico
                    </label>

                    <input
                            type="email"
                            id="correo"
                            name="correo"
                            placeholder="correo@ejemplo.com"
                            autocomplete="email"
                            required>

                </div>


                <!-- Contraseña -->
                <div class="form-group">

                    <label for="password">
                        Contraseña
                    </label>

                    <input
                            type="password"
                            id="password"
                            name="password"
                            placeholder="Crea una contraseña"
                            autocomplete="new-password"
                            required>

                </div>


                <!-- Confirmar contraseña -->
                <div class="form-group">

                    <label for="confirmarPassword">
                        Confirmar contraseña
                    </label>

                    <input
                            type="password"
                            id="confirmarPassword"
                            name="confirmarPassword"
                            placeholder="Repite tu contraseña"
                            autocomplete="new-password"
                            required>

                </div>


                <!-- Botón -->
                <button
                        type="submit"
                        class="btn btn-primary">

                    Crear cuenta

                </button>


                <!-- Regresar al login -->
                <p style="text-align: center; margin-top: 18px;">

                    ¿Ya tienes una cuenta?

                    <a href="${pageContext.request.contextPath}/">
                        Iniciar sesión
                    </a>

                </p>

            </form>

        </div>

    </section>

</div>

</body>
</html>