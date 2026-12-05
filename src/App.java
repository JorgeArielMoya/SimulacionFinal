import models.Distribuciones;
import models.Inventario;
import models.Pedidos;

public class App {
    public static void main(String[] args) throws Exception {
        final int CANT_CAMION = 6;
        final int MINS_JORNADA = 960;
        final int DIAS_SIM = 30;
        final int CANT_MUELLES = 2;
        final double MEDIA_LLEGADA = 25;

        Inventario inventario = new Inventario();

        double tiempo = 0;
        for (int i = 0; i < 10; i++) {
            tiempo += Distribuciones.exponencial(MEDIA_LLEGADA);
            Pedidos lote = new Pedidos(Distribuciones.uniformeDiscreta(10, 25));

            if (!inventario.surtir(lote.getCantidad())) {
                lote.setEnBackorder(true);
            }

            System.out.println("Min " + Math.round(tiempo) + ": lote de " + lote.getCantidad()
                    + " | inventario: " + Inventario.cantidad
                    + (lote.isEnBackorder() ? " | BACKORDER" : ""));
        }
    }
}