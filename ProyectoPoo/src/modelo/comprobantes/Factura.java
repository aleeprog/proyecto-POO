package modelo.comprobantes;

import modelo.ventas.Venta;
import modelo.ventas.ValidacionException;

import java.time.LocalDate;

// Factura: exige RUC (11 digitos) y razon social. Serie F001 correlativa.
public class Factura extends Comprobante {

    public static final String TIPO = "Factura";
    private static int correlativo = 0;

    private final String ruc;
    private final String razonSocial;

    public Factura(LocalDate fecha, Venta venta, String concepto, double capital, double interes,
            String ruc, String razonSocial) {
        super(siguienteNumero(), fecha, venta, concepto, capital, interes);
        this.ruc = ruc;
        this.razonSocial = razonSocial;
    }

    private static String siguienteNumero() {
        correlativo++;
        return String.format("F001-%08d", correlativo);
    }

    public static void validarDatos(String ruc, String razonSocial) throws ValidacionException {
        if (ruc == null || !ruc.trim().matches("(10|15|17|20)\\d{9}")) {
            throw new ValidacionException("Para emitir Factura ingrese un RUC valido de 11 digitos (empieza en 10 o 20).");
        }
        if (razonSocial == null || razonSocial.trim().isEmpty()) {
            throw new ValidacionException("Para emitir Factura ingrese la razon social.");
        }
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected String getDatosReceptor() {
        return "Razon soc.: " + razonSocial + "\nRUC:       " + ruc + "\nCliente:   " + getClienteNombre();
    }

    public String getRuc() {
        return ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }
}
