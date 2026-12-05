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
        this.frente = null;
        this.fin = null;
        this.tamanio = 0;
    }

    // Agrega un ticket al final de la cola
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

    // Retira y devuelve el ticket que está al frente
    public synchronized Ticket desencolar() {

        if (estaVacia()) {
            return null;
        }

        Ticket atendido = frente.getTicket();

        frente = frente.getSiguiente();

        if (frente == null) {
            fin = null;
        }

        tamanio--;

        return atendido;
    }

    // Permite consultar el primer ticket sin eliminarlo
    public synchronized Ticket consultarPrimero() {

        if (estaVacia()) {
            return null;
        }

        return frente.getTicket();
    }

    // Indica si la cola está vacía
    public synchronized boolean estaVacia() {
        return frente == null;
    }

    // Devuelve la cantidad de tickets en la cola
    public synchronized int tamanio() {
        return tamanio;
    }

    // Recorre la cola y devuelve los tickets en una lista
    // sin modificar el contenido de la cola
    public synchronized List<Ticket> recorrer() {

        List<Ticket> tickets = new ArrayList<>();

        NodoTicket actual = frente;

        while (actual != null) {
            tickets.add(actual.getTicket());
            actual = actual.getSiguiente();
        }

        return tickets;
    }

    // Vacía completamente la cola.
    // Se utiliza cuando reconstruimos la cola
    // con los tickets almacenados en Oracle.
    public synchronized void vaciar() {
        frente = null;
        fin = null;
        tamanio = 0;
    }
}