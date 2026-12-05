package mx.edu.utez.sistematickets.structure;

import mx.edu.utez.sistematickets.model.Ticket;

import java.util.ArrayList;
import java.util.List;

/**
 * TAD ColaTickets.
 * Funciona con el principio FIFO:
 * el primer ticket que entra es el primero que sale.
 */
public class ColaTickets {

    private NodoTicket frente;
    private NodoTicket fin;
    private int tamanio;

    public ColaTickets() {
        frente = null;
        fin = null;
        tamanio = 0;
    }

    public synchronized void encolar(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("El ticket no puede ser null");
        }

        NodoTicket nuevo = new NodoTicket(ticket);

        if (estaVacia()) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }

        fin = nuevo;
        tamanio++;
    }

    public synchronized Ticket desencolar() {
        if (estaVacia()) {
            return null;
        }

        Ticket ticket = frente.getTicket();
        frente = frente.getSiguiente();
        tamanio--;

        if (frente == null) {
            fin = null;
            tamanio = 0;
        }

        return ticket;
    }

    public synchronized Ticket consultarPrimero() {
        if (estaVacia()) {
            return null;
        }

        return frente.getTicket();
    }

    public synchronized boolean estaVacia() {
        return frente == null;
    }

    public synchronized int tamanio() {
        return tamanio;
    }

    public synchronized List<Ticket> recorrer() {
        List<Ticket> lista = new ArrayList<>();
        NodoTicket actual = frente;

        while (actual != null) {
            lista.add(actual.getTicket());
            actual = actual.getSiguiente();
        }

        return lista;
    }

    public synchronized void vaciar() {
        frente = null;
        fin = null;
        tamanio = 0;
    }
}
