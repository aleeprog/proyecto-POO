package modelo.ventas;

import java.time.LocalDate;

// Fecha del sistema. Permite "adelantar dias" para demostrar en la sustentacion
// que una separacion vence a los 15 dias o que una venta cae en morosidad.
public final class Reloj {

    private static int diasSimulados = 0;

    private Reloj() {
    }

    public static LocalDate hoy() {
        return LocalDate.now().plusDays(diasSimulados);
    }

    public static void avanzarDias(int dias) {
        diasSimulados += dias;
    }

    public static void reiniciar() {
        diasSimulados = 0;
    }

    public static int getDiasSimulados() {
        return diasSimulados;
    }
}
