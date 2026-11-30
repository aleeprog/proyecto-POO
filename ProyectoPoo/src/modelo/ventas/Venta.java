package modelo.ventas;

import modelo.clientes.Cliente;
import modelo.clientes.ClienteCredito;
import modelo.comprobantes.Boleta;
import modelo.comprobantes.Comprobante;
import modelo.comprobantes.Factura;

import java.time.LocalDate;

import modelo.unidades.UnidadInmobiliaria;
import util.Formato;

// Venta de una unidad (RF05) con su flujo de estados y cronograma (RF06) y sus
// comprobantes (RF07). Todos los datos se guardan en arreglos de objetos.
// Flujo: Separada -> Contrato Firmado <-> En Morosidad -> Entregada
//        Separada -> Desistida (si pasan 15 dias sin pagar la cuota inicial)
public class Venta {

    public static final String SEPARADA = "Separada";
    public static final String CONTRATO_FIRMADO = "Contrato Firmado";
    public static final String EN_MOROSIDAD = "En Morosidad";
    public static final String DESISTIDA = "Desistida";
    public static final String ENTREGADA = "Entregada";

    public static final double MONTO_SEPARACION = 2000.00;
    public static final int DIAS_VIGENCIA_SEPARACION = 15;
    public static final int MIN_CUOTAS = 1;
    public static final int MAX_CUOTAS = 24;
    public static final int MAX_COPROPIETARIOS = 3;
    public static final int MAX_ADICIONALES = 10;
    public static final int CUOTAS_PARA_MOROSIDAD = 3;

    private static int correlativo = 0;

    private final int nroContrato;
    private final Cliente cliente;
    private final UnidadInmobiliaria unidad;
    private final String asesor;
    private final RegistroEstadoUnidad registroEstadoUnidad;
    private final Copropietario[] copropietarios = new Copropietario[MAX_COPROPIETARIOS];
    private int cantidadCopropietarios;
    private final AdicionalVendible[] adicionales = new AdicionalVendible[MAX_ADICIONALES];
    private int cantidadAdicionales;
    private final CotizacionVenta cotizacion;
    private final LocalDate fechaSeparacion;
    private LocalDate fechaFirma;
    private LocalDate fechaEntrega;
    private LocalDate fechaDesembolso;
    private boolean desembolsoRegistrado;
    private String estado;

    private final Cuota[] cronograma = new Cuota[MAX_CUOTAS + 2];
    private int cantidadCuotas;
    private final Comprobante[] comprobantes = new Comprobante[MAX_CUOTAS + 5];
    private int cantidadComprobantes;
    private final String[] historial = new String[100];
    private int cantidadHistorial;

    // Se llama desde GestionVentas, despues de pasar todas las validaciones.
    public Venta(Cliente cliente, UnidadInmobiliaria unidad, String asesor, Copropietario[] coprop, int nCoprop,
            AdicionalVendible[] adic, int nAdic, CotizacionVenta cotizacion, LocalDate fecha,
            RegistroEstadoUnidad registroEstadoUnidad) {
        correlativo++;
        this.nroContrato = correlativo;
        this.cliente = cliente;
        this.unidad = unidad;
        this.asesor = asesor;
        this.registroEstadoUnidad = registroEstadoUnidad;
        this.cotizacion = cotizacion;
        this.fechaSeparacion = fecha;
        for (int i = 0; i < nCoprop; i++) {
            copropietarios[cantidadCopropietarios++] = coprop[i];
        }
        for (int i = 0; i < nAdic; i++) {
            adicionales[cantidadAdicionales++] = adic[i];
            adic[i].reservar();
        }
        generarCronograma();
        this.estado = SEPARADA;
        cambiarEstadoUnidad("Separada");
        registrarHistorial(fecha, "Venta registrada. Unidad " + unidad.getCodigo() + " separada por "
                + DIAS_VIGENCIA_SEPARACION + " dias. Precio de venta " + Formato.moneda(getPrecioVenta()));
    }

