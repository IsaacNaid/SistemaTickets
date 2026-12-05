<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="mx.edu.utez.sistematickets.model.Ticket" %>
<%!
    // Escapa texto para mostrarlo seguro en HTML
    private static String h(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String badgePrioridad(String p) {
        if (p == null) return "badge-progress";
        switch (p.toLowerCase()) {
            case "alta":  return "badge-danger";
            case "media": return "badge-pending";
            default:      return "badge-progress";
        }
    }

    private static String badgeEstado(String e) {
        if (e == null) return "badge-pending";
        switch (e) {
            case "EN_PROCESO": return "badge-progress";
            case "RESUELTO":   return "badge-resolved";
            default:           return "badge-pending";
        }
    }
%>
<%
    String ctx = request.getContextPath();
    List<Ticket> historial = (List<Ticket>) request.getAttribute("historial");
    Integer total = (Integer) request.getAttribute("totalHistorial");
    Ticket cima = (Ticket) request.getAttribute("cima");
    if (total == null) total = 0;
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Historial reciente | Sistema de Tickets</title>
    <link rel="stylesheet" href="<%= ctx %>/assets/css/styles.css">
</head>
<body>

<div class="app-layout">

    <!-- SIDEBAR -->
    <aside class="sidebar">
        <div class="sidebar-header">
            <div class="sidebar-brand">
                <div class="sidebar-logo">ST</div>
                <div class="sidebar-brand-text">
                    <h2>Sistema de Tickets</h2>
                    <span>Soporte Técnico</span>
                </div>
            </div>
        </div>

        <nav class="sidebar-menu">
            <p class="sidebar-title">Menú</p>
            <a href="<%= request.getContextPath() %>/tecnico/inicio" class="sidebar-link">
                <span class="sidebar-icon">⌂</span> Inicio
            </a>
            <a href="<%= ctx %>/tecnico/pendientes" class="sidebar-link">
                <span class="sidebar-icon">≡</span> Tickets pendientes
            </a>
            <a href="<%= ctx %>/tecnico/historial" class="sidebar-link active">
                <span class="sidebar-icon">↺</span> Historial reciente
            </a>
        </nav>

        <div class="sidebar-footer">
            <a href="<%= ctx %>/" class="sidebar-link">
                <span class="sidebar-icon">↪</span> Cerrar sesión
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
                <span>Soporte técnico</span>
            </div>
            <div class="user-avatar">TC</div>
        </div>
    </header>

    <!-- CONTENIDO -->
    <main class="main-content">
        <div class="content-container">

            <div class="page-header-row">
                <div class="page-header">
                    <h2>Historial reciente</h2>
                    <p>Tickets atendidos, del más reciente al más antiguo (pila LIFO).</p>
                </div>
                <a href="<%= ctx %>/tecnico/pendientes" class="btn btn-secondary">Ver pendientes</a>
            </div>

            <!-- Datos de la pila -->
            <div class="cards-grid">
                <div class="stat-card">
                    <div class="stat-info">
                        <span>Tickets en el historial</span>
                        <strong><%= total %></strong>
                    </div>
                    <div class="stat-icon">↺</div>
                </div>
                <div class="stat-card">
                    <div class="stat-info">
                        <span>Cima (último atendido)</span>
                        <strong><%= cima != null ? h(cima.getFolio()) : "—" %></strong>
                    </div>
                    <div class="stat-icon">▲</div>
                </div>
            </div>

            <!-- Contenido de la pila, de la cima al fondo -->
            <div class="card">
                <div class="card-header">
                    <div>
                        <h3>Tickets atendidos</h3>
                        <p>El primero de la tabla es la cima: el último ticket que se atendió.</p>
                    </div>
                </div>

                <% if (historial == null || historial.isEmpty()) { %>
                <div class="empty-state">
                    <h3>Todavía no hay tickets atendidos</h3>
                    <p>Cuando atiendas un ticket desde «Tickets pendientes», aparecerá aquí.</p>
                    <a href="<%= ctx %>/tecnico/pendientes" class="btn btn-primary">Ir a pendientes</a>
                </div>
                <% } else { %>
                <div class="table-container">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>Posición</th>
                            <th>Folio</th>
                            <th>Asunto</th>
                            <th>Categoría</th>
                            <th>Prioridad</th>
                            <th>Estado actual</th>
                            <th>Usuario</th>
                        </tr>
                        </thead>
                        <tbody>
                        <% int pos = 1; for (Ticket t : historial) { %>
                        <tr>
                            <td><%= pos == 1 ? "1 (cima)" : String.valueOf(pos) %></td>
                            <td><strong><%= h(t.getFolio()) %></strong></td>
                            <td><%= h(t.getTitulo()) %></td>
                            <td><%= h(t.getCategoria()) %></td>
                            <td><span class="badge <%= badgePrioridad(t.getPrioridad()) %>"><%= h(t.getPrioridad()) %></span></td>
                            <td><span class="badge <%= badgeEstado(t.getEstado()) %>"><%= h(t.getEstado()) %></span></td>
                            <td><%= h(t.getUsuario()) %></td>
                        </tr>
                        <% pos++; } %>
                        </tbody>
                    </table>
                </div>
                <% } %>
            </div>

        </div>
    </main>

</div>

</body>
</html>
