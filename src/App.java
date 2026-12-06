import models.Camion;

public class App {
    public static void main(String[] args) throws Exception {
        final int CANT_CAMION = 6;
        final int MINS_JORNADA = 960;
        final int DIAS_SIM = 30;
        final int CANT_MUELLES = 2;
        final double MEDIA_LLEGADA = 25;

        // Prueba rápida: un camión sale a ruta 5 veces seguidas
        Camion camion = new Camion();
        double tiempo = 0;
        for (int i = 1; i <= 5; i++) {
            camion.salirARuta(tiempo);
            double viaje = camion.getTiempoRegreso() - tiempo;
            tiempo = camion.getTiempoRegreso();
            camion.regresar(tiempo);

            System.out.println("Viaje " + i + ": " + Math.round(viaje) + " min"
                    + " | regresa en el min " + Math.round(tiempo)
                    + " | disponible: " + camion.isEstaDisponible());
        }
    }
}