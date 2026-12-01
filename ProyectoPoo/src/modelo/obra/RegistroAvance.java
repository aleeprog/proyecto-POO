package modelo.obra;

import java.time.LocalDate;

// Cada vez que un Ingeniero Residente registra avance queda una linea de
// historial. Sirve para la trazabilidad y para el reporte de productividad (RF08).
public class RegistroAvance {

    private final LocalDate fecha;
    private final String codigoProyecto;
    private final int torre;
    private final String partida;
    private final double porcentajeAnterior;
    private final double porcentajeNuevo;
    private final String usuarioIngeniero;
    private final String nombreIngeniero;

    public RegistroAvance(LocalDate fecha, String codigoProyecto, int torre, String partida,
            double porcentajeAnterior, double porcentajeNuevo, String usuarioIngeniero, String nombreIngeniero) {
        this.fecha = fecha;
        this.codigoProyecto = codigoProyecto;
        this.torre = torre;
        this.partida = partida;
        this.porcentajeAnterior = porcentajeAnterior;
        this.porcentajeNuevo = porcentajeNuevo;
        this.usuarioIngeniero = usuarioIngeniero;
        this.nombreIngeniero = nombreIngeniero;
    }

    // Puntos porcentuales que avanzo la partida en este registro.
    public double getIncremento() {
        return porcentajeNuevo - porcentajeAnterior;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getCodigoProyecto() {
        return codigoProyecto;
    }

    public int getTorre() {
        return torre;
    }

    public String getPartida() {
        return partida;
    }

    public double getPorcentajeAnterior() {
        return porcentajeAnterior;
    }

    public double getPorcentajeNuevo() {
        return porcentajeNuevo;
    }

    public String getUsuarioIngeniero() {
        return usuarioIngeniero;
    }

    public String getNombreIngeniero() {
        return nombreIngeniero;
    }
}
