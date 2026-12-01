package modelo.obra;

import modelo.ventas.ValidacionException;
import util.Formato;

// Partida de obra de una torre (RF06): estructuras, albanileria, instalaciones
// y acabados. Abstracta: cada subclase define su nombre y su peso dentro del
// avance ponderado de la torre (polimorfismo).
public abstract class Partida {

    private double porcentajeAvance;

    public abstract String getNombre();

    // Proporcion de la partida en el avance total (las cuatro suman 1.0).
    public abstract double getPeso();

    // Registra el nuevo porcentaje: entre 0 y 100 y nunca menor al actual.
    public void actualizarAvance(double nuevoPorcentaje) throws ValidacionException {
        if (nuevoPorcentaje < 0 || nuevoPorcentaje > 100) {
            throw new ValidacionException("El avance de " + getNombre() + " debe estar entre 0% y 100%.");
        }
        if (nuevoPorcentaje < porcentajeAvance) {
            throw new ValidacionException("El avance de " + getNombre() + " no puede retroceder: ya esta en "
                    + Formato.redondear(porcentajeAvance) + "%.");
        }
        porcentajeAvance = Formato.redondear(nuevoPorcentaje);
    }

    // Cuanto aporta esta partida al avance de la torre.
    public double getAporte() {
        return porcentajeAvance * getPeso();
    }

    public double getPorcentajeAvance() {
        return porcentajeAvance;
    }

    public boolean estaTerminada() {
        return porcentajeAvance >= 100;
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
