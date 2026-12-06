package models;

public class Pedidos 
{
    private int cantidad;
    private double tiempoLlegada;
    private boolean enBackorder;

    public Pedidos(int cantidad, double tiempoLlegada) 
    {
        this.cantidad = cantidad;
        this.tiempoLlegada = tiempoLlegada;
        this.enBackorder = false;
    }

    public int getCantidad() 
    {
        return cantidad;
    }

    public double getTiempoLlegada() 
    {
        return tiempoLlegada;
    }

    public boolean isEnBackorder() 
    {
        return enBackorder;
    }

    public void setEnBackorder(boolean enBackorder) 
    {
        this.enBackorder = enBackorder;
    }
}