<%--
  Created by IntelliJ IDEA.
  User: memol
  Date: 19/11/2026
  Time: 10:46 p.m.
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, mx.edu.utez.sistematickets.model.Ticket" %>
<%
    List<Ticket> pendientes = (List<Ticket>) request.getAttribute("pendientes");
    boolean colaVacia = (Boolean) request.getAttribute("colaVacia");
    int tamanio = (Integer) request.getAttribute("tamanioCola");
    String msg = request.getParameter("msg");
    List<Ticket> enProceso = (List<Ticket>) request.getAttribute("enProceso");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Pendientes</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/styles.css">
</head>
<body>
    <h2>Cola de pendientes (FIFO) - <%= tamanio %> ticket(s)</h2>

    <% if ("atendido".equals(msg)) { %><p>Ticket atendido.</p><% } %>
    <% if ("resuelto".equals(msg)) { %><p>Ticket resuelto.</p><% } %>
    <% if ("vacia".equals(msg))    { %><p>No hay tickets pendientes.</p><% } %>
    <% if ("error".equals(msg))    { %><p>Ocurrió un error al guardar.</p><% } %>

    <form method="post" action="<%= request.getContextPath() %>/tecnico/atender">
        <button type="submit" <%= colaVacia ? "disabled" : "" %>>Atender siguiente</button>
    </form>

    <table>
        <tr><th>Posición</th><th>Folio</th><th>Título</th><th>Prioridad</th><th>Estado</th></tr>
        <% int pos = 1;
           for (Ticket t : pendientes) { %>
        <tr>
            <td><%= pos++ %></td>
            <td><%= t.getFolio() %></td>
            <td><%= t.getTitulo() %></td>
            <td><%= t.getPrioridad() %></td>
            <td><%= t.getEstado() %></td>
        </tr>
        <% } %>
    </table>
    <h2>En proceso</h2>

    <table>
        <tr><th>Folio</th><th>Título</th><th>Prioridad</th><th>Estado</th><th>Acción</th></tr>
        <% for (Ticket t : enProceso) { %>
        <tr>
            <td><%= t.getFolio() %></td>
            <td><%= t.getTitulo() %></td>
            <td><%= t.getPrioridad() %></td>
            <td><%= t.getEstado() %></td>
            <td>
                <form method="post" action="<%= request.getContextPath() %>/tecnico/resolver">
                    <input type="hidden" name="folio" value="<%= t.getFolio() %>">
                    <button type="submit">Resolver</button>
                </form>
            </td>
        </tr>
        <% } %>
    </table>
</body>
</html>