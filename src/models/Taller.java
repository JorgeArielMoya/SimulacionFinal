package models;

import java.util.LinkedList;
import java.util.Queue;

public class Taller 
{
    private static final double REPARACION_MEDIA = 60;

    private int cantMecanicos;
    private int mecanicosOcupados = 0;
    private Queue<Camion> colaEspera = new LinkedList<>();

    public Taller(int cantMecanicos) 
    {
        this.cantMecanicos = cantMecanicos;
    }

    public boolean hayMecanicoLibre() 
    {
        return mecanicosOcupados < cantMecanicos;
    }

    public int getMecanicosOcupados() 
    {
        return mecanicosOcupados;
    }

    public double iniciarReparacion() 
    {
        mecanicosOcupados++;
        return Distribuciones.exponencial(REPARACION_MEDIA);
    }

    public void esperar(Camion camion) 
    {
        colaEspera.add(camion);
    }

    public Camion terminarReparacion() 
    {
        mecanicosOcupados--;
        return colaEspera.poll();
    }

    public int getCamionesEnEspera() 
    {
        return colaEspera.size();
    }
}