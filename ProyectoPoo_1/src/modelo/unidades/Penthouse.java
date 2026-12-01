package modelo.unidades;

import modelo.proyectos.Proyecto;

public class Penthouse extends UnidadInmobiliaria {

    // Recargos premium
    private double recargoPorVista;
    private double recargoPorAzoteaPrivada;

    // Constructor
    public Penthouse(String codigo,
                     Proyecto proyecto,
                     int torre,
                     int piso,
                     double areaTechada,
                     double areaLibre,
                     int numeroDormitorios,
                     String vista,
                     double precioBasePorMetroCuadrado,
                     String estado,
                     double recargoPorVista,
                     double recargoPorAzoteaPrivada) {

        super(codigo, proyecto, torre, piso,
                areaTechada, areaLibre,
                numeroDormitorios, vista,
                precioBasePorMetroCuadrado, estado);

        this.recargoPorVista = recargoPorVista;
        this.recargoPorAzoteaPrivada = recargoPorAzoteaPrivada;
    }

    // Obtener recargo por vista
    public double getRecargoPorVista() {
        return recargoPorVista;
    }

    public void setRecargoPorVista(double recargoPorVista) {
        this.recargoPorVista = recargoPorVista;
    }

    // Obtener recargo por azotea privada
    public double getRecargoPorAzoteaPrivada() {
        return recargoPorAzoteaPrivada;
    }

    public void setRecargoPorAzoteaPrivada(
            double recargoPorAzoteaPrivada) {

        this.recargoPorAzoteaPrivada =
                recargoPorAzoteaPrivada;
    }

    // Calcular precio del Penthouse
    @Override
    public double calcularPrecio() {

        double precioBase = calcularValorAreaTechada();

        return precioBase
                + recargoPorVista
                + recargoPorAzoteaPrivada;
    }

    // Identificar tipo de unidad
    @Override
    public String getTipo() {
        return "Penthouse";
    }
}
