package modelo.obra;

// Partida de Acabados (peso 15% en el avance ponderado de la torre).
public class PartidaAcabados extends Partida {

    public static final String NOMBRE = "Acabados";
    public static final double PESO = 0.15;

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public double getPeso() {
        return PESO;
    }
}
