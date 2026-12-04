package mx.edu.utez.sistematickets.structure;

import mx.edu.utez.sistematickets.model.Ticket;

import java.util.ArrayList;
import java.util.List;

public class ColaTickets {

    private NodoTicket frente;
    private NodoTicket fin;
    private int tamanio;

    public ColaTickets() {
        frente = null;
        fin = null;
        tamanio = 0;
    }

    public void encolar(Ticket ticket) {
        NodoTicket nuevo = new NodoTicket(ticket);
        if (estaVacia()) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }
        fin = nuevo;
        tamanio++;
    }

    public Ticket desencolar() {
        if (estaVacia()) {
            return null;
        }
        Ticket ticket = frente.getTicket();
        frente = frente.getSiguiente();
        tamanio--;
        if (frente == null) {   // se vació: fin también debe ser null
            fin = null;
            tamanio = 0;
        }
        return ticket;
    }

    public Ticket consultarPrimero() {
        return estaVacia() ? null : frente.getTicket();
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamanio() {
        return tamanio;
    }

    public List<Ticket> recorrer() {
        List<Ticket> lista = new ArrayList<>();
        NodoTicket actual = frente;
        while (actual != null) {
            lista.add(actual.getTicket());
            actual = actual.getSiguiente();
        }
        return lista;
    }
}
