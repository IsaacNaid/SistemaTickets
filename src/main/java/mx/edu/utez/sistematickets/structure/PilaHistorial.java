package mx.edu.utez.sistematickets.structure;

import mx.edu.utez.sistematickets.model.Ticket;

import java.util.ArrayList;
import java.util.List;

/**
 * TAD PilaHistorial (LIFO) con nodos enlazados.
 * Guarda el historial de tickets atendidos: el último atendido queda en la cima.
 *   cima -> [T-003] -> [T-002] -> [T-001] -> null
 */

public class PilaHistorial {
    // último ticket atendido
    private NodoHistorial cima;
    // cuántos tickets hay en el historial
    private int tamanio;

    public PilaHistorial(){
        this.cima = null;
        this.tamanio = 0;
    }

    //aqui coloca el ticket en la cima
    public synchronized void apilar(Ticket ticket){
        if (ticket == null) {
            throw new IllegalArgumentException("El ticket no puede ser null");
        }
        NodoHistorial nuevo = new NodoHistorial(ticket);
        nuevo.setSiguiente(cima); //el nuevo apuntara a la cima anterior
        cima = nuevo; //el nuevo pasa a ser la cima
        tamanio++;
    }

    //Retira y devuelve el ticket de la cima; sera nullo si la pila llegara a estar vacia
    public synchronized Ticket desapilar() {
        if (estaVacia()) {
            return null;
        }
        Ticket retirado = cima.getTicket();
        cima = cima.getSiguiente();
        tamanio--;
        return retirado;
    }

    //Aqui Devuelve el ticket de la cima sin retirarlo, estara nullo si esta vacia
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

    //Aqui recorremos de la cima al fondo (mas reciente primero) y devuelve una copia
    //No modifica la pila.  0(n)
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
