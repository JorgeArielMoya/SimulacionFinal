package models;

public class Inventario 
{
    private static final int NIVEL_MAXIMO = 200;  
    private static final int PUNTO_REORDEN = 60;   
    private static final double LEAD_MEDIA = 180;
    private static final double LEAD_DESV = 25;

    private int cantidad = NIVEL_MAXIMO;
    private boolean ordenEnTransito = false;

    public int getCantidad() 
    {
        return cantidad;
    }

    public boolean surtir(int unidades) 
    {
        if (cantidad >= unidades) 
        {
            cantidad -= unidades;
            return true;
        }
        return false;
    }

    public double reordenar() 
    {
        if (cantidad <= PUNTO_REORDEN && !ordenEnTransito) 
        {
            ordenEnTransito = true;
            return Distribuciones.normal(LEAD_MEDIA, LEAD_DESV);
        }
        return -1;
    }

    public void recibirOrden() 
    {
        cantidad = NIVEL_MAXIMO;
        ordenEnTransito = false;
    }
}