package modelo.unidades;

import modelo.proyectos.Proyecto;

public class Duplex extends UnidadInmobiliaria {

    // Constructor
    public Duplex(String codigo,
                  Proyecto proyecto,
                  int torre,
                  int piso,
                  double areaTechada,
                  double areaLibre,
                  int numeroDormitorios,
                  String vista,
                  double precioBasePorMetroCuadrado,
                  String estado) {

        super(codigo, proyecto, torre, piso,
                areaTechada, areaLibre,
                numeroDormitorios, vista,
                precioBasePorMetroCuadrado, estado);
    }

    // Calcular precio del Duplex
    @Override
    public double calcularPrecio() {

        double precioAreaTechada =
                calcularValorAreaTechada();

        // El area libre representa la terraza
        // La terraza se valoriza al 50%
        double precioTerraza =
                getAreaLibre()
                * getPrecioBasePorMetroCuadrado()
                * 0.50;

        return precioAreaTechada + precioTerraza;
    }

    // Identificar tipo de unidad
    @Override
    public String getTipo() {
        return "Duplex";
    }
}
