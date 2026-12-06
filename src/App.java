import models.Camion;
import models.Taller;

public class App {
    public static void main(String[] args) throws Exception {
        final int CANT_CAMION = 6;
        final int MINS_JORNADA = 960;
        final int DIAS_SIM = 30;
        final int CANT_MUELLES = 2;
        final double MEDIA_LLEGADA = 25;

        Camion[] camiones = new Camion[CANT_CAMION];
        for (int i = 0; i < CANT_CAMION; i++) {
            camiones[i] = new Camion();
        }

        Taller taller = new Taller();

        for (int minuto = 0; minuto <= MINS_JORNADA; minuto++) {
            for (int i = 0; i < CANT_CAMION; i++) {
                Camion camion = camiones[i];

                if (camion.regresar(minuto)) {
                    if (camion.requiereMantenimiento()) {
                        taller.recibir(camion, minuto);
                        System.out.println("Min " + minuto + ": camión " + (i + 1)
                                + " regresó y se AVERIÓ (en espera en taller: "
                                + taller.getCamionesEnEspera() + ")");
                    } else {
                        camion.setEstaDisponible(true);
                    }
                }

                if (camion.isEstaDisponible()) {
                    camion.salirARuta(minuto);
                }
            }

            Camion reparado = taller.actualizar(minuto);
            if (reparado != null) {
                for (int i = 0; i < CANT_CAMION; i++) {
                    if (camiones[i] == reparado) {
                        System.out.println("Min " + minuto + ": camión " + (i + 1) + " reparado");
                    }
                }
            }
        }
    }
}