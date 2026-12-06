package models;

public class Camion {
    private static final double VIAJE_MEDIA = 90;
    private static final double VIAJE_DESV = 15;
    private static final double VIAJE_MINIMO = 45;
    private static final double PROB_AVERIA = 0.15;

    private int id;
    private EstadoCamion estado;
    private Pedidos pedido;

    public Camion(int id) 
    {
        this.id = id;
        this.estado = EstadoCamion.DISPONIBLE;
    }

    public int getId() 
    {
        return id;
    }

    public EstadoCamion getEstado() 
    {
        return estado;
    }

    public void setEstado(EstadoCamion estado) 
    {
        this.estado = estado;
    }

    public Pedidos getPedido() 
    {
        return pedido;
    }

    public void setPedido(Pedidos pedido) 
    {
        this.pedido = pedido;
    }

    public boolean isEstaDisponible() 
    {
        return estado == EstadoCamion.DISPONIBLE;
    }

    public double duracionViaje() 
    {
        return Distribuciones.normalTruncada(VIAJE_MEDIA, VIAJE_DESV, VIAJE_MINIMO);
    }

    public boolean requiereMantenimiento() 
    {
        return Distribuciones.ocurre(PROB_AVERIA);
    }
}