    private void generarCronograma() {
        int n = 0;
        cronograma[n++] = new Cuota(0, Cuota.SEPARACION, "Pago de separacion", fechaSeparacion, MONTO_SEPARACION);
        cronograma[n++] = new Cuota(1, Cuota.INICIAL, "Saldo de cuota inicial (firma de contrato)",
                getFechaLimiteFirma(), cotizacion.getCuotaInicial() - MONTO_SEPARACION);
        double saldo = cotizacion.getSaldoDirecto();
        int numeroCuotas = cotizacion.getNumeroCuotas();
        if (saldo > 0.009) {
            double acumulado = 0;
            for (int i = 1; i <= numeroCuotas; i++) {
                double monto = (i == numeroCuotas) ? saldo - acumulado : cotizacion.getCuotaMensual();
                monto = Formato.redondear(monto);
                acumulado += monto;
                cronograma[n++] = new Cuota(i + 1, Cuota.MENSUAL, "Cuota " + i + " de " + numeroCuotas,
                        fechaSeparacion.plusMonths(i), monto);
            }
        }
        cantidadCuotas = n;
    }

    // ------------------------------------------------------------------ pagos

    // Registra el pago de la cuota en la posicion indicada y emite su comprobante.
    public Comprobante registrarPago(int indice, String tipoComprobante, String ruc, String razonSocial,
            LocalDate hoy) throws ValidacionException {
        actualizarEstado(hoy);
        verificarModificable();
        if (indice < 0 || indice >= cantidadCuotas) {
            throw new ValidacionException("Seleccione una cuota del cronograma.");
        }
        Cuota cuota = cronograma[indice];
        if (cuota.isPagada()) {
            throw new ValidacionException("La cuota '" + cuota.getConcepto() + "' ya fue pagada.");
        }
        for (int i = 0; i < indice; i++) {
            if (!cronograma[i].isPagada()) {
                throw new ValidacionException("Primero debe pagarse: " + cronograma[i].getConcepto() + ".");
            }
        }
        double interes = cuota.calcularInteres(hoy);
        Comprobante comprobante = crearComprobante(tipoComprobante, ruc, razonSocial, cuota.getConcepto(),
                cuota.getMonto(), interes, hoy);
        cuota.registrarPago(hoy, interes, comprobante.getNumero());
        agregarComprobante(comprobante);
        String detalleInteres = interes > 0 ? " (incluye interes moratorio " + Formato.moneda(interes) + ")" : "";
        registrarHistorial(hoy, "Pago de '" + cuota.getConcepto() + "' por " + Formato.moneda(comprobante.getTotal())
                + detalleInteres + ". Comprobante " + comprobante.getNumero());
        if (Cuota.INICIAL.equals(cuota.getTipo())) {
            firmarContrato(hoy);
        }
        actualizarEstado(hoy);
        return comprobante;
    }

    // Solo para credito: registra el dinero que desembolsa el banco.
    public Comprobante registrarDesembolsoBanco(String tipoComprobante, String ruc, String razonSocial,
            LocalDate hoy) throws ValidacionException {
        actualizarEstado(hoy);
        verificarModificable();
        if (getMontoBanco() <= 0) {
            throw new ValidacionException("La venta es al contado: no hay desembolso bancario.");
        }
        if (desembolsoRegistrado) {
            throw new ValidacionException("El desembolso del banco ya fue registrado.");
        }
        if (SEPARADA.equals(estado)) {
            throw new ValidacionException("El banco desembolsa despues de la firma del contrato.");
        }
        String entidad = cliente instanceof ClienteCredito ? ((ClienteCredito) cliente).getEntidadFinanciera() : "banco";
        Comprobante comprobante = crearComprobante(tipoComprobante, ruc, razonSocial,
                "Desembolso de credito - " + entidad, getMontoBanco(), 0, hoy);
        desembolsoRegistrado = true;
        fechaDesembolso = hoy;
        agregarComprobante(comprobante);
        registrarHistorial(hoy, "Desembolso del banco (" + entidad + ") por " + Formato.moneda(getMontoBanco())
                + ". Comprobante " + comprobante.getNumero());
        return comprobante;
    }

