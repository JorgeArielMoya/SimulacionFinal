package models;

public class Inventario {
    public static int cantidad = 200;

    public void reordenar ()
    {
        if (cantidad <= 60)
        {
            cantidad = 200;
            System.out.println("Se ha producido un reorden el inventario volvio a 200");
        }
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
}