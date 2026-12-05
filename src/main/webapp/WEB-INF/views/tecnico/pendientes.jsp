<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="mx.edu.utez.sistematickets.model.Ticket" %>

<%
    List<Ticket> pendientes =
            (List<Ticket>) request.getAttribute("pendientes");

    List<Ticket> enProceso =
            (List<Ticket>) request.getAttribute("enProceso");

    Boolean colaVaciaAttr =
            (Boolean) request.getAttribute("colaVacia");

    Integer tamanioAttr =
            (Integer) request.getAttribute("tamanioCola");

    boolean colaVacia =
            colaVaciaAttr == null || colaVaciaAttr;

    int tamanio =
            tamanioAttr == null ? 0 : tamanioAttr;

    String msg = request.getParameter("msg");
%>

<!DOCTYPE html>
<html lang="es">

<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Tickets pendientes | Sistema de Tickets</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/styles.css">
</head>

<body>

<div class="app-layout">

    <!-- SIDEBAR -->
    <aside class="sidebar">

        <div class="sidebar-header">

            <div class="sidebar-brand">

                <div class="sidebar-logo">
                    ST
                </div>

                <div class="sidebar-brand-text">
                    <h2>Sistema de Tickets</h2>
                    <span>Soporte Técnico</span>
                </div>

            </div>

        </div>


        <nav class="sidebar-menu">

            <p class="sidebar-title">Menú</p>

            <a href="<%= request.getContextPath() %>/tecnico/inicio"
               class="sidebar-link">

                <span class="sidebar-icon">⌂</span>
                Inicio

            </a>


            <a href="<%= request.getContextPath() %>/tecnico/pendientes"
               class="sidebar-link active">

                <span class="sidebar-icon">≡</span>
                Tickets pendientes

            </a>


            <a href="<%= request.getContextPath() %>/tecnico/historial"
               class="sidebar-link">

                <span class="sidebar-icon">↺</span>
                Historial reciente

            </a>

        </nav>


        <div class="sidebar-footer">

            <a href="<%= request.getContextPath() %>/logout"
               class="sidebar-link">

                <span class="sidebar-icon">↪</span>
                Cerrar sesión

            </a>

        </div>

    </aside>


    <!-- TOPBAR -->
    <header class="topbar">

        <div class="topbar-left">

            <h1>Sistema de Tickets</h1>
            <p>Gestión de soporte técnico</p>

        </div>


        <div class="topbar-user">

            <div class="user-info">
                <strong>Técnico</strong>
                <span>Soporte</span>
            </div>

            <div class="user-avatar">
                TE
            </div>

        </div>

    </header>


    <!-- CONTENIDO -->
    <main class="main-content">

        <div class="content-container">


            <!-- ENCABEZADO -->
            <div class="page-header-row">

                <div class="page-header">

                    <h2>Tickets pendientes</h2>

                    <p>
                        Atiende las solicitudes respetando
                        el orden de llegada de la cola FIFO.
                    </p>

                </div>


                <form method="post"
                      action="<%= request.getContextPath() %>/tecnico/atender">

                    <button type="submit"
                            class="btn btn-primary"
                            <%= colaVacia ? "disabled" : "" %>>

                        Atender siguiente

                    </button>

                </form>

            </div>


            <!-- MENSAJES -->

            <% if ("atendido".equals(msg)) { %>

                <div class="alert alert-success">
                    El ticket fue enviado a atención correctamente.
                </div>

            <% } %>


            <% if ("resuelto".equals(msg)) { %>

                <div class="alert alert-success">
                    El ticket fue marcado como resuelto.
                </div>

            <% } %>


            <% if ("vacia".equals(msg)) { %>

                <div class="alert alert-error">
                    No hay tickets pendientes por atender.
                </div>

            <% } %>


            <% if ("error".equals(msg)) { %>

                <div class="alert alert-error">
                    Ocurrió un error al guardar los cambios.
                </div>

            <% } %>


            <!-- COLA FIFO -->
            <div class="card">

                <div class="card-header">

                    <div>

                        <h3>Cola de atención FIFO</h3>

                        <p>
                            <%= tamanio %>
                            ticket<%= tamanio == 1 ? "" : "s" %>
                            esperando atención.
                            El primer ticket de la lista es
                            el siguiente en ser atendido.
                        </p>

                    </div>

                    <span class="badge badge-pending">
                        <%= tamanio %> pendientes
                    </span>

                </div>


                <% if (pendientes != null && !pendientes.isEmpty()) { %>

                    <div class="table-container">

                        <table class="table">

                            <thead>

                            <tr>
                                <th>Turno</th>
                                <th>Folio</th>
                                <th>Título</th>
                                <th>Solicitado por</th>
                                <th>Correo</th>
                                <th>Prioridad</th>
                                <th>Estado</th>
                            </tr>

                            </thead>

                            <tbody>

                            <%
                                int posicion = 1;

                                for (Ticket ticket : pendientes) {
                            %>

                                <tr>

                                    <td>
                                        <strong>#<%= posicion++ %></strong>
                                    </td>

                                    <td>
                                        <strong>
                                            <%= ticket.getFolio() %>
                                        </strong>
                                    </td>

                                    <td>
                                        <%= ticket.getTitulo() %>
                                    </td>

                                    <td>
                                        <%= ticket.getNombreUsuario() != null
                                                ? ticket.getNombreUsuario()
                                                : "-" %>
                                    </td>

                                    <td>
                                        <%= ticket.getUsuario() %>
                                    </td>

                                    <td>

                                        <%
                                            String prioridad =
                                                    ticket.getPrioridad();

                                            String clasePrioridad =
                                                    "badge-progress";

                                            if ("Alta".equalsIgnoreCase(prioridad)) {
                                                clasePrioridad = "badge-danger";
                                            } else if ("Media".equalsIgnoreCase(prioridad)) {
                                                clasePrioridad = "badge-pending";
                                            }
                                        %>

                                        <span class="badge <%= clasePrioridad %>">
                                            <%= prioridad %>
                                        </span>

                                    </td>

                                    <td>

                                        <span class="badge badge-pending">
                                            Pendiente
                                        </span>

                                    </td>

                                </tr>

                            <% } %>

                            </tbody>

                        </table>

                    </div>

                <% } else { %>

                    <div class="empty-state">

                        <h3>No hay tickets pendientes</h3>

                        <p>
                            La cola de atención se encuentra vacía.
                        </p>

                    </div>

                <% } %>

            </div>


            <!-- EN PROCESO -->
            <div class="card"
                 style="margin-top: 25px;">

                <div class="card-header">

                    <div>

                        <h3>Tickets en proceso</h3>

                        <p>
                            Tickets que ya fueron retirados de la
                            cola y actualmente están siendo atendidos.
                        </p>

                    </div>

                    <span class="badge badge-progress">

                        <%= enProceso == null
                                ? 0
                                : enProceso.size() %>
                        en proceso

                    </span>

                </div>


                <% if (enProceso != null && !enProceso.isEmpty()) { %>

                    <div class="table-container">

                        <table class="table">

                            <thead>

                            <tr>
                                <th>Folio</th>
                                <th>Título</th>
                                <th>Solicitado por</th>
                                <th>Correo</th>
                                <th>Prioridad</th>
                                <th>Estado</th>
                                <th>Acción</th>
                            </tr>

                            </thead>

                            <tbody>

                            <% for (Ticket ticket : enProceso) { %>

                                <tr>

                                    <td>
                                        <strong>
                                            <%= ticket.getFolio() %>
                                        </strong>
                                    </td>

                                    <td>
                                        <%= ticket.getTitulo() %>
                                    </td>

                                    <td>
                                        <%= ticket.getNombreUsuario() != null
                                                ? ticket.getNombreUsuario()
                                                : "-" %>
                                    </td>

                                    <td>
                                        <%= ticket.getUsuario() %>
                                    </td>

                                    <td>
                                        <%= ticket.getPrioridad() %>
                                    </td>

                                    <td>

                                        <span class="badge badge-progress">
                                            En proceso
                                        </span>

                                    </td>

                                    <td>

                                        <form method="post"
                                              action="<%= request.getContextPath() %>/tecnico/resolver">

                                            <input type="hidden"
                                                   name="folio"
                                                   value="<%= ticket.getFolio() %>">

                                            <button type="submit"
                                                    class="btn btn-success">

                                                Resolver

                                            </button>

                                        </form>

                                    </td>

                                </tr>

                            <% } %>

                            </tbody>

                        </table>

                    </div>

                <% } else { %>

                    <div class="empty-state">

                        <h3>No hay tickets en proceso</h3>

                        <p>
                            Al atender el siguiente ticket de la cola,
                            aparecerá en esta sección.
                        </p>

                    </div>

                <% } %>

            </div>

        </div>

    </main>

</div>

</body>
</html>
