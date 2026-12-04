package mx.edu.utez.sistematickets.algorithm;

import mx.edu.utez.sistematickets.model.Ticket;
import java.util.List;

public class BusquedaBinariaTickets {


    // Busca un ticket por su folio en memoria utilizando Búsqueda Binaria.
    // Trabaja sobre una COPIA ordenada por folio sin alterar la lista original ni hacer SQL.
    // @param ticketsOriginales Lista de tickets cargados desde BD.
    // @param folioBuscado      Folio a localizar (ej. "TCK-001").
    // @return El objeto Ticket si existe, o null si no se encuentra.
    public static Ticket buscarPorFolio(List<Ticket> ticketsOriginales, String folioBuscado) {
        if (ticketsOriginales == null || ticketsOriginales.isEmpty() || folioBuscado == null || folioBuscado.trim().isEmpty()) {
            return null;
        }

        // Obtener una COPIA ordenada por folio para garantizar la precondición de búsqueda binaria
        List<Ticket> listaOrdenada = OrdenamientoTickets.ordenarPorFolioSeleccion(ticketsOriginales);
        String objetivo = folioBuscado.trim();

        int izquierda = 0;
        int derecha = listaOrdenada.size() - 1;

        // Búsqueda binaria clásica
        while (izquierda <= derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            Ticket ticketMedio = listaOrdenada.get(medio);
            String folioMedio = ticketMedio.getFolio() != null ? ticketMedio.getFolio().trim() : "";

            int comparacion = folioMedio.compareToIgnoreCase(objetivo);

            if (comparacion == 0) {
                return ticketMedio; // Ticket encontrado
            } else if (comparacion < 0) {
                izquierda = medio + 1; // Buscar en la mitad derecha
            } else {
                derecha = medio - 1; // Buscar en la mitad izquierda
            }
        }

        return null; // No encontrado
    }
}