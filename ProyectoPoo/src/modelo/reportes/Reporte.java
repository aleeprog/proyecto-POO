package modelo.reportes;

import modelo.comprobantes.Imprimible;

// Reporte gerencial (RF08). Abstracto: cada subclase define sus columnas, sus
// filas y su fila de totales (polimorfismo). La ventana de reportes los muestra
// todos con el mismo codigo, sin importar de que reporte se trate.
public abstract class Reporte implements Imprimible {

    private final String titulo;
    private final String descripcion;

    protected Reporte(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
    }

    public abstract String[] getColumnas();

    // Filas del reporte, calculadas a partir de los arreglos de objetos.
    public abstract Object[][] generarFilas();

    // Ultima fila con los totales.
    public abstract Object[] getFilaTotales();

    // Version en texto del reporte (para copiar o imprimir).
    @Override
    public String generarTexto() {
        String[] columnas = getColumnas();
        Object[][] filas = generarFilas();
        Object[] totales = getFilaTotales();

        int[] anchos = new int[columnas.length];
        for (int c = 0; c < columnas.length; c++) {
            anchos[c] = columnas[c].length();
            for (Object[] fila : filas) {
                anchos[c] = Math.max(anchos[c], texto(fila[c]).length());
            }
            anchos[c] = Math.max(anchos[c], texto(totales[c]).length());
        }

        StringBuilder sb = new StringBuilder();
        sb.append(titulo.toUpperCase()).append('\n');
        sb.append(descripcion).append("\n\n");
        agregarLinea(sb, columnas, anchos);
        int total = 0;
        for (int ancho : anchos) {
            total += ancho + 3;
        }
        sb.append("-".repeat(total)).append('\n');
        for (Object[] fila : filas) {
            agregarLinea(sb, fila, anchos);
        }
        sb.append("-".repeat(total)).append('\n');
        agregarLinea(sb, totales, anchos);
        return sb.toString();
    }

    private void agregarLinea(StringBuilder sb, Object[] valores, int[] anchos) {
        for (int c = 0; c < anchos.length; c++) {
            sb.append(String.format("%-" + anchos[c] + "s", texto(valores[c]))).append(" | ");
        }
        sb.append('\n');
    }

    private String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    // Convierte un arreglo temporal con n filas usadas en el arreglo final.
    protected Object[][] recortar(Object[][] temporal, int n) {
        Object[][] resultado = new Object[n][];
        for (int i = 0; i < n; i++) {
            resultado[i] = temporal[i];
        }
        return resultado;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
