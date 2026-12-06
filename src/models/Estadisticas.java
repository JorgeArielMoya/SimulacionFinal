package models;

public class Estadisticas 
{
    public static double media(double[] datos) 
    {
        double suma = 0;
        for (double d : datos) 
        {
            suma += d;
        }
        return suma / datos.length;
    }

    public static double desviacion(double[] datos) 
    {
        double m = media(datos);
        double suma = 0;
        for (double d : datos) 
        {
            suma += (d - m) * (d - m);
        }
        return Math.sqrt(suma / (datos.length - 1));
    }
}