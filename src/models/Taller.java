package models;

import java.util.LinkedList;
import java.util.Queue;

public class Taller 
{
    private static final double REPARACION_MEDIA = 60;

    private boolean ocupado = false;
    private Queue<Camion> colaEspera = new LinkedList<>();

    public boolean estaLibre() 
    {
        return !ocupado;
    }

    public double iniciarReparacion() 
    {
        ocupado = true;
        return Distribuciones.exponencial(REPARACION_MEDIA);
    }

    public void esperar(Camion camion) 
    {
        colaEspera.add(camion);
    }

    public Camion terminarReparacion() 
    {
        ocupado = false;
        return colaEspera.poll();
    }

    public int getCamionesEnEspera() 
    {
        return colaEspera.size();
    }
}