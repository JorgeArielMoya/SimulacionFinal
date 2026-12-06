package models;

public class Resultados 
{
    public double[] ciclo;
    public double[] utilMuelles;
    public double[] utilMecanicos;
    public double[] stockouts;
    public double[] operativos;
    public double[] enTaller;

    public Resultados(int replicas) 
    {
        ciclo = new double[replicas];
        utilMuelles = new double[replicas];
        utilMecanicos = new double[replicas];
        stockouts = new double[replicas];
        operativos = new double[replicas];
        enTaller = new double[replicas];
    }
}