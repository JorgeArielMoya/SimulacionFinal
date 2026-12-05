package modelos;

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
}
