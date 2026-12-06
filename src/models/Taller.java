package models;

import java.util.LinkedList;
import java.util.Queue;

public class Taller 
{
    private static final double REPARACION_MEDIA = 60;

    private Camion camionEnReparacion;
    private double tiempoFinReparacion;
    private Queue<Camion> colaEspera = new LinkedList<>();

    public void recibir(Camion camion, double tiempoActual) 
    {
        if (camionEnReparacion == null) 
        {
            iniciarReparacion(camion, tiempoActual);
        } 
        
        else 
        {
            colaEspera.add(camion);
        }
    }

    private void iniciarReparacion(Camion camion, double tiempoActual) 
    {
        camionEnReparacion = camion;
        tiempoFinReparacion = tiempoActual + Distribuciones.exponencial(REPARACION_MEDIA);
    }

    public Camion actualizar(double tiempoActual) 
    {
        if (camionEnReparacion != null && tiempoActual >= tiempoFinReparacion) 
        {
            Camion reparado = camionEnReparacion;
            reparado.setEstaDisponible(true);
            camionEnReparacion = null;

            if (!colaEspera.isEmpty()) 
            {
                iniciarReparacion(colaEspera.poll(), tiempoActual);
            }
            return reparado;
        }
        return null;
    }

    public int getCamionesEnEspera()
    {
        return colaEspera.size();
    }
}