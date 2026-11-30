package modelo.comprobantes;

import modelo.ventas.Venta;

import java.time.LocalDate;

import util.Formato;

// Comprobante de pago (RF07). Abstracta: siempre es Boleta o Factura.
// IGV: el 50% del monto corresponde al terreno (no gravado) y el otro 50% a la
// construccion, cuyo valor incluye IGV del 18%. Los intereses moratorios no
// estan gravados.
public abstract class Comprobante implements Imprimible {

    public static final double TASA_IGV = 0.18;
    public static final double PORCENTAJE_TERRENO = 0.50;

    private final String numero;
    private final LocalDate fecha;
    private final String nroContrato;
    private final String concepto;
    private final double montoCapital;
    private final double interesMoratorio;
    private final String clienteDni;
    private final String clienteNombre;
    private final String unidadDescripcion;

    protected Comprobante(String numero, LocalDate fecha, Venta venta, String concepto,
            double montoCapital, double interesMoratorio) {
        this.numero = numero;
        this.fecha = fecha;
        this.nroContrato = venta.getNroContratoTexto();
        this.concepto = concepto;
        this.montoCapital = Formato.redondear(montoCapital);
        this.interesMoratorio = Formato.redondear(interesMoratorio);
        this.clienteDni = venta.getCliente().getDni();
        this.clienteNombre = venta.getCliente().getNombreCompleto();
        this.unidadDescripcion = Formato.codigoProyecto(venta.getUnidad()) + " - Torre " + venta.getUnidad().getTorre()
                + " - Unidad " + venta.getUnidad().getCodigo();
    }

    // "Boleta" o "Factura".
    public abstract String getTipo();

    // Cada tipo muestra datos del receptor distintos (polimorfismo).
    protected abstract String getDatosReceptor();

    public static double calcularIgv(double monto) {
        double construccion = monto - monto * PORCENTAJE_TERRENO;
        return Formato.redondear(construccion - construccion / (1 + TASA_IGV));
    }

    public double getValorTerreno() {
        return Formato.redondear(montoCapital * PORCENTAJE_TERRENO);
    }

    public double getIgv() {
        return calcularIgv(montoCapital);
    }

    public double getBaseImponible() {
        return Formato.redondear(montoCapital - getValorTerreno() - getIgv());
    }

    public double getTotal() {
        return Formato.redondear(montoCapital + interesMoratorio);
    }

    @Override
    public String generarTexto() {
        String linea = "------------------------------------------------\n";
        StringBuilder sb = new StringBuilder();
        sb.append("        CONSTRUCTORA E INMOBILIARIA\n");
        sb.append("        ").append(getTipo().toUpperCase()).append(" ELECTRONICA\n");
        sb.append("        N. ").append(numero).append('\n');
        sb.append(linea);
        sb.append("Fecha:     ").append(Formato.fecha(fecha)).append('\n');
        sb.append(getDatosReceptor()).append('\n');
        sb.append("Contrato:  ").append(nroContrato).append('\n');
        sb.append("Unidad:    ").append(unidadDescripcion).append('\n');
        sb.append(linea);
        sb.append("Concepto:  ").append(concepto).append('\n');
        sb.append(linea);
        sb.append(String.format("%-30s %16s%n", "Terreno (no gravado, 50%)", Formato.moneda(getValorTerreno())));
        sb.append(String.format("%-30s %16s%n", "Construccion - valor venta", Formato.moneda(getBaseImponible())));
        sb.append(String.format("%-30s %16s%n", "IGV 18% (solo construccion)", Formato.moneda(getIgv())));
        sb.append(String.format("%-30s %16s%n", "Subtotal cuota", Formato.moneda(montoCapital)));
        sb.append(String.format("%-30s %16s%n", "Interes moratorio (inafecto)", Formato.moneda(interesMoratorio)));
        sb.append(linea);
        sb.append(String.format("%-30s %16s%n", "TOTAL PAGADO", Formato.moneda(getTotal())));
        return sb.toString();
    }

    public String getNumero() {
        return numero;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getNroContrato() {
        return nroContrato;
    }

    public String getConcepto() {
        return concepto;
    }

    public double getMontoCapital() {
        return montoCapital;
    }

    public double getInteresMoratorio() {
        return interesMoratorio;
    }

    public String getClienteDni() {
        return clienteDni;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }
}
