package modelo.obra;

// Partida de Albanileria (peso 25% en el avance ponderado de la torre).
public class PartidaAlbanileria extends Partida {

    public static final String NOMBRE = "Albanileria";
    public static final double PESO = 0.25;

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public double getPeso() {
        return PESO;
    }
}
