package modelo.clientes;

import util.Formato;

// Credito hipotecario: el cliente paga una cuota inicial minima y el banco desembolsa el resto.
public class ClienteCreditoHipotecario extends ClienteCredito {

    public static final String MODALIDAD = "Credito Hipotecario";
    public static final double INICIAL_MINIMA = 0.10;
    public static final double FINANCIADO_BANCO = 0.80;

    public ClienteCreditoHipotecario(String dni, String nombres, String apellidos, String estadoCivil,
            Conyuge conyuge, String telefono, String correo, double ingresoMensualFamiliar, String entidad) {
        super(dni, nombres, apellidos, estadoCivil, conyuge, telefono, correo, ingresoMensualFamiliar, entidad);
    }

    @Override
    public String getModalidad() {
        return MODALIDAD;
    }

    @Override
    public double aplicarBeneficio(double precioUnidad) {
        return precioUnidad; // sin descuento
    }

    @Override
    public double getPorcentajeInicialMinimo() {
        return INICIAL_MINIMA;
    }

    @Override
    public double getPorcentajeFinanciado() {
        return FINANCIADO_BANCO;
    }

    @Override
    public String validarElegibilidad(double precioUnidad) {
        return null;
    }

    @Override
    public String describirCondicion() {
        return "Inicial min. " + Formato.porcentaje(INICIAL_MINIMA) + " | Banco "
                + Formato.porcentaje(FINANCIADO_BANCO) + " (" + getEntidadFinanciera() + ")";
    }
}
