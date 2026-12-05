package models;

import java.util.Random;

public class Distribuciones {
    private static final Random random = new Random();

    public static double triangular(double min, double moda, double max) {
        double u = random.nextDouble();
        double puntoCorte = (moda - min) / (max - min);

        if (u < puntoCorte) {
            return min + Math.sqrt(u * (max - min) * (moda - min));
        } else {
            return max - Math.sqrt((1 - u) * (max - min) * (max - moda));
        }
    }
}