    private Comprobante crearComprobante(String tipo, String ruc, String razonSocial, String concepto,
            double capital, double interes, LocalDate hoy) throws ValidacionException {
        if (Factura.TIPO.equalsIgnoreCase(tipo)) {
            Factura.validarDatos(ruc, razonSocial);
            return new Factura(hoy, this, concepto, capital, interes, ruc.trim(), razonSocial.trim());
        }
        return new Boleta(hoy, this, concepto, capital, interes);
    }

    private void agregarComprobante(Comprobante c) {
        if (cantidadComprobantes < comprobantes.length) {
            comprobantes[cantidadComprobantes++] = c;
        }
    }

    // ------------------------------------------------------------------ estados

    private void firmarContrato(LocalDate hoy) {
        fechaFirma = hoy;
        cambiarEstado(CONTRATO_FIRMADO, hoy, "Cuota inicial pagada: contrato firmado.");
        cambiarEstadoUnidad("Vendida");
    }

    // Revisa vencimientos: separacion vencida (Desistida) y morosidad.
    public void actualizarEstado(LocalDate hoy) {
        if (esEstadoFinal()) {
            return;
        }
        if (SEPARADA.equals(estado)) {
            if (hoy.isAfter(getFechaLimiteFirma())) {
                cambiarEstado(DESISTIDA, hoy, "La separacion vencio sin firma de contrato.");
                cambiarEstadoUnidad("Disponible");
                for (int i = 0; i < cantidadAdicionales; i++) {
                    adicionales[i].liberar();
                }
            }
            return;
        }
        int vencidas = contarCuotasVencidas(hoy);
        if (CONTRATO_FIRMADO.equals(estado) && vencidas >= CUOTAS_PARA_MOROSIDAD) {
            cambiarEstado(EN_MOROSIDAD, hoy, "El cliente tiene " + vencidas + " cuotas vencidas.");
        } else if (EN_MOROSIDAD.equals(estado) && vencidas < CUOTAS_PARA_MOROSIDAD) {
            cambiarEstado(CONTRATO_FIRMADO, hoy, "El cliente regularizo sus pagos.");
        }
    }

    // Entrega (RF06): solo si la torre esta al 100% y no hay saldo pendiente
    public boolean puedeEntregarse() {
        return CONTRATO_FIRMADO.equals(estado) && getSaldoPendiente() <= 0.009;
    }

    public void marcarEntregada(boolean torreAl100, LocalDate hoy) throws ValidacionException {
        verificarModificable();
        if (!torreAl100) {
            throw new ValidacionException("La torre " + unidad.getTorre() + " aun no tiene 100% de avance.");
        }
        if (getSaldoPendiente() > 0.009) {
            throw new ValidacionException("La venta tiene saldo pendiente de " + Formato.moneda(getSaldoPendiente()) + ".");
        }
        if (!CONTRATO_FIRMADO.equals(estado)) {
            throw new ValidacionException("Solo se entrega una venta con contrato firmado y al dia.");
        }
        fechaEntrega = hoy;
        cambiarEstado(ENTREGADA, hoy, "Unidad entregada al cliente.");
        cambiarEstadoUnidad("Entregada");
    }

    // Cambia el estado de la unidad para que sea coherente con la venta
    private void cambiarEstadoUnidad(String nuevoEstado) {
        unidad.setEstado(nuevoEstado);
        if (registroEstadoUnidad != null) {
            registroEstadoUnidad.cambiarEstado(
                    Formato.codigoProyecto(unidad), unidad.getCodigo(), nuevoEstado);
        }
    }

    private void cambiarEstado(String nuevo, LocalDate fecha, String motivo) {
        String anterior = estado;
        estado = nuevo;
        registrarHistorial(fecha, anterior + " -> " + nuevo + ": " + motivo);
    }

    private void registrarHistorial(LocalDate fecha, String texto) {
        if (cantidadHistorial < historial.length) {
            historial[cantidadHistorial++] = Formato.fecha(fecha) + "  " + texto;
        }
    }

    private void verificarModificable() throws ValidacionException {
        if (esEstadoFinal()) {
            throw new ValidacionException("La venta esta " + estado + " y ya no puede modificarse.");
        }
    }

    public boolean esEstadoFinal() {
        return ENTREGADA.equals(estado) || DESISTIDA.equals(estado);
    }

