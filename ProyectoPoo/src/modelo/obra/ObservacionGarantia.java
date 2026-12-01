package modelo.obra;

import java.time.LocalDate;
import modelo.comprobantes.Imprimible;
import modelo.ventas.ValidacionException;
import modelo.ventas.Venta;
import util.Formato;

// Observacion de garantia (postventa) que el cliente reporta despues de recibir
// su departamento (RF06). El Ingeniero Residente la registra y luego la cierra.
public class ObservacionGarantia implements Imprimible {

    public static final String ABIERTA = "Abierta";
    public static final String CERRADA = "Cerrada";

    public static final String[] CATEGORIAS = {
        "Acabados", "Instalaciones sanitarias", "Instalaciones electricas",
        "Carpinteria y puertas", "Ventanas y vidrios", "Estructural", "Otro"
    };

    private static int correlativo = 0;

    private final int numero;
    private final Venta venta;
    private final String categoria;
    private final String descripcion;
    private final LocalDate fechaRegistro;
    private final String ingenieroRegistro;
    private String estado;
    private LocalDate fechaCierre;
    private String solucion;
    private String ingenieroCierre;

    // Se llama desde GestionObra, despues de validar los datos.
    public ObservacionGarantia(Venta venta, String categoria, String descripcion, LocalDate fecha,
            String ingeniero) {
        correlativo++;
        this.numero = correlativo;
        this.venta = venta;
        this.categoria = categoria;
        this.descripcion = descripcion.trim();
        this.fechaRegistro = fecha;
        this.ingenieroRegistro = ingeniero;
        this.estado = ABIERTA;
    }

    public void cerrar(String solucion, LocalDate fecha, String ingeniero) throws ValidacionException {
        if (CERRADA.equals(estado)) {
            throw new ValidacionException("La observacion " + getNumeroTexto() + " ya fue cerrada.");
        }
        if (solucion == null || solucion.trim().isEmpty()) {
            throw new ValidacionException("Describa la solucion aplicada para cerrar la observacion.");
        }
        this.solucion = solucion.trim();
        this.fechaCierre = fecha;
        this.ingenieroCierre = ingeniero;
        this.estado = CERRADA;
    }

    public boolean estaAbierta() {
        return ABIERTA.equals(estado);
    }

    // Dias que la observacion estuvo (o lleva) abierta.
    public long diasAbierta(LocalDate hoy) {
        LocalDate fin = fechaCierre != null ? fechaCierre : hoy;
        return java.time.temporal.ChronoUnit.DAYS.between(fechaRegistro, fin);
    }

    @Override
    public String generarTexto() {
        String linea = "------------------------------------------------\n";
        StringBuilder sb = new StringBuilder();
        sb.append("   OBSERVACION DE GARANTIA N. ").append(getNumeroTexto()).append('\n');
        sb.append(linea);
        sb.append("Contrato:    ").append(venta.getNroContratoTexto()).append('\n');
        sb.append("Cliente:     ").append(venta.getCliente().getNombreCompleto()).append('\n');
        sb.append("Unidad:      ").append(Formato.codigoProyecto(venta.getUnidad())).append(" - Torre ")
                .append(venta.getUnidad().getTorre()).append(" - ").append(venta.getUnidad().getCodigo()).append('\n');
        sb.append("Categoria:   ").append(categoria).append('\n');
        sb.append("Registrada:  ").append(Formato.fecha(fechaRegistro)).append(" por ").append(ingenieroRegistro)
                .append('\n');
        sb.append(linea);
        sb.append("Descripcion: ").append(descripcion).append('\n');
        sb.append(linea);
        sb.append("Estado:      ").append(estado).append('\n');
        if (!estaAbierta()) {
            sb.append("Cerrada:     ").append(Formato.fecha(fechaCierre)).append(" por ").append(ingenieroCierre)
                    .append('\n');
            sb.append("Solucion:    ").append(solucion).append('\n');
        }
        return sb.toString();
    }

    public int getNumero() {
        return numero;
    }

    public String getNumeroTexto() {
        return String.format("OG-%04d", numero);
    }

    public Venta getVenta() {
        return venta;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public String getIngenieroRegistro() {
        return ingenieroRegistro;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDate getFechaCierre() {
        return fechaCierre;
    }

    public String getSolucion() {
        return solucion;
    }

    public String getIngenieroCierre() {
        return ingenieroCierre;
    }
}
