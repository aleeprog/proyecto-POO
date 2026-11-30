package modelo.comprobantes;

import modelo.ventas.Venta;
import modelo.clientes.Cliente;

import java.time.LocalDate;

import util.Formato;

// Foto del estado de cuenta de una venta en una fecha (RF07).
public class EstadoCuenta implements Imprimible {

    private final Venta venta;
    private final LocalDate fecha;
    private final double precioTotal;
    private final double igvTotal;
    private final double pagado;
    private final double interesesPagados;
    private final int cuotasVencidas;
    private final double montoVencido;
    private final double interesesPendientes;
    private final double saldoPendiente;

    public EstadoCuenta(Venta venta, LocalDate fecha) {
        this.venta = venta;
        this.fecha = fecha;
        this.precioTotal = venta.getPrecioVenta();
        this.igvTotal = Comprobante.calcularIgv(precioTotal);
        this.pagado = venta.getTotalPagado();
        this.interesesPagados = venta.getInteresesPagados();
        this.cuotasVencidas = venta.contarCuotasVencidas(fecha);
        this.montoVencido = venta.getMontoVencido(fecha);
        this.interesesPendientes = venta.getInteresesPendientes(fecha);
        this.saldoPendiente = venta.getSaldoPendiente();
    }

    @Override
    public String generarTexto() {
        Cliente c = venta.getCliente();
        StringBuilder sb = new StringBuilder();
        sb.append("ESTADO DE CUENTA al ").append(Formato.fecha(fecha)).append('\n');
        sb.append("------------------------------------------------\n");
        sb.append("Contrato:   ").append(venta.getNroContratoTexto()).append("   Estado: ").append(venta.getEstado()).append('\n');
        sb.append("Cliente:    ").append(c.getNombreCompleto()).append(" (DNI ").append(c.getDni()).append(")\n");
        if (c.getConyuge() != null) {
            sb.append("            ").append(c.getConyuge().getDescripcion()).append('\n');
        }
        for (int i = 0; i < venta.getCantidadCopropietarios(); i++) {
            sb.append("            ").append(venta.getCopropietario(i).getDescripcion()).append('\n');
        }
        sb.append("Modalidad:  ").append(c.getModalidad()).append('\n');
        sb.append("Unidad:     ").append(Formato.describirUnidad(venta.getUnidad())).append('\n');
        for (int i = 0; i < venta.getCantidadAdicionales(); i++) {
            sb.append("            + ").append(venta.getAdicional(i).getTipo()).append(": ")
                    .append(venta.getAdicional(i).getNombre()).append(' ')
                    .append(Formato.moneda(venta.getAdicional(i).getPrecio())).append('\n');
        }
        sb.append("------------------------------------------------\n");
        sb.append(venta.getCotizacion().generarTexto()).append('\n');
        sb.append("------------------------------------------------\n");
        sb.append(String.format("%-28s %18s%n", "Precio total", Formato.moneda(precioTotal)));
        sb.append(String.format("%-28s %18s%n", "IGV incluido (construccion)", Formato.moneda(igvTotal)));
        sb.append(String.format("%-28s %18s%n", "Pagado (capital)", Formato.moneda(pagado)));
        sb.append(String.format("%-28s %18s%n", "Intereses moratorios pagados", Formato.moneda(interesesPagados)));
        sb.append(String.format("%-28s %18s%n", "Cuotas vencidas", String.valueOf(cuotasVencidas)));
        sb.append(String.format("%-28s %18s%n", "Monto vencido", Formato.moneda(montoVencido)));
        sb.append(String.format("%-28s %18s%n", "Intereses pendientes", Formato.moneda(interesesPendientes)));
        sb.append(String.format("%-28s %18s%n", "SALDO PENDIENTE", Formato.moneda(saldoPendiente)));
        return sb.toString();
    }

    public double getPrecioTotal() {
        return precioTotal;
    }

    public double getIgvTotal() {
        return igvTotal;
    }

    public double getPagado() {
        return pagado;
    }

    public double getInteresesPagados() {
        return interesesPagados;
    }

    public int getCuotasVencidas() {
        return cuotasVencidas;
    }

    public double getMontoVencido() {
        return montoVencido;
    }

    public double getInteresesPendientes() {
        return interesesPendientes;
    }

    public double getSaldoPendiente() {
        return saldoPendiente;
    }
}
