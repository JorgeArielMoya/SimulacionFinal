import java.util.LinkedList;
import java.util.Queue;
import models.Camion;
import models.Distribuciones;
import models.EstadoCamion;
import models.Evento;
import models.FEL;
import models.Inventario;
import models.Pedidos;
import models.Taller;
import models.TipoEvento;

public class App {
    static final int CANT_CAMION = 6;
    static final int MINS_JORNADA = 960;
    static final int DIAS_SIM = 30;
    static final int CANT_MUELLES = 2;
    static final double MEDIA_LLEGADA = 25;

    static final boolean MODO_TRAZA = true;
    static final int MAX_TRAZA = 50;

    static FEL fel = new FEL();
    static double reloj = 0;
    static Camion[] camiones = new Camion[CANT_CAMION];
    static Inventario inventario = new Inventario();
    static Taller taller = new Taller();
    static Queue<Pedidos> colaCarga = new LinkedList<>();  // lotes surtidos esperando camión
    static Queue<Pedidos> backorders = new LinkedList<>(); // lotes esperando inventario
    static int muellesLibres = CANT_MUELLES;

    static int contadorEventos = 0;
    static boolean trazando = false;

    public static void main(String[] args) throws Exception {
        final double TIEMPO_TOTAL = (double) DIAS_SIM * MINS_JORNADA;

        for (int i = 0; i < CANT_CAMION; i++) {
            camiones[i] = new Camion(i + 1);
        }

        fel.agregar(new Evento(Distribuciones.exponencial(MEDIA_LLEGADA), TipoEvento.LLEGADA_PEDIDO));

        while (!fel.estaVacia()) {
            Evento evento = fel.siguiente();
            if (evento.getTiempo() > TIEMPO_TOTAL) {
                break;
            }
            reloj = evento.getTiempo();
            contadorEventos++;
            trazando = MODO_TRAZA && contadorEventos <= MAX_TRAZA;

            Camion camion = evento.getCamion();
            traza("#" + contadorEventos + " | Min " + Math.round(reloj) + " | " + evento.getTipo()
                    + (camion != null ? " | Camion " + camion.getId() : ""));

            switch (evento.getTipo()) {
                case LLEGADA_PEDIDO:
                    llegadaPedido();
                    break;
                case FIN_CARGA:
                    finCarga(camion);
                    break;
                case REGRESO_CAMION:
                    regresoCamion(camion);
                    break;
                case FIN_REPARACION:
                    finReparacion(camion);
                    break;
                case LLEGADA_ORDEN:
                    llegadaOrden();
                    break;
            }
        }
    }

    static void llegadaPedido() {
        Pedidos lote = new Pedidos(Distribuciones.uniformeDiscreta(10, 25));

        if (inventario.surtir(lote.getCantidad())) {
            colaCarga.add(lote);
            traza("    Lote de " + lote.getCantidad() + " u. surtido | inventario: " + Inventario.cantidad);
        } else {
            lote.setEnBackorder(true);
            backorders.add(lote);
            traza("    Lote de " + lote.getCantidad() + " u. en BACKORDER | inventario: " + Inventario.cantidad);
        }

        revisarReorden();
        fel.agregar(new Evento(reloj + Distribuciones.exponencial(MEDIA_LLEGADA), TipoEvento.LLEGADA_PEDIDO));
        asignarCamiones();
    }

    static void llegadaOrden() {
        inventario.recibirOrden();
        traza("    Llego la orden de compra | inventario: " + Inventario.cantidad);

        // Los backorders se surten en orden de llegada
        while (!backorders.isEmpty() && inventario.surtir(backorders.peek().getCantidad())) {
            Pedidos lote = backorders.poll();
            lote.setEnBackorder(false);
            colaCarga.add(lote);
            traza("    Backorder de " + lote.getCantidad() + " u. surtido | inventario: " + Inventario.cantidad);
        }

        revisarReorden();
        asignarCamiones();
    }

    static void revisarReorden() {
        double leadTime = inventario.reordenar();
        if (leadTime > 0) {
            fel.agregar(new Evento(reloj + leadTime, TipoEvento.LLEGADA_ORDEN));
            traza("    Orden de compra emitida (llega en el min " + Math.round(reloj + leadTime) + ")");
        }
    }

    // Camiones disponibles entran a los muelles libres mientras haya lotes esperando
    static void asignarCamiones() {
        while (muellesLibres > 0 && !colaCarga.isEmpty()) {
            Camion camion = buscarCamionDisponible();
            if (camion == null) {
                return;
            }
            colaCarga.poll();
            muellesLibres--;
            cambiarEstado(camion, EstadoCamion.CARGANDO);

            double carga = Distribuciones.triangular(20, 30, 50);
            fel.agregar(new Evento(reloj + carga, TipoEvento.FIN_CARGA, camion));
        }
    }

    static void finCarga(Camion camion) {
        muellesLibres++;
        cambiarEstado(camion, EstadoCamion.EN_RUTA);
        fel.agregar(new Evento(reloj + camion.duracionViaje(), TipoEvento.REGRESO_CAMION, camion));
        asignarCamiones();
    }

    static void regresoCamion(Camion camion) {
        if (camion.requiereMantenimiento()) {
            cambiarEstado(camion, EstadoCamion.EN_TALLER);
            if (taller.estaLibre()) {
                fel.agregar(new Evento(reloj + taller.iniciarReparacion(), TipoEvento.FIN_REPARACION, camion));
            } else {
                taller.esperar(camion);
                traza("    Mecanico ocupado: camiones esperando en taller: " + taller.getCamionesEnEspera());
            }
        } else {
            cambiarEstado(camion, EstadoCamion.DISPONIBLE);
            asignarCamiones();
        }
    }

    static void finReparacion(Camion camion) {
        cambiarEstado(camion, EstadoCamion.DISPONIBLE);

        Camion siguiente = taller.terminarReparacion();
        if (siguiente != null) {
            fel.agregar(new Evento(reloj + taller.iniciarReparacion(), TipoEvento.FIN_REPARACION, siguiente));
            traza("    El mecanico toma el camion " + siguiente.getId());
        }
        asignarCamiones();
    }

    static Camion buscarCamionDisponible() {
        for (Camion camion : camiones) {
            if (camion.isEstaDisponible()) {
                return camion;
            }
        }
        return null;
    }

    static void cambiarEstado(Camion camion, EstadoCamion nuevo) {
        traza("    Camion " + camion.getId() + ": " + camion.getEstado() + " -> " + nuevo);
        camion.setEstado(nuevo);
    }

    static void traza(String mensaje) {
        if (trazando) {
            System.out.println(mensaje);
        }
    }
}