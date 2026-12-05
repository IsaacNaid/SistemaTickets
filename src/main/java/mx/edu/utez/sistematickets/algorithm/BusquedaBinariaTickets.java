package mx.edu.utez.sistematickets.algorithm;

import mx.edu.utez.sistematickets.model.Ticket;
import java.util.List;

public class BusquedaBinariaTickets {


    // Busqueda binaria por folio sobre una copia ordenada
    public static Ticket buscarPorFolio(List<Ticket> ticketsOriginales, String folioBuscado) {
        if (ticketsOriginales == null || ticketsOriginales.isEmpty() || folioBuscado == null || folioBuscado.trim().isEmpty()) {
            return null;
        }

        // Primero hay que ordenar por folio
        List<Ticket> listaOrdenada = OrdenamientoTickets.ordenarPorFolioSeleccion(ticketsOriginales);
        String objetivo = folioBuscado.trim();

        int izquierda = 0;
        int derecha = listaOrdenada.size() - 1;

        while (izquierda <= derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            Ticket ticketMedio = listaOrdenada.get(medio);
            String folioMedio = ticketMedio.getFolio() != null ? ticketMedio.getFolio().trim() : "";

            int comparacion = folioMedio.compareToIgnoreCase(objetivo);

            if (comparacion == 0) {
                return ticketMedio;
            } else if (comparacion < 0) {
                izquierda = medio + 1;
            } else {
                derecha = medio - 1;
            }
        }

        return null;
    }
}