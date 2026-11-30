package modelo.comprobantes;

import modelo.ventas.Venta;

import java.time.LocalDate;

// Boleta de venta: se emite a nombre del cliente con su DNI. Serie B001 correlativa.
public class Boleta extends Comprobante {

    public static final String TIPO = "Boleta";
    private static int correlativo = 0;

    public Boleta(LocalDate fecha, Venta venta, String concepto, double capital, double interes) {
        super(siguienteNumero(), fecha, venta, concepto, capital, interes);
    }

    private static String siguienteNumero() {
        correlativo++;
        return String.format("B001-%08d", correlativo);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected String getDatosReceptor() {
        return "Cliente:   " + getClienteNombre() + "\nDNI:       " + getClienteDni();
    }
}
