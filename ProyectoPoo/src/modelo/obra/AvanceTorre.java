package modelo.obra;

import modelo.ventas.ValidacionException;
import util.Formato;

// Avance de obra de una torre de un proyecto (RF06).
// Guarda sus cuatro partidas en un arreglo y calcula el avance ponderado.
public class AvanceTorre {

    public static final String[] PARTIDAS = {
        PartidaEstructuras.NOMBRE, PartidaAlbanileria.NOMBRE,
        PartidaInstalaciones.NOMBRE, PartidaAcabados.NOMBRE
    };

    private final String codigoProyecto;
    private final int torre;
    private final Partida[] partidas = {
        new PartidaEstructuras(), new PartidaAlbanileria(),
        new PartidaInstalaciones(), new PartidaAcabados()
    };

    public AvanceTorre(String codigoProyecto, int torre) {
        this.codigoProyecto = codigoProyecto;
        this.torre = torre;
    }

    public Partida buscarPartida(String nombre) {
        for (Partida p : partidas) {
            if (p.getNombre().equalsIgnoreCase(nombre)) {
                return p;
            }
        }
        return null;
    }

    // Actualiza una partida y devuelve el porcentaje que tenia antes.
    public double registrarAvance(String nombrePartida, double porcentaje) throws ValidacionException {
        Partida partida = buscarPartida(nombrePartida);
        if (partida == null) {
            throw new ValidacionException("Seleccione una partida valida.");
        }
        double anterior = partida.getPorcentajeAvance();
        partida.actualizarAvance(porcentaje);
        return anterior;
    }

    // Avance ponderado: suma de (avance de la partida x su peso).
    public double calcularAvancePonderado() {
        double total = 0;
        for (Partida p : partidas) {
            total += p.getAporte();
        }
        return Formato.redondear(total);
    }

    // La torre se puede entregar solo con 100% de avance.
    public boolean estaAl100() {
        return calcularAvancePonderado() >= 99.995;
    }

    public String getEstadoObra() {
        double avance = calcularAvancePonderado();
        if (avance >= 99.995) {
            return "Terminada";
        }
        return avance <= 0 ? "Sin iniciar" : "En construccion";
    }

    public String getCodigoProyecto() {
        return codigoProyecto;
    }

    public int getTorre() {
        return torre;
    }

    public int getCantidadPartidas() {
        return partidas.length;
    }

    public Partida getPartida(int i) {
        return partidas[i];
    }
}
