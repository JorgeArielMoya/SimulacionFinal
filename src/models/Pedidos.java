package models;

public class Pedidos 
{
    private int cantidad;
    private boolean enBackorder;

    public Pedidos(int cantidad) 
    {
        this.cantidad = cantidad;
        this.enBackorder = false;
    }

    public int getCantidad() 
    {
        return cantidad;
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