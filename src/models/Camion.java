package models;

public class Camion 
{
    private boolean estaDisponible;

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
}