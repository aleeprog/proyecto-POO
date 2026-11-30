package modelo.clientes;

import modelo.ventas.ValidacionException;
import util.Formato;

// Cliente que compra con credito: una parte del precio la desembolsa el banco.
// Clase abstracta intermedia de la jerarquia (Cliente -> ClienteCredito -> subclases).
public abstract class ClienteCredito extends Cliente {

    private String entidadFinanciera;

    public ClienteCredito(String dni, String nombres, String apellidos, String estadoCivil, Conyuge conyuge,
            String telefono, String correo, double ingresoMensualFamiliar, String entidadFinanciera) {
        super(dni, nombres, apellidos, estadoCivil, conyuge, telefono, correo, ingresoMensualFamiliar);
        this.entidadFinanciera = entidadFinanciera;
    }

    // Porcentaje del precio de venta que financia el banco.
    public abstract double getPorcentajeFinanciado();

    @Override
    public double montoFinanciadoBanco(double precioVenta) {
        return Formato.redondear(precioVenta * getPorcentajeFinanciado());
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        if (estaVacio(entidadFinanciera)) {
            throw new ValidacionException("Ingrese la entidad financiera (banco) del credito.");
        }
    }

    @Override
    public void actualizarDatos(Cliente otro) {
        super.actualizarDatos(otro);
        if (otro instanceof ClienteCredito) {
            this.entidadFinanciera = ((ClienteCredito) otro).entidadFinanciera;
        }
    }

    public String getEntidadFinanciera() {
        return entidadFinanciera;
    }
}
