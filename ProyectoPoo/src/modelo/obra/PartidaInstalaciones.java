package modelo.obra;

// Partida de Instalaciones (peso 20% en el avance ponderado de la torre).
public class PartidaInstalaciones extends Partida {

    public static final String NOMBRE = "Instalaciones";
    public static final double PESO = 0.20;

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public double getPeso() {
        return PESO;
    }
}
