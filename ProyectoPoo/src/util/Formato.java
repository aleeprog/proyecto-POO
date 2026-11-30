package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import modelo.unidades.UnidadInmobiliaria;
import modelo.ventas.ValidacionException;

public class Formato {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Redondear a dos decimales
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // Mostrar un monto en soles
    public static String moneda(double valor) {
        return String.format(Locale.US, "S/ %,.2f", valor);
    }

    // Mostrar un porcentaje (0.10 -> 10.0%)
    public static String porcentaje(double proporcion) {
        return String.format(Locale.US, "%.1f%%", proporcion * 100);
    }

    // Mostrar una fecha como dd/MM/yyyy
    public static String fecha(LocalDate fecha) {
        if (fecha == null) {
            return "--";
        }
        return fecha.format(FECHA);
    }

    // Obtener el codigo del proyecto de una unidad
    public static String codigoProyecto(UnidadInmobiliaria unidad) {
        if (unidad == null || unidad.getProyecto() == null) {
            return "";
        }
        return unidad.getProyecto().getCodigo();
    }

    // Describir una unidad en una sola linea
    public static String describirUnidad(UnidadInmobiliaria unidad) {
        if (unidad == null) {
            return "";
        }
        return codigoProyecto(unidad)
                + " | Torre " + unidad.getTorre()
                + " | Piso " + unidad.getPiso()
                + " | " + unidad.getCodigo()
                + " | " + unidad.getTipo()
                + " | " + moneda(unidad.calcularPrecio());
    }

    // Convertir el texto de un campo en numero
    public static double leerMonto(String texto, String nombreCampo)
            throws ValidacionException {

        String limpio = "";
        if (texto != null) {
            limpio = texto.trim().replace(",", "");
        }

        if (limpio.isEmpty()) {
            throw new ValidacionException(
                    "El campo '" + nombreCampo + "' es obligatorio.");
        }

        try {
            return Double.parseDouble(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException(
                    "El campo '" + nombreCampo + "' debe ser un numero valido.");
        }
    }
}
