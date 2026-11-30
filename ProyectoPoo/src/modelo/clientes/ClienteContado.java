package modelo.clientes;

import util.Formato;

// Cliente que paga sin credito bancario: obtiene un descuento sobre el precio.
public class ClienteContado extends Cliente {

    public static final String MODALIDAD = "Contado";
    public static final double DESCUENTO = 0.05;
    public static final double INICIAL_MINIMA = 0.10;

    public ClienteContado(String dni, String nombres, String apellidos, String estadoCivil, Conyuge conyuge,
            String telefono, String correo, double ingresoMensualFamiliar) {
        super(dni, nombres, apellidos, estadoCivil, conyuge, telefono, correo, ingresoMensualFamiliar);
    }

    @Override
    public String getModalidad() {
        return MODALIDAD;
    }

    @Override
    public double aplicarBeneficio(double precioUnidad) {
        return Formato.redondear(precioUnidad * (1 - DESCUENTO));
    }

    @Override
    public double getPorcentajeInicialMinimo() {
        return INICIAL_MINIMA;
    }

    @Override
    public double montoFinanciadoBanco(double precioVenta) {
        return 0;
    }

    @Override
    public String validarElegibilidad(double precioUnidad) {
        return null;
    }

    @Override
    public String describirCondicion() {
        return "Descuento " + Formato.porcentaje(DESCUENTO) + " | Inicial min. " + Formato.porcentaje(INICIAL_MINIMA);
    }
}
