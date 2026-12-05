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

    // Estructura 3: pila LIFO con los tickets atendidos
    private static final PilaHistorial pilaHistorial = new PilaHistorial();

    // DAO que se comunica con Oracle
    private static final TicketDAO ticketDAO = new TicketDAO();

    // Se utiliza para generar folios consecutivos
    private static int contadorFolios = 0;

    // Evita cargar varias veces los mismos datos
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
     * Carga los tickets guardados en Oracle.
     *
     * La lista general contiene todos los tickets.
     * La cola solamente contiene los tickets PENDIENTES.
     *
     * Este método solamente realiza la carga una vez.
     */
    public static synchronized void cargarDatos() {

        if (datosCargados) {
            return;
        }

        listaGeneral.clear();
        colaPendientes.vaciar();

        List<Ticket> ticketsBD = ticketDAO.listarTodos();

        for (Ticket ticket : ticketsBD) {

            listaGeneral.add(ticket);

            if (Ticket.PENDIENTE.equals(ticket.getEstado())) {
                colaPendientes.encolar(ticket);
            }
        }

        // Recuperamos el último folio para continuar la numeración
        contadorFolios = ticketDAO.obtenerUltimoNumeroFolio();

        datosCargados = true;

        System.out.println("===== DATOS CARGADOS DESDE ORACLE =====");
        System.out.println("Tickets totales: " + listaGeneral.size());
        System.out.println("Tickets pendientes: " + colaPendientes.tamanio());
        System.out.println("Ultimo numero de folio: " + contadorFolios);
        System.out.println("========================================");
    }
}