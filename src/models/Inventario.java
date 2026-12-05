package models;

public class Inventario {
    private static final int NIVEL_MAXIMO = 200;
    private static final int PUNTO_REORDEN = 60;  
    private static final double LEAD_MEDIA = 180;
    private static final double LEAD_DESV = 25;

    public static int cantidad = NIVEL_MAXIMO;

    private boolean ordenEnTransito = false;
    private double tiempoLlegadaOrden;

    public boolean surtir(int unidades) 
    {
        if (cantidad >= unidades) 
        {
            cantidad -= unidades;
            return true;
        }
        return false;
    }

    public void reordenar(double tiempoActual) 
    {
        if (cantidad <= PUNTO_REORDEN && !ordenEnTransito) 
        {
            ordenEnTransito = true;
            tiempoLlegadaOrden = tiempoActual + Distribuciones.normal(LEAD_MEDIA, LEAD_DESV);
            System.out.println("Min " + Math.round(tiempoActual) + ": se emite orden de compra (llega en el min "
                    + Math.round(tiempoLlegadaOrden) + ")");
        }
    }

    public void recibirOrden(double tiempoActual) 
    {
        if (ordenEnTransito && tiempoActual >= tiempoLlegadaOrden) 
        {
            cantidad = NIVEL_MAXIMO;
            ordenEnTransito = false;
            System.out.println("Min " + Math.round(tiempoActual) + ": llegó la orden, inventario vuelve a "
                    + NIVEL_MAXIMO);
        }
    }

    public boolean isOrdenEnTransito() 
    {
        return ordenEnTransito;
    }
}