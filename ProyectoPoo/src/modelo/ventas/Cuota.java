package modelo.ventas;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import util.Formato;

// Una linea del cronograma de pagos de una venta.
public class Cuota {

    public static final String SEPARACION = "Separacion";
    public static final String INICIAL = "Cuota inicial";
    public static final String MENSUAL = "Mensual";

    // Interes moratorio diario sobre el monto de la cuota vencida (referencial).
    public static final double TASA_MORA_DIARIA = 0.0005;

    private final int numero;
    private final String tipo;
    private final String concepto;
    private final LocalDate vencimiento;
    private final double monto;
    private boolean pagada;
    private LocalDate fechaPago;
    private double interesPagado;
    private String numeroComprobante;

    public Cuota(int numero, String tipo, String concepto, LocalDate vencimiento, double monto) {
        this.numero = numero;
        this.tipo = tipo;
        this.concepto = concepto;
        this.vencimiento = vencimiento;
        this.monto = Formato.redondear(monto);
    }

    public boolean estaVencida(LocalDate hoy) {
        return !pagada && hoy.isAfter(vencimiento);
    }

    public long diasAtraso(LocalDate hoy) {
        return estaVencida(hoy) ? ChronoUnit.DAYS.between(vencimiento, hoy) : 0;
    }

    public double calcularInteres(LocalDate hoy) {
        if (SEPARACION.equals(tipo)) {
            return 0;
        }
        return Formato.redondear(monto * TASA_MORA_DIARIA * diasAtraso(hoy));
    }

    public String getEstado(LocalDate hoy) {
        if (pagada) {
            return "Pagada";
        }
        return estaVencida(hoy) ? "Vencida" : "Pendiente";
    }

    void registrarPago(LocalDate fecha, double interes, String nroComprobante) {
        this.pagada = true;
        this.fechaPago = fecha;
        this.interesPagado = interes;
        this.numeroComprobante = nroComprobante;
    }

    public int getNumero() {
        return numero;
    }

    public String getTipo() {
        return tipo;
    }

    public String getConcepto() {
        return concepto;
    }

    public LocalDate getVencimiento() {
        return vencimiento;
    }

    public double getMonto() {
        return monto;
    }

    public boolean isPagada() {
        return pagada;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public double getInteresPagado() {
        return interesPagado;
    }

    public String getNumeroComprobante() {
        return numeroComprobante;
    }
}
