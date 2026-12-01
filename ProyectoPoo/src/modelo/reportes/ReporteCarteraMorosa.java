package modelo.reportes;

import java.time.LocalDate;
import modelo.ventas.Venta;
import util.Formato;

// Cartera morosa: clientes con cuotas vencidas, monto adeudado y dias de atraso.
public class ReporteCarteraMorosa extends Reporte {

    private final Venta[] ventas;
    private final LocalDate hoy;

    public ReporteCarteraMorosa(Venta[] ventas, LocalDate hoy) {
        super("Cartera morosa",
                "Clientes con cuotas vencidas al " + Formato.fecha(hoy) + " (de mayor a menor atraso).");
        this.ventas = ventas;
        this.hoy = hoy;
    }

    // Ventas activas con al menos una cuota vencida, ordenadas por dias de atraso.
    private Venta[] ventasMorosas() {
        Venta[] temporal = new Venta[ventas.length];
        int n = 0;
        for (Venta v : ventas) {
            if (v.estaActiva() && !v.esEstadoFinal() && v.getMontoVencido(hoy) > 0) {
                temporal[n++] = v;
            }
        }
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (temporal[j].getMaxDiasAtraso(hoy) < temporal[j + 1].getMaxDiasAtraso(hoy)) {
                    Venta aux = temporal[j];
                    temporal[j] = temporal[j + 1];
                    temporal[j + 1] = aux;
                }
            }
        }
        Venta[] resultado = new Venta[n];
        for (int i = 0; i < n; i++) {
            resultado[i] = temporal[i];
        }
        return resultado;
    }

    @Override
    public String[] getColumnas() {
        return new String[]{"Contrato", "Cliente", "DNI", "Telefono", "Unidad", "Cuotas vencidas",
            "Monto adeudado", "Interes moratorio", "Dias de atraso", "Estado"};
    }

    @Override
    public Object[][] generarFilas() {
        Venta[] morosas = ventasMorosas();
        Object[][] filas = new Object[morosas.length][];
        for (int i = 0; i < morosas.length; i++) {
            Venta v = morosas[i];
            filas[i] = new Object[]{v.getNroContratoTexto(), v.getCliente().getNombreCompleto(),
                v.getCliente().getDni(), v.getCliente().getTelefono(),
                Formato.codigoProyecto(v.getUnidad()) + " T" + v.getUnidad().getTorre() + " " + v.getUnidad().getCodigo(),
                v.contarCuotasVencidas(hoy), Formato.moneda(v.getMontoVencido(hoy)),
                Formato.moneda(v.getInteresesPendientes(hoy)), v.getMaxDiasAtraso(hoy), v.getEstado()};
        }
        return filas;
    }

    @Override
    public Object[] getFilaTotales() {
        Venta[] morosas = ventasMorosas();
        int cuotas = 0;
        double monto = 0;
        double interes = 0;
        long maxDias = 0;
        for (Venta v : morosas) {
            cuotas += v.contarCuotasVencidas(hoy);
            monto += v.getMontoVencido(hoy);
            interes += v.getInteresesPendientes(hoy);
            maxDias = Math.max(maxDias, v.getMaxDiasAtraso(hoy));
        }
        return new Object[]{"TOTAL", morosas.length + " clientes", "", "", "", cuotas, Formato.moneda(monto),
            Formato.moneda(interes), "max " + maxDias, ""};
    }
}
