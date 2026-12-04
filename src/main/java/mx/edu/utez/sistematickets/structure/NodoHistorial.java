package mx.edu.utez.sistematickets.structure;

import mx.edu.utez.sistematickets.model.Ticket;


//Nodo de la pila de historial, aqui guarda una referencia al ticket atendido
//(no una copia para aclarar) y al nodo que esta debajo de la pila

public class NodoHistorial {
    //el ticket que se atendio
    private Ticket ticket;
    //el nodo que quedo debajo en la pila (es nullo es el fondo)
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
