package models;

public class Evento implements Comparable<Evento> 
{
    private double tiempo;
    private TipoEvento tipo;
    private Camion camion; 

    public Evento(double tiempo, TipoEvento tipo) 
    {
        this.tiempo = tiempo;
        this.tipo = tipo;
    }

    public Evento(double tiempo, TipoEvento tipo, Camion camion) 
    {
        this.tiempo = tiempo;
        this.tipo = tipo;
        this.camion = camion;
    }

    public double getTiempo() 
    {
        return tiempo;
    }

    public TipoEvento getTipo() 
    {
        return tipo;
    }

    public Camion getCamion() 
    {
        return camion;
    }

    @Override
    public int compareTo(Evento otro) 
    {
        return Double.compare(this.tiempo, otro.tiempo);
    }
}