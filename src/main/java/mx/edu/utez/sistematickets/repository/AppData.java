package mx.edu.utez.sistematickets.repository;

import mx.edu.utez.sistematickets.model.Ticket;
import mx.edu.utez.sistematickets.structure.ColaTickets;
import mx.edu.utez.sistematickets.structure.PilaHistorial;

import java.util.ArrayList;
import java.util.List;

public class AppData {

    // Estructura 1: lista general de tickets
    private static final List<Ticket> listaGeneral = new ArrayList<>();

    // Estructura 2: cola FIFO de tickets pendientes
    private static final ColaTickets colaPendientes = new ColaTickets();

    // Estructura 3: pila LIFO de tickets atendidos
    private static final PilaHistorial pilaHistorial = new PilaHistorial();

    private static final TicketDAO ticketDAO = new TicketDAO();
    private static final HistorialDAO historialDAO = new HistorialDAO();

    private static int contadorFolios = 0;
    private static boolean datosCargados = false;

    private AppData() {
    }

    public static List<Ticket> getListaGeneral() {
        cargarDatos();
        return listaGeneral;
    }

    public static ColaTickets getColaPendientes() {
        cargarDatos();
        return colaPendientes;
    }

    public static PilaHistorial getPilaHistorial() {
        cargarDatos();
        return pilaHistorial;
    }

    public static synchronized String generarFolio() {
        cargarDatos();

        contadorFolios++;

        return String.format("T-%03d", contadorFolios);
    }

    public static Ticket buscarPorFolio(String folio) {

        cargarDatos();

        for (Ticket ticket : listaGeneral) {

            if (ticket.getFolio().equalsIgnoreCase(folio)) {
                return ticket;
            }
        }

        return null;
    }

    /**
     * Carga las estructuras en memoria usando los datos de Oracle.
     *
     * Lista:
     * contiene todos los tickets.
     *
     * Cola:
     * contiene solamente los tickets PENDIENTES.
     *
     * Pila:
     * contiene los tickets que ya fueron ATENDIDOS.
     */
    public static synchronized void cargarDatos() {

        if (datosCargados) {
            return;
        }

        listaGeneral.clear();
        colaPendientes.vaciar();
        pilaHistorial.vaciar();

        // -----------------------------
        // LISTA GENERAL Y COLA FIFO
        // -----------------------------

        List<Ticket> ticketsBD = ticketDAO.listarTodos();

        for (Ticket ticket : ticketsBD) {

            listaGeneral.add(ticket);

            if (Ticket.PENDIENTE.equals(ticket.getEstado())) {
                colaPendientes.encolar(ticket);
            }
        }

        // -----------------------------
        // PILA LIFO
        // -----------------------------

        List<Ticket> historialBD =
                historialDAO.listarAtendidos();

        /*
         * listarAtendidos() devuelve:
         * más antiguo -> más reciente.
         *
         * Al apilarlos en ese orden,
         * el más reciente termina arriba.
         */
        for (Ticket ticket : historialBD) {

            /*
             * Usamos el objeto de listaGeneral cuando existe.
             * Así todas las estructuras comparten el mismo Ticket
             * y cualquier cambio de estado se refleja correctamente.
             */
            Ticket ticketGeneral = null;

            for (Ticket actual : listaGeneral) {
                if (actual.getFolio().equalsIgnoreCase(ticket.getFolio())) {
                    ticketGeneral = actual;
                    break;
                }
            }

            if (ticketGeneral != null) {
                pilaHistorial.apilar(ticketGeneral);
            } else {
                pilaHistorial.apilar(ticket);
            }
        }

        contadorFolios =
                ticketDAO.obtenerUltimoNumeroFolio();

        datosCargados = true;

        System.out.println(
                "===== DATOS CARGADOS DESDE ORACLE ====="
        );

        System.out.println(
                "Tickets totales: " + listaGeneral.size()
        );

        System.out.println(
                "Tickets pendientes: " + colaPendientes.tamanio()
        );

        System.out.println(
                "Tickets en historial: " + pilaHistorial.tamanio()
        );

        System.out.println(
                "Ultimo numero de folio: " + contadorFolios
        );

        System.out.println(
                "========================================"
        );
    }
}
