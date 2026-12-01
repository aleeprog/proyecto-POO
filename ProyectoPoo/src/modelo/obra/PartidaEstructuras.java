package modelo.obra;

// Partida de Estructuras (peso 40% en el avance ponderado de la torre).
public class PartidaEstructuras extends Partida {

    public static final String NOMBRE = "Estructuras";
    public static final double PESO = 0.40;

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public double getPeso() {
        return PESO;
    }
}
