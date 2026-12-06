package models;

public class Camion 
{
    private static final double VIAJE_MEDIA = 90;
    private static final double VIAJE_DESV = 15;
    private static final double VIAJE_MINIMO = 45;

    private boolean estaDisponible;
    private double tiempoRegreso;

    public Camion() 
    {
        this.estaDisponible = true;
    }

    public boolean isEstaDisponible() 
    {
        return estaDisponible;
    }

    public void setEstaDisponible(boolean estaDisponible) 
    {
        this.estaDisponible = estaDisponible;
    }

    public double getTiempoRegreso() 
    {
        return tiempoRegreso;
    }

    public void salirARuta(double tiempoActual) 
    {
        estaDisponible = false;
        tiempoRegreso = tiempoActual + Distribuciones.normalTruncada(VIAJE_MEDIA, VIAJE_DESV, VIAJE_MINIMO);
    }

    public void regresar(double tiempoActual) 
    {
        if (!estaDisponible && tiempoActual >= tiempoRegreso) {
            estaDisponible = true;
        }
    }
}