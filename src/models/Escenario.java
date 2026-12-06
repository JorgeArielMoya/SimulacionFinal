package models;

public class Escenario {
    private String nombre;
    private int cantMuelles;
    private int cantMecanicos;
    private double probAveria;
    private double minsRevision; 

    public Escenario(String nombre, int cantMuelles, int cantMecanicos, double probAveria, double minsRevision) 
    {
        this.nombre = nombre;
        this.cantMuelles = cantMuelles;
        this.cantMecanicos = cantMecanicos;
        this.probAveria = probAveria;
        this.minsRevision = minsRevision;
    }

    public String getNombre() 
    {
        return nombre;
    }

    public int getCantMuelles() 
    {
        return cantMuelles;
    }

    public int getCantMecanicos() 
    {
        return cantMecanicos;
    }

    public double getProbAveria() 
    {
        return probAveria;
    }

    public double getMinsRevision() 
    {
        return minsRevision;
    }
}