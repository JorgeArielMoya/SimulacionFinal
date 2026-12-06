package models;

import java.util.PriorityQueue;

public class FEL {
    private PriorityQueue<Evento> eventos = new PriorityQueue<>();

    public void agregar(Evento evento) {
        eventos.add(evento);
    }

    public Evento siguiente() {
        return eventos.poll();
    }

    public boolean estaVacia() {
        return eventos.isEmpty();
    }
}
