package mx.edu.utez.sistematickets.algorithm;

import mx.edu.utez.sistematickets.model.Ticket;
import java.util.ArrayList;
import java.util.List;

public class OrdenamientoTickets {

    // Ordena una COPIA de la lista de tickets por prioridad (ALTA -> MEDIA -> BAJA)
    // utilizando el algoritmo de Selección (Selection Sort), sin modificar la colección original.
    public static List<Ticket> ordenarPorPrioridadSeleccion(List<Ticket> ticketsOriginales) {
        List<Ticket> copia = new ArrayList<>();
        if (ticketsOriginales == null) {
            return copia;
        }
        copia.addAll(ticketsOriginales);

        int n = copia.size();
        for (int i = 0; i < n - 1; i++) {
            int indiceMayorPrioridad = i;

            for (int j = i + 1; j < n; j++) {
                int pesoActual = obtenerPesoPrioridad(copia.get(j).getPrioridad());
                int pesoSeleccionado = obtenerPesoPrioridad(copia.get(indiceMayorPrioridad).getPrioridad());

                // Menor peso = mayor urgencia (1 = ALTA, 2 = MEDIA, 3 = BAJA)
                if (pesoActual < pesoSeleccionado) {
                    indiceMayorPrioridad = j;
                }
            }

            if (indiceMayorPrioridad != i) {
                Ticket temp = copia.get(i);
                copia.set(i, copia.get(indiceMayorPrioridad));
                copia.set(indiceMayorPrioridad, temp);
            }
        }

        return copia;
    }


    // Ordena una COPIA de la lista por folio de forma ascendente (requisito previo
    // indispensable para ejecutar la búsqueda binaria).
    public static List<Ticket> ordenarPorFolioSeleccion(List<Ticket> ticketsOriginales) {
        List<Ticket> copia = new ArrayList<>();
        if (ticketsOriginales == null) {
            return copia;
        }
        copia.addAll(ticketsOriginales);

        int n = copia.size();
        for (int i = 0; i < n - 1; i++) {
            int indiceMenor = i;

            for (int j = i + 1; j < n; j++) {
                String folioJ = copia.get(j).getFolio() != null ? copia.get(j).getFolio().trim() : "";
                String folioMenor = copia.get(indiceMenor).getFolio() != null ? copia.get(indiceMenor).getFolio().trim() : "";

                if (folioJ.compareToIgnoreCase(folioMenor) < 0) {
                    indiceMenor = j;
                }
            }

            if (indiceMenor != i) {
                Ticket temp = copia.get(i);
                copia.set(i, copia.get(indiceMenor));
                copia.set(indiceMenor, temp);
            }
        }

        return copia;
    }

    private static int obtenerPesoPrioridad(String prioridad) {
        if (prioridad == null) return 4;
        switch (prioridad.trim().toUpperCase()) {
            case "ALTA":
                return 1;
            case "MEDIA":
                return 2;
            case "BAJA":
                return 3;
            default:
                return 4;
        }
    }
}