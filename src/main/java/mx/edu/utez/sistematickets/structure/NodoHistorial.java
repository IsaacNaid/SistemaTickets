package mx.edu.utez.sistematickets.structure;

import mx.edu.utez.sistematickets.model.Ticket;


// Nodo de la pila

public class NodoHistorial {
    // ticket atendido
    private Ticket ticket;
    // el de abajo
    private NodoHistorial siguiente;

    public NodoHistorial(Ticket ticket){
        this.ticket = ticket;
        this.siguiente = null;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public NodoHistorial getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoHistorial siguiente) {
        this.siguiente = siguiente;
    }
}
