package mx.edu.utez.sistematickets.structure;

import mx.edu.utez.sistematickets.model.Ticket;

import java.util.ArrayList;
import java.util.List;

//el ultimo ticket atendido queda en la cima

public class PilaHistorial {
    // ultimo ticket atendido
    private NodoHistorial cima;
    // cuantos hay
    private int tamanio;

    public PilaHistorial(){
        this.cima = null;
        this.tamanio = 0;
    }

    // pone el ticket en la cima
    public synchronized void apilar(Ticket ticket){
        if (ticket == null) {
            throw new IllegalArgumentException("El ticket no puede ser null");
        }
        NodoHistorial nuevo = new NodoHistorial(ticket);
        nuevo.setSiguiente(cima);
        cima = nuevo;
        tamanio++;
    }

    // saca el de la cima, null si esta vacia
    public synchronized Ticket desapilar() {
        if (estaVacia()) {
            return null;
        }
        Ticket retirado = cima.getTicket();
        cima = cima.getSiguiente();
        tamanio--;
        return retirado;
    }

    // ve la cima sin sacarla
    public synchronized Ticket consultarCima() {
        return estaVacia() ? null : cima.getTicket();
    }

    public synchronized boolean estaVacia() {
        return cima == null;
    }

    public synchronized int tamanio() {
        return tamanio;
    }

    public synchronized void vaciar() {
        cima = null;
        tamanio = 0;
    }

    // de la cima al fondo
    public synchronized List<Ticket> recorrer() {
        List<Ticket> tickets = new ArrayList<>();
        NodoHistorial actual = cima;
        while (actual != null) {
            tickets.add(actual.getTicket());
            actual = actual.getSiguiente();
        }
        return tickets;
    }
}
