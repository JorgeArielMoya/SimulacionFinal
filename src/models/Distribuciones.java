package models;

import java.util.Random;

public class Distribuciones 
{
    private static Random random = new Random();

    public static void setSemilla(long semilla) 
    {
        random = new Random(semilla);
    }

    public static double triangular(double min, double moda, double max) 
    {
        double u = random.nextDouble();
        double puntoCorte = (moda - min) / (max - min);

        if (u < puntoCorte) 
        {
            return min + Math.sqrt(u * (max - min) * (moda - min));
        } 

        else 
        {
            return max - Math.sqrt((1 - u) * (max - min) * (max - moda));
        }
    }

    public static double exponencial(double media) 
    {
        double u = random.nextDouble();
        return -media * Math.log(1 - u);
    }

    public static int uniformeDiscreta(int min, int max) 
    {
        return min + random.nextInt(max - min + 1);
    }

    public static double normal(double media, double desviacion) 
    {
        return media + desviacion * random.nextGaussian();
    }

    public static double normalTruncada(double media, double desviacion, double minimo) 
    {
        double valor = normal(media, desviacion);
        
        while (valor < minimo) 
        {
            valor = normal(media, desviacion);
        }
        return valor;
    }

    public static boolean ocurre(double probabilidad) 
    {
        return random.nextDouble() < probabilidad;
    }
}