package modelo.clientes;

import util.Formato;

// Credito Mivivienda: se descuenta el Bono del Buen Pagador siempre que la unidad
// no supere el valor maximo permitido (valores referenciales).
public class ClienteMivivienda extends ClienteCredito {

    public static final String MODALIDAD = "Credito Mivivienda";
    public static final double VALOR_MAXIMO_VIVIENDA = 488800.00;
    public static final double BONO_BUEN_PAGADOR = 27400.00;
    public static final double INICIAL_MINIMA = 0.075;
    public static final double FINANCIADO_BANCO = 0.85;

    public ClienteMivivienda(String dni, String nombres, String apellidos, String estadoCivil, Conyuge conyuge,
            String telefono, String correo, double ingresoMensualFamiliar, String entidad) {
        super(dni, nombres, apellidos, estadoCivil, conyuge, telefono, correo, ingresoMensualFamiliar, entidad);
    }

    @Override
    public String getModalidad() {
        return MODALIDAD;
    }

    @Override
    public double aplicarBeneficio(double precioUnidad) {
        if (validarElegibilidad(precioUnidad) != null) {
            return precioUnidad;
        }
        return Formato.redondear(precioUnidad - BONO_BUEN_PAGADOR);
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
        if (precioUnidad > VALOR_MAXIMO_VIVIENDA) {
            return "La unidad cuesta " + Formato.moneda(precioUnidad)
                    + " y supera el valor maximo permitido para Credito Mivivienda ("
                    + Formato.moneda(VALOR_MAXIMO_VIVIENDA) + ").";
        }
        return null;
    }

    @Override
    public String describirCondicion() {
        return "Bono " + Formato.moneda(BONO_BUEN_PAGADOR) + " | Inicial min. "
                + Formato.porcentaje(INICIAL_MINIMA) + " | Banco " + Formato.porcentaje(FINANCIADO_BANCO);
    }
}