    public boolean estaActiva() {
        return !DESISTIDA.equals(estado);
    }

    // ------------------------------------------------------------------ calculos

    public int contarCuotasVencidas(LocalDate hoy) {
        int total = 0;
        for (int i = 0; i < cantidadCuotas; i++) {
            if (Cuota.MENSUAL.equals(cronograma[i].getTipo()) && cronograma[i].estaVencida(hoy)) {
                total++;
            }
        }
        return total;
    }

    public double getMontoVencido(LocalDate hoy) {
        double total = 0;
        for (int i = 0; i < cantidadCuotas; i++) {
            if (cronograma[i].estaVencida(hoy)) {
                total += cronograma[i].getMonto();
            }
        }
        return Formato.redondear(total);
    }

    public double getInteresesPendientes(LocalDate hoy) {
        double total = 0;
        for (int i = 0; i < cantidadCuotas; i++) {
            total += cronograma[i].calcularInteres(hoy);
        }
        return Formato.redondear(total);
    }

    public long getMaxDiasAtraso(LocalDate hoy) {
        long max = 0;
        for (int i = 0; i < cantidadCuotas; i++) {
            max = Math.max(max, cronograma[i].diasAtraso(hoy));
        }
        return max;
    }

    // Capital pagado: cuotas pagadas mas el desembolso del banco.
    public double getTotalPagado() {
        double total = desembolsoRegistrado ? getMontoBanco() : 0;
        for (int i = 0; i < cantidadCuotas; i++) {
            if (cronograma[i].isPagada()) {
                total += cronograma[i].getMonto();
            }
        }
        return Formato.redondear(total);
    }

    public double getInteresesPagados() {
        double total = 0;
        for (int i = 0; i < cantidadCuotas; i++) {
            total += cronograma[i].getInteresPagado();
        }
        return Formato.redondear(total);
    }

    public double getSaldoPendiente() {
        return Formato.redondear(Math.max(0, getPrecioVenta() - getTotalPagado()));
    }

    public LocalDate getFechaLimiteFirma() {
        return fechaSeparacion.plusDays(DIAS_VIGENCIA_SEPARACION);
    }

    // ------------------------------------------------------------------ getters

    public int getNroContrato() {
        return nroContrato;
    }

    public String getNroContratoTexto() {
        return String.format("%04d", nroContrato);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public UnidadInmobiliaria getUnidad() {
        return unidad;
    }

    public String getAsesor() {
        return asesor;
    }

    public String getEstado() {
        return estado;
    }

    public CotizacionVenta getCotizacion() {
        return cotizacion;
    }

    public double getPrecioVenta() {
        return cotizacion.getPrecioVenta();
    }

    public double getMontoBanco() {
        return cotizacion.getMontoBanco();
    }

    public boolean isDesembolsoRegistrado() {
        return desembolsoRegistrado;
    }

    public LocalDate getFechaSeparacion() {
        return fechaSeparacion;
    }

    public LocalDate getFechaFirma() {
        return fechaFirma;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public LocalDate getFechaDesembolso() {
        return fechaDesembolso;
    }

    public int getCantidadCopropietarios() {
        return cantidadCopropietarios;
    }

    public Copropietario getCopropietario(int i) {
        return copropietarios[i];
    }

    public int getCantidadAdicionales() {
        return cantidadAdicionales;
    }

    public AdicionalVendible getAdicional(int i) {
        return adicionales[i];
    }

    public int getCantidadCuotas() {
        return cantidadCuotas;
    }

    public Cuota getCuota(int i) {
        return cronograma[i];
    }

    public int getCantidadComprobantes() {
        return cantidadComprobantes;
    }

    public Comprobante getComprobante(int i) {
        return comprobantes[i];
    }

    public int getCantidadHistorial() {
        return cantidadHistorial;
    }

    public String getHistorial(int i) {
        return historial[i];
    }

    @Override
    public String toString() {
        return "Contrato " + getNroContratoTexto() + " | " + cliente.getNombreCompleto() + " | "
                + Formato.codigoProyecto(unidad) + " " + unidad.getCodigo() + " | " + estado;
    }
}
