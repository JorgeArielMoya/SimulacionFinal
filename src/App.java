import models.Distribuciones;
import models.Evento;
import models.FEL;
import models.TipoEvento;

public class App {
    public static void main(String[] args) throws Exception {
        final int CANT_CAMION = 6;
        final int MINS_JORNADA = 960;
        final int DIAS_SIM = 30;
        final int CANT_MUELLES = 2;
        final double MEDIA_LLEGADA = 25;

        FEL fel = new FEL();
        double reloj = 0;
        boolean terminar = false;

        // Eventos iniciales (TEMPORAL: la prueba termina en el min 200)
        fel.agregar(new Evento(Distribuciones.exponencial(MEDIA_LLEGADA), TipoEvento.LLEGADA_PEDIDO));
        fel.agregar(new Evento(200, TipoEvento.FIN_SIMULACION));

        // Motor: sacar el siguiente evento, avanzar el reloj y procesarlo
        while (!fel.estaVacia() && !terminar) {
            Evento evento = fel.siguiente();
            reloj = evento.getTiempo();

            switch (evento.getTipo()) {
                case LLEGADA_PEDIDO:
                    System.out.println("Min " + Math.round(reloj) + ": llegó un lote de pedidos");
            
                    fel.agregar(new Evento(reloj + Distribuciones.exponencial(MEDIA_LLEGADA),
                            TipoEvento.LLEGADA_PEDIDO));
                    break;
                case FIN_SIMULACION:
                    System.out.println("Min " + Math.round(reloj) + ": fin de la simulación");
                    terminar = true;
                    break;
                default:
                    break;
            }
        }
    }
}