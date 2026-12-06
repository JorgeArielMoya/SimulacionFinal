import java.util.LinkedList;
import java.util.Queue;
import java.util.function.Function;
import models.Camion;
import models.Distribuciones;
import models.Escenario;
import models.EstadoCamion;
import models.Estadisticas;
import models.Evento;
import models.FEL;
import models.Inventario;
import models.Pedidos;
import models.Resultados;
import models.Taller;
import models.TipoEvento;

public class App 
{
    static final int CANT_CAMION = 6;
    static final int MINS_JORNADA = 960;
    static final int DIAS_SIM = 30;
    static final double MEDIA_LLEGADA = 25;

    static final int CANT_REPLICAS = 25;
    static final long SEMILLA_BASE = 12345; 

    static final boolean MODO_TRAZA = true;
    static final int MAX_TRAZA = 50;
    static final int PAUSA_MS = 500;

    static final Escenario[] ESCENARIOS = {
        new Escenario("Base (referencia)", 2, 1, 0.15, 0),
        new Escenario("Escenario 1: tercer muelle", 3, 1, 0.15, 0),
        new Escenario("Escenario 2: 2do mecanico y preventivo", 2, 2, 0.05, 10)
    };
    static final String[] ETIQUETAS = {"Base", "Esc. 1", "Esc. 2"};

    static Escenario esc; 
    static FEL fel;
    static double reloj;
    static Camion[] camiones;
    static Inventario inventario;
    static Taller taller;
    static Queue<Pedidos> colaCarga;  
    static Queue<Pedidos> backorders;
    static int muellesLibres;

    static int contadorEventos;
    static boolean trazando;

    static int lotesLlegados;
    static int lotesBackorder;
    static int pedidosDespachados;
    static double sumaCiclos;
    static double ultimoTiempo;
    static double areaMuellesOcupados;
    static double areaMecanicosOcupados;
    static double areaCamionesEnTaller;

    public static void main(String[] args) throws Exception 
    {
        Resultados[] resultados = new Resultados[ESCENARIOS.length];

        for (int e = 0; e < ESCENARIOS.length; e++) 
        {
            System.out.println("\nEjecutando escenario: " + ESCENARIOS[e].getNombre() + " ");
            resultados[e] = new Resultados(CANT_REPLICAS);

            for (int r = 1; r <= CANT_REPLICAS; r++) 
            {
                ejecutarReplica(ESCENARIOS[e], resultados[e], r, SEMILLA_BASE + r);
            }
        }

        imprimirReporte(resultados);
    }

    static void ejecutarReplica(Escenario escenario, Resultados res, int numero, long semilla) throws InterruptedException
    {
        final double TIEMPO_TOTAL = (double) DIAS_SIM * MINS_JORNADA;

        esc = escenario;
        Distribuciones.setSemilla(semilla);
        fel = new FEL();
        reloj = 0;
        inventario = new Inventario();
        taller = new Taller(esc.getCantMecanicos());
        colaCarga = new LinkedList<>();
        backorders = new LinkedList<>();
        muellesLibres = esc.getCantMuelles();
        contadorEventos = 0;
        lotesLlegados = 0;
        lotesBackorder = 0;
        pedidosDespachados = 0;
        sumaCiclos = 0;
        ultimoTiempo = 0;
        areaMuellesOcupados = 0;
        areaMecanicosOcupados = 0;
        areaCamionesEnTaller = 0;

        camiones = new Camion[CANT_CAMION];

        for (int i = 0; i < CANT_CAMION; i++) 
        {
            camiones[i] = new Camion(i + 1);
        }

        fel.agregar(new Evento(Distribuciones.exponencial(MEDIA_LLEGADA), TipoEvento.LLEGADA_PEDIDO));

        while (!fel.estaVacia()) 
        {
            Evento evento = fel.siguiente();
            acumularEstadisticas(Math.min(evento.getTiempo(), TIEMPO_TOTAL));

            if (evento.getTiempo() > TIEMPO_TOTAL) 
            {
                break;
            }

            reloj = evento.getTiempo();
            contadorEventos++;
            trazando = MODO_TRAZA && numero == 1 && contadorEventos <= MAX_TRAZA;

            Camion camion = evento.getCamion();

            traza("#" + contadorEventos + " | Min " + Math.round(reloj) + " | " + evento.getTipo()
                    + (camion != null ? " | Camion " + camion.getId() : ""));
            
            if (trazando)
            {
                Thread.sleep(PAUSA_MS);
            }

            switch (evento.getTipo()) 
            {
                case LLEGADA_PEDIDO:
                    llegadaPedido();
                    break;

                case FIN_CARGA:
                    finCarga(camion);
                    break;

                case REGRESO_CAMION:
                    regresoCamion(camion);
                    break;

                case FIN_REVISION:
                    evaluarAveria(camion);
                    break;

                case FIN_REPARACION:
                    finReparacion(camion);
                    break;

                case LLEGADA_ORDEN:
                    llegadaOrden();
                    break;
            }
        }

        int i = numero - 1;
        res.ciclo[i] = sumaCiclos / pedidosDespachados;
        res.utilMuelles[i] = areaMuellesOcupados / (esc.getCantMuelles() * TIEMPO_TOTAL) * 100;
        res.utilMecanicos[i] = areaMecanicosOcupados / (esc.getCantMecanicos() * TIEMPO_TOTAL) * 100;
        res.stockouts[i] = (double) lotesBackorder / lotesLlegados * 100;
        res.enTaller[i] = areaCamionesEnTaller / TIEMPO_TOTAL;
        res.operativos[i] = CANT_CAMION - res.enTaller[i];
    }

    static void acumularEstadisticas(double hasta) 
    {
        double dt = hasta - ultimoTiempo;

        areaMuellesOcupados += (esc.getCantMuelles() - muellesLibres) * dt;
        areaMecanicosOcupados += taller.getMecanicosOcupados() * dt;

        int camionesEnTaller = 0;
        for (Camion camion : camiones) 
        {
            if (camion.getEstado() == EstadoCamion.EN_TALLER) 
            {
                camionesEnTaller++;
            }
        }
        areaCamionesEnTaller += camionesEnTaller * dt;
        ultimoTiempo = hasta;
    }

    static void llegadaPedido() 
    {
        lotesLlegados++;
        Pedidos lote = new Pedidos(Distribuciones.uniformeDiscreta(10, 25), reloj);

        if (inventario.surtir(lote.getCantidad()))  
        {
            colaCarga.add(lote);
            traza("Lote de " + lote.getCantidad() + " u. surtido | inventario: " + inventario.getCantidad());
        } 

        else 
        {
            lotesBackorder++;
            lote.setEnBackorder(true);
            backorders.add(lote);
            traza("Lote de " + lote.getCantidad() + " u. en BACKORDER | inventario: " + inventario.getCantidad());
        }

        revisarReorden();
        fel.agregar(new Evento(reloj + Distribuciones.exponencial(MEDIA_LLEGADA), TipoEvento.LLEGADA_PEDIDO));
        asignarCamiones();
    }

    static void llegadaOrden() 
    {
        inventario.recibirOrden();
        traza("Llego la orden de compra | inventario: " + inventario.getCantidad());

        while (!backorders.isEmpty() && inventario.surtir(backorders.peek().getCantidad())) {
            Pedidos lote = backorders.poll();
            lote.setEnBackorder(false);
            colaCarga.add(lote);
            traza("Backorder de " + lote.getCantidad() + " u. surtido | inventario: " + inventario.getCantidad());
        }

        revisarReorden();
        asignarCamiones();
    }

    static void revisarReorden() 
    {
        double leadTime = inventario.reordenar();
        if (leadTime > 0) {
            fel.agregar(new Evento(reloj + leadTime, TipoEvento.LLEGADA_ORDEN));
            traza("Orden de compra emitida (llega en el min " + Math.round(reloj + leadTime) + ")");
        }
    }

    static void asignarCamiones() 
    {
        while (muellesLibres > 0 && !colaCarga.isEmpty()) 
        {
            Camion camion = buscarCamionDisponible();

            if (camion == null) 
            {
                return;
            }

            camion.setPedido(colaCarga.poll());
            muellesLibres--;
            cambiarEstado(camion, EstadoCamion.CARGANDO);

            double carga = Distribuciones.triangular(20, 30, 50);
            fel.agregar(new Evento(reloj + carga, TipoEvento.FIN_CARGA, camion));
        }
    }

    static void finCarga(Camion camion) 
    {
        Pedidos lote = camion.getPedido();
        sumaCiclos += reloj - lote.getTiempoLlegada();
        pedidosDespachados++;
        camion.setPedido(null);

        muellesLibres++;
        cambiarEstado(camion, EstadoCamion.EN_RUTA);
        fel.agregar(new Evento(reloj + camion.duracionViaje(), TipoEvento.REGRESO_CAMION, camion));
        asignarCamiones();
    }

    static void regresoCamion(Camion camion) 
    {
        if (esc.getMinsRevision() > 0) 
        {
            cambiarEstado(camion, EstadoCamion.EN_TALLER);
            fel.agregar(new Evento(reloj + esc.getMinsRevision(), TipoEvento.FIN_REVISION, camion));
        } 

        else 
        {
            evaluarAveria(camion);
        }
    }

    static void evaluarAveria(Camion camion) 
    {
        if (camion.requiereMantenimiento(esc.getProbAveria())) 
        {
            if (camion.getEstado() != EstadoCamion.EN_TALLER) 
            {
                cambiarEstado(camion, EstadoCamion.EN_TALLER);
            }

            if (taller.hayMecanicoLibre()) 
            {
                fel.agregar(new Evento(reloj + taller.iniciarReparacion(), TipoEvento.FIN_REPARACION, camion));
            } 

            else 
            {
                taller.esperar(camion);
                traza("    Mecanicos ocupados: camiones esperando en taller: " + taller.getCamionesEnEspera());
            }
        } 
        else 
        {
            cambiarEstado(camion, EstadoCamion.DISPONIBLE);
            asignarCamiones();
        }
    }

    static void finReparacion(Camion camion) 
    {
        cambiarEstado(camion, EstadoCamion.DISPONIBLE);
        Camion siguiente = taller.terminarReparacion();
        
        if (siguiente != null) 
        {
            fel.agregar(new Evento(reloj + taller.iniciarReparacion(), TipoEvento.FIN_REPARACION, siguiente));
            traza("Un mecanico toma el camion " + siguiente.getId());
        }
        asignarCamiones();
    }

    static Camion buscarCamionDisponible() 
    {
        for (Camion camion : camiones) 
        {
            if (camion.isEstaDisponible()) 
            {
                return camion;
            }
        }
        return null;
    }

    static void cambiarEstado(Camion camion, EstadoCamion nuevo) 
    {
        traza("Camion " + camion.getId() + ": " + camion.getEstado() + " -> " + nuevo);
        camion.setEstado(nuevo);
    }

    static void traza(String mensaje) 
    {
        if (trazando) 
        {
            System.out.println(mensaje);
        }
    }

    static void imprimirReporte(Resultados[] resultados) 
    {
        for (int e = 0; e < ESCENARIOS.length; e++) 
        {
            Resultados res = resultados[e];
            System.out.println();
            System.out.println("=== " + ESCENARIOS[e].getNombre() + ": "+ CANT_REPLICAS + " replicas de " + DIAS_SIM + " dias ===");
            imprimirMetrica("Tiempo promedio de ciclo de un pedido (min)", res.ciclo);
            imprimirMetrica("Utilizacion de los muelles (%)", res.utilMuelles);
            imprimirMetrica("Utilizacion de los mecanicos (%)", res.utilMecanicos);
            imprimirMetrica("Pedidos con stockout (%)", res.stockouts);
            imprimirMetrica("Camiones operativos (promedio)", res.operativos);
            imprimirMetrica("Camiones en taller (promedio)", res.enTaller);
        }

        System.out.println();
        System.out.println("=== COMPARACION (medias entre replicas) ===");
        System.out.printf("%-46s", "");

        for (String etiqueta : ETIQUETAS) 
        {
            System.out.printf("%10s", etiqueta);
        }

        System.out.println();
        imprimirFila("Tiempo promedio de ciclo de un pedido (min)", resultados, res -> res.ciclo);
        imprimirFila("Utilizacion de los muelles (%)", resultados, res -> res.utilMuelles);
        imprimirFila("Utilizacion de los mecanicos (%)", resultados, res -> res.utilMecanicos);
        imprimirFila("Pedidos con stockout (%)", resultados, res -> res.stockouts);
        imprimirFila("Camiones operativos (promedio)", resultados, res -> res.operativos);
        imprimirFila("Camiones en taller (promedio)", resultados, res -> res.enTaller);
    }

    static void imprimirMetrica(String nombre, double[] datos) 
    {
        System.out.printf("%-46s media: %8.2f | desv. est.: %7.2f%n",nombre, Estadisticas.media(datos), Estadisticas.desviacion(datos));
    }

    static void imprimirFila(String nombre, Resultados[] resultados, Function<Resultados, double[]> metrica) 
    {
        System.out.printf("%-46s", nombre);
        for (Resultados res : resultados) {
            System.out.printf("%10.2f", Estadisticas.media(metrica.apply(res)));
        }
        System.out.println();
    }
}