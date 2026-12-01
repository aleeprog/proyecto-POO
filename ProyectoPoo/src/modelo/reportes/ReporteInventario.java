package modelo.reportes;

import modelo.unidades.UnidadInmobiliaria;
import util.Formato;

// Inventario por proyecto y torre: unidades disponibles, separadas, vendidas,
// entregadas y porcentaje vendido (vendidas + entregadas sobre el total).
public class ReporteInventario extends Reporte {

    private final UnidadInmobiliaria[] unidades;
    private final String codigoProyecto;

    // Contadores por grupo (proyecto + torre) en arreglos paralelos.
    private String[] proyectos;
    private int[] torres;
    private int[][] conteos;
    private int grupos;

    // codigoProyecto vacio = todos los proyectos.
    public ReporteInventario(UnidadInmobiliaria[] unidades, String codigoProyecto) {
        super("Inventario por proyecto y torre",
                "Estado de las unidades inmobiliarias de cada torre y porcentaje vendido.");
        this.unidades = unidades;
        this.codigoProyecto = codigoProyecto == null ? "" : codigoProyecto.trim();
        agrupar();
    }

    private void agrupar() {
        proyectos = new String[unidades.length];
        torres = new int[unidades.length];
        conteos = new int[unidades.length][4];
        grupos = 0;
        for (UnidadInmobiliaria u : unidades) {
            String proyecto = Formato.codigoProyecto(u);
            if (!codigoProyecto.isEmpty() && !codigoProyecto.equalsIgnoreCase(proyecto)) {
                continue;
            }
            int g = buscarGrupo(proyecto, u.getTorre());
            if (g < 0) {
                g = grupos++;
                proyectos[g] = proyecto;
                torres[g] = u.getTorre();
            }
            int columna = columnaEstado(u.getEstado());
            if (columna >= 0) {
                conteos[g][columna]++;
            }
        }
        ordenar();
    }

    private int buscarGrupo(String proyecto, int torre) {
        for (int i = 0; i < grupos; i++) {
            if (proyectos[i].equalsIgnoreCase(proyecto) && torres[i] == torre) {
                return i;
            }
        }
        return -1;
    }

    private int columnaEstado(String estado) {
        if (UnidadInmobiliaria.DISPONIBLE.equalsIgnoreCase(estado)) {
            return 0;
        }
        if (UnidadInmobiliaria.SEPARADA.equalsIgnoreCase(estado)) {
            return 1;
        }
        if (UnidadInmobiliaria.VENDIDA.equalsIgnoreCase(estado)) {
            return 2;
        }
        if (UnidadInmobiliaria.ENTREGADA.equalsIgnoreCase(estado)) {
            return 3;
        }
        return -1;
    }

    // Ordena por proyecto y luego por torre (burbuja sobre los arreglos paralelos).
    private void ordenar() {
        for (int i = 0; i < grupos - 1; i++) {
            for (int j = 0; j < grupos - 1 - i; j++) {
                int cmp = proyectos[j].compareToIgnoreCase(proyectos[j + 1]);
                if (cmp > 0 || (cmp == 0 && torres[j] > torres[j + 1])) {
                    String p = proyectos[j];
                    proyectos[j] = proyectos[j + 1];
                    proyectos[j + 1] = p;
                    int t = torres[j];
                    torres[j] = torres[j + 1];
                    torres[j + 1] = t;
                    int[] c = conteos[j];
                    conteos[j] = conteos[j + 1];
                    conteos[j + 1] = c;
                }
            }
        }
    }

    @Override
    public String[] getColumnas() {
        return new String[]{"Proyecto", "Torre", "Total", "Disponibles", "Separadas", "Vendidas",
            "Entregadas", "% vendido"};
    }

    @Override
    public Object[][] generarFilas() {
        Object[][] filas = new Object[grupos][];
        for (int i = 0; i < grupos; i++) {
            int[] c = conteos[i];
            int total = c[0] + c[1] + c[2] + c[3];
            filas[i] = new Object[]{proyectos[i], "Torre " + torres[i], total, c[0], c[1], c[2], c[3],
                porcentajeVendido(c[2] + c[3], total)};
        }
        return filas;
    }

    @Override
    public Object[] getFilaTotales() {
        int[] suma = new int[4];
        for (int i = 0; i < grupos; i++) {
            for (int k = 0; k < 4; k++) {
                suma[k] += conteos[i][k];
            }
        }
        int total = suma[0] + suma[1] + suma[2] + suma[3];
        return new Object[]{"TOTAL", grupos + " torres", total, suma[0], suma[1], suma[2], suma[3],
            porcentajeVendido(suma[2] + suma[3], total)};
    }

    private String porcentajeVendido(int vendidas, int total) {
        return total == 0 ? "0.0%" : Formato.porcentaje((double) vendidas / total);
    }
}
