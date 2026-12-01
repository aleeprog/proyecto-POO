package modelo.reportes;

import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.Empleado;
import modelo.ventas.Venta;
import util.Formato;

// Productividad de los asesores: ventas cerradas (con contrato firmado) y monto
// vendido por cada asesor. Tambien muestra separaciones vigentes y desistidas.
public class ReporteProductividadAsesores extends Reporte {

    private final Empleado[] empleados;
    private final Venta[] ventas;

    public ReporteProductividadAsesores(Empleado[] empleados, Venta[] ventas) {
        super("Productividad de asesores",
                "Ventas cerradas (contrato firmado, en morosidad o entregada) y monto vendido por asesor.");
        this.empleados = empleados;
        this.ventas = ventas;
    }

    // Una venta se considera cerrada cuando ya se firmo el contrato.
    public static boolean esVentaCerrada(Venta v) {
        return Venta.CONTRATO_FIRMADO.equals(v.getEstado()) || Venta.EN_MOROSIDAD.equals(v.getEstado())
                || Venta.ENTREGADA.equals(v.getEstado());
    }

    @Override
    public String[] getColumnas() {
        return new String[]{"Usuario", "Asesor", "Ventas cerradas", "Monto vendido", "Separaciones vigentes",
            "Desistidas", "Ticket promedio"};
    }

    @Override
    public Object[][] generarFilas() {
        // Usuarios: los asesores registrados y cualquier usuario que figure en una venta.
        String[] usuarios = new String[empleados.length + ventas.length];
        int n = 0;
        for (Empleado e : empleados) {
            if (e instanceof AsesorInmobiliario) {
                usuarios[n++] = e.getUsuario();
            }
        }
        for (Venta v : ventas) {
            if (!contiene(usuarios, n, v.getAsesor())) {
                usuarios[n++] = v.getAsesor();
            }
        }
        Object[][] filas = new Object[n][];
        for (int i = 0; i < n; i++) {
            int cerradas = 0;
            int vigentes = 0;
            int desistidas = 0;
            double monto = 0;
            for (Venta v : ventas) {
                if (!usuarios[i].equalsIgnoreCase(v.getAsesor())) {
                    continue;
                }
                if (esVentaCerrada(v)) {
                    cerradas++;
                    monto += v.getPrecioVenta();
                } else if (Venta.SEPARADA.equals(v.getEstado())) {
                    vigentes++;
                } else if (Venta.DESISTIDA.equals(v.getEstado())) {
                    desistidas++;
                }
            }
            filas[i] = new Object[]{usuarios[i], nombreDe(usuarios[i]), cerradas, Formato.moneda(monto),
                vigentes, desistidas, Formato.moneda(cerradas == 0 ? 0 : monto / cerradas)};
        }
        return filas;
    }

    @Override
    public Object[] getFilaTotales() {
        int cerradas = 0;
        int vigentes = 0;
        int desistidas = 0;
        double monto = 0;
        for (Venta v : ventas) {
            if (esVentaCerrada(v)) {
                cerradas++;
                monto += v.getPrecioVenta();
            } else if (Venta.SEPARADA.equals(v.getEstado())) {
                vigentes++;
            } else if (Venta.DESISTIDA.equals(v.getEstado())) {
                desistidas++;
            }
        }
        return new Object[]{"TOTAL", "", cerradas, Formato.moneda(monto), vigentes, desistidas,
            Formato.moneda(cerradas == 0 ? 0 : monto / cerradas)};
    }

    private String nombreDe(String usuario) {
        for (Empleado e : empleados) {
            if (e.getUsuario() != null && e.getUsuario().equalsIgnoreCase(usuario)) {
                return e.getNombreCompleto();
            }
        }
        return "(ya no registrado)";
    }

    private boolean contiene(String[] arreglo, int n, String valor) {
        for (int i = 0; i < n; i++) {
            if (arreglo[i].equalsIgnoreCase(valor)) {
                return true;
            }
        }
        return false;
    }
}
