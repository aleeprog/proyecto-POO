package modelo.unidades;

import modelo.proyectos.Proyecto;

public class Flat extends UnidadInmobiliaria {

    // Recargo monetario por cada piso desde el quinto
    private double recargoPorPiso;

    // Constructor
    public Flat(String codigo,
                Proyecto proyecto,
                int torre,
                int piso,
                double areaTechada,
                double areaLibre,
                int numeroDormitorios,
                String vista,
                double precioBasePorMetroCuadrado,
                String estado,
                double recargoPorPiso) {

        super(codigo, proyecto, torre, piso,
                areaTechada, areaLibre,
                numeroDormitorios, vista,
                precioBasePorMetroCuadrado, estado);

        this.recargoPorPiso = recargoPorPiso;
    }

    // Obtener recargo por piso
    public double getRecargoPorPiso() {
        return recargoPorPiso;
    }

    // Modificar recargo por piso
    public void setRecargoPorPiso(double recargoPorPiso) {
        this.recargoPorPiso = recargoPorPiso;
    }

    // Calcular precio del Flat
    @Override
    public double calcularPrecio() {

        double precioBase = calcularValorAreaTechada();

        int pisosConRecargo = Math.max(0, getPiso() - 4);

        double recargoTotal =
                pisosConRecargo * recargoPorPiso;

        return precioBase + recargoTotal;
    }

    // Identificar tipo de unidad
    @Override
    public String getTipo() {
        return "Flat";
    }
}
