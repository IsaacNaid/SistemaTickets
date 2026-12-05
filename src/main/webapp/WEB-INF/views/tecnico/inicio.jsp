<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="mx.edu.utez.sistematickets.model.Ticket" %>
<%
    Integer pendientes = (Integer) request.getAttribute("pendientes");
    Integer enProceso = (Integer) request.getAttribute("enProceso");
    Integer resueltos = (Integer) request.getAttribute("resueltos");
    Ticket proximoTicket = (Ticket) request.getAttribute("proximoTicket");

    if (pendientes == null) pendientes = 0;
    if (enProceso == null) enProceso = 0;
    if (resueltos == null) resueltos = 0;
%>
<!DOCTYPE html>
<html lang="es">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inicio Técnico | Sistema de Tickets</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/styles.css">
</head>

<body>

<div class="app-layout">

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
               class="sidebar-link active">
                <span class="sidebar-icon">⌂</span>
                Inicio
            </a>

            <a href="<%= request.getContextPath() %>/tecnico/pendientes"
               class="sidebar-link">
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


    <main class="main-content">

        <div class="content-container">

            <div class="page-header">

                <h2>Bienvenido</h2>

                <p>
                    Consulta y atiende las solicitudes de soporte técnico.
                </p>

            </div>


            <div class="cards-grid">

                <div class="stat-card">

                    <div class="stat-info">
                        <span>Tickets pendientes</span>
                        <strong><%= pendientes %></strong>
                    </div>

                    <div class="stat-icon">
                        ≡
                    </div>

                </div>


                <div class="stat-card">

                    <div class="stat-info">
                        <span>En proceso</span>
                        <strong><%= enProceso %></strong>
                    </div>

                    <div class="stat-icon">
                        ◷
                    </div>

                </div>


                <div class="stat-card">

                    <div class="stat-info">
                        <span>Resueltos</span>
                        <strong><%= resueltos %></strong>
                    </div>

                    <div class="stat-icon">
                        ✓
                    </div>

                </div>

            </div>


            <div class="card">

                <div class="card-header">

                    <div>
                        <h3>Próximo ticket por atender</h3>

                        <p>
                            Los tickets se atienden en el orden
                            en que fueron registrados.
                        </p>
                    </div>

                </div>


                <% if (proximoTicket != null) { %>

                    <div class="ticket-preview">

                        <div class="ticket-preview-info">

                            <span class="ticket-folio">
                                <%= proximoTicket.getFolio() %>
                            </span>

                            <h3>
                                <%= proximoTicket.getTitulo() %>
                            </h3>

                            <p>
                                Prioridad:
                                <strong><%= proximoTicket.getPrioridad() %></strong>

                                &nbsp; · &nbsp;

                                Estado:
                                <strong><%= proximoTicket.getEstado() %></strong>
                            </p>

                        </div>

                        <a href="<%= request.getContextPath() %>/tecnico/pendientes"
                           class="btn btn-primary">
                            Ver cola de atención
                        </a>

                    </div>

                <% } else { %>

                    <div class="empty-state">

                        <h3>No hay tickets pendientes</h3>

                        <p>
                            Cuando un usuario registre un ticket,
                            aparecerá aquí para ser atendido.
                        </p>

                        <a href="<%= request.getContextPath() %>/tecnico/pendientes"
                           class="btn btn-primary">
                            Ver tickets pendientes
                        </a>

                    </div>

                <% } %>

            </div>

        </div>

    </main>

</div>

</body>
</html>
