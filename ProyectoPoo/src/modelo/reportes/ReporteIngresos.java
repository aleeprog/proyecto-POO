package modelo.reportes;

import java.time.LocalDate;
import modelo.adicionales.PaquetePromocional;
import modelo.comprobantes.Comprobante;
import modelo.ventas.AdicionalVendible;
import modelo.ventas.Venta;
import util.Formato;

// Ingresos de un rango de fechas desglosados por proyecto: unidades
// inmobiliarias, adicionales, paquetes e intereses moratorios.
// Cada comprobante paga una parte del precio de venta; esa parte se reparte en
// la misma proporcion que tiene la venta entre unidad, adicionales y paquetes.
public class ReporteIngresos extends Reporte {

    private final Comprobante[] comprobantes;
    private final Venta[] ventas;
    private final LocalDate desde;
    private final LocalDate hasta;

    // Totales por proyecto en arreglos paralelos.
    private String[] proyectos;
    private int[] cantidad;
    private double[] unidades;
    private double[] adicionales;
    private double[] paquetes;
    private double[] intereses;
    private int grupos;

    public ReporteIngresos(Comprobante[] comprobantes, Venta[] ventas, LocalDate desde, LocalDate hasta) {
        super("Ingresos por rango de fechas",
                "Comprobantes emitidos del " + Formato.fecha(desde) + " al " + Formato.fecha(hasta)
                + ", desglosados por proyecto.");
        this.comprobantes = comprobantes;
        this.ventas = ventas;
        this.desde = desde;
        this.hasta = hasta;
        calcular();
    }

    private void calcular() {
        int max = comprobantes.length;
        proyectos = new String[max];
        cantidad = new int[max];
        unidades = new double[max];
        adicionales = new double[max];
        paquetes = new double[max];
        intereses = new double[max];
        grupos = 0;
        for (Comprobante c : comprobantes) {
            if (c.getFecha().isBefore(desde) || c.getFecha().isAfter(hasta)) {
                continue;
            }
            Venta v = buscarVenta(c.getNroContrato());
            if (v == null) {
                continue;
            }
            String proyecto = Formato.codigoProyecto(v.getUnidad());
            int g = buscarGrupo(proyecto);
            if (g < 0) {
                g = grupos++;
                proyectos[g] = proyecto;
            }
            double[] partes = repartir(v, c.getMontoCapital());
            cantidad[g]++;
            unidades[g] += partes[0];
            adicionales[g] += partes[1];
            paquetes[g] += partes[2];
            intereses[g] += c.getInteresMoratorio();
        }
    }

    // Reparte un monto entre unidad, adicionales y paquetes segun la venta.
    private double[] repartir(Venta v, double monto) {
        double precioVenta = v.getPrecioVenta();
        if (precioVenta <= 0) {
            return new double[]{monto, 0, 0};
        }
        double sumaAdicionales = 0;
        double sumaPaquetes = 0;
        for (int i = 0; i < v.getCantidadAdicionales(); i++) {
            AdicionalVendible a = v.getAdicional(i);
            if (a instanceof PaquetePromocional || PaquetePromocional.TIPO.equals(a.getTipo())) {
                sumaPaquetes += a.getPrecio();
            } else {
                sumaAdicionales += a.getPrecio();
            }
        }
        // Se usa el total de adicionales guardado en la cotizacion de la venta.
        double totalItems = v.getCotizacion().getTotalAdicionales();
        double parteAdicionales = 0;
        double partePaquetes = 0;
        if (sumaAdicionales + sumaPaquetes > 0) {
            parteAdicionales = totalItems * sumaAdicionales / (sumaAdicionales + sumaPaquetes);
            partePaquetes = totalItems - parteAdicionales;
        }
        double proporcion = monto / precioVenta;
        double enAdicionales = parteAdicionales * proporcion;
        double enPaquetes = partePaquetes * proporcion;
        return new double[]{monto - enAdicionales - enPaquetes, enAdicionales, enPaquetes};
    }

    private Venta buscarVenta(String nroContrato) {
        for (Venta v : ventas) {
            if (v.getNroContratoTexto().equals(nroContrato)) {
                return v;
            }
        }
        return null;
    }

    private int buscarGrupo(String proyecto) {
        for (int i = 0; i < grupos; i++) {
            if (proyectos[i].equalsIgnoreCase(proyecto)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String[] getColumnas() {
        return new String[]{"Proyecto", "Comprobantes", "Unidades inmobiliarias", "Adicionales", "Paquetes",
            "Intereses moratorios", "Total ingresos"};
    }

    @Override
    public Object[][] generarFilas() {
        Object[][] filas = new Object[grupos][];
        for (int i = 0; i < grupos; i++) {
            double total = unidades[i] + adicionales[i] + paquetes[i] + intereses[i];
            filas[i] = new Object[]{proyectos[i], cantidad[i], Formato.moneda(unidades[i]),
                Formato.moneda(adicionales[i]), Formato.moneda(paquetes[i]), Formato.moneda(intereses[i]),
                Formato.moneda(total)};
        }
        return filas;
    }

    @Override
    public Object[] getFilaTotales() {
        int n = 0;
        double u = 0;
        double a = 0;
        double p = 0;
        double in = 0;
        for (int i = 0; i < grupos; i++) {
            n += cantidad[i];
            u += unidades[i];
            a += adicionales[i];
            p += paquetes[i];
            in += intereses[i];
        }
        return new Object[]{"TOTAL", n, Formato.moneda(u), Formato.moneda(a), Formato.moneda(p),
            Formato.moneda(in), Formato.moneda(u + a + p + in)};
    }

    // Total numerico (para pruebas).
    public double getTotalIngresos() {
        double total = 0;
        for (int i = 0; i < grupos; i++) {
            total += unidades[i] + adicionales[i] + paquetes[i] + intereses[i];
        }
        return Formato.redondear(total);
    }
}
