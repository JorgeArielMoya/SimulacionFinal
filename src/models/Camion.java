package models;

public class Camion 
{
    private static final double VIAJE_MEDIA = 90;
    private static final double VIAJE_DESV = 15;
    private static final double VIAJE_MINIMO = 45;
    private static final double PROB_AVERIA = 0.15;

    private boolean estaDisponible;
    private boolean enRuta;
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
        enRuta = true;
        tiempoRegreso = tiempoActual + Distribuciones.normalTruncada(VIAJE_MEDIA, VIAJE_DESV, VIAJE_MINIMO);
    }

    public boolean regresar(double tiempoActual) 
    {
        if (enRuta && tiempoActual >= tiempoRegreso) 
        {
            enRuta = false;
            return true;
        }
        return false;
    }

    public boolean requiereMantenimiento() 
    {
        return Distribuciones.ocurre(PROB_AVERIA);
    }
}