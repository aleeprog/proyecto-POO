package modelo.ventas;

import modelo.clientes.Cliente;


import modelo.comprobantes.Imprimible;
import modelo.unidades.UnidadInmobiliaria;
import util.Formato;

// Calculo detallado del precio de una venta (RF07). Se usa para simular antes de
// registrar y lo reutiliza la Venta al crearse, asi ambos calculos coinciden.
public class CotizacionVenta implements Imprimible {

    public static final double PORCENTAJE_MAX_INGRESO = 0.30;

    private final Cliente cliente;
    private final double precioUnidad;
    private final double beneficio;
    private final double precioUnidadFinal;
    private final double totalAdicionales;
    private final double precioVenta;
    private final double montoBanco;
    private final double aporteCliente;
    private final double inicialMinima;
    private final double cuotaInicial;
    private final double saldoDirecto;
    private final int numeroCuotas;
    private final double cuotaMensual;
    private final double limiteCuota;

    public CotizacionVenta(Cliente cliente, UnidadInmobiliaria unidad, AdicionalVendible[] adicionales,
            int cantidadAdicionales, double cuotaInicial, int numeroCuotas) {
        this.cliente = cliente;
        this.precioUnidad = Formato.redondear(unidad.calcularPrecio());
        // Polimorfismo: cada modalidad aplica su descuento o bono.
        this.precioUnidadFinal = cliente.aplicarBeneficio(precioUnidad);
        this.beneficio = Formato.redondear(precioUnidad - precioUnidadFinal);
        double suma = 0;
        for (int i = 0; i < cantidadAdicionales; i++) {
            suma += adicionales[i].getPrecio();
        }
        this.totalAdicionales = Formato.redondear(suma);
        this.precioVenta = Formato.redondear(precioUnidadFinal + totalAdicionales);
        this.montoBanco = cliente.montoFinanciadoBanco(precioVenta);
        this.aporteCliente = Formato.redondear(precioVenta - montoBanco);
        this.inicialMinima = Math.max(cliente.cuotaInicialMinima(precioVenta), Venta.MONTO_SEPARACION);
        this.cuotaInicial = Formato.redondear(cuotaInicial);
        this.saldoDirecto = Formato.redondear(Math.max(0, aporteCliente - this.cuotaInicial));
        this.numeroCuotas = numeroCuotas;
        this.cuotaMensual = numeroCuotas > 0 ? Formato.redondear(saldoDirecto / numeroCuotas) : 0;
        this.limiteCuota = Formato.redondear(cliente.getIngresoMensualFamiliar() * PORCENTAJE_MAX_INGRESO);
    }

    @Override
    public String generarTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("Modalidad:              ").append(cliente.getModalidad()).append('\n');
        sb.append("Precio de la unidad:    ").append(Formato.moneda(precioUnidad)).append('\n');
        sb.append("(-) Descuento / bono:   ").append(Formato.moneda(beneficio)).append('\n');
        sb.append("(+) Adicionales:        ").append(Formato.moneda(totalAdicionales)).append('\n');
        sb.append("PRECIO DE VENTA:        ").append(Formato.moneda(precioVenta)).append('\n');
        sb.append("Financia el banco:      ").append(Formato.moneda(montoBanco)).append('\n');
        sb.append("Aporte del cliente:     ").append(Formato.moneda(aporteCliente)).append('\n');
        sb.append("Cuota inicial minima:   ").append(Formato.moneda(inicialMinima)).append('\n');
        sb.append("Cuota inicial elegida:  ").append(Formato.moneda(cuotaInicial)).append('\n');
        sb.append("Saldo en cuotas:        ").append(Formato.moneda(saldoDirecto)).append('\n');
        sb.append("Cuota mensual (").append(numeroCuotas).append("):    ").append(Formato.moneda(cuotaMensual)).append('\n');
        sb.append("Limite 30% ingreso:     ").append(Formato.moneda(limiteCuota));
        return sb.toString();
    }

    public double getPrecioUnidad() {
        return precioUnidad;
    }

    public double getBeneficio() {
        return beneficio;
    }

    public double getPrecioUnidadFinal() {
        return precioUnidadFinal;
    }

    public double getTotalAdicionales() {
        return totalAdicionales;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public double getMontoBanco() {
        return montoBanco;
    }

    public double getAporteCliente() {
        return aporteCliente;
    }

    public double getInicialMinima() {
        return inicialMinima;
    }

    public double getCuotaInicial() {
        return cuotaInicial;
    }

    public double getSaldoDirecto() {
        return saldoDirecto;
    }

    public int getNumeroCuotas() {
        return numeroCuotas;
    }

    public double getCuotaMensual() {
        return cuotaMensual;
    }

    public double getLimiteCuota() {
        return limiteCuota;
    }
}
