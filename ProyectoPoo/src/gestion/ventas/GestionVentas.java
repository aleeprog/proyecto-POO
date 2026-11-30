package gestion.ventas;

import java.time.LocalDate;
import modelo.ventas.AdicionalVendible;
import modelo.unidades.UnidadInmobiliaria;
import modelo.clientes.Cliente;
import modelo.comprobantes.Comprobante;
import modelo.ventas.Copropietario;
import modelo.ventas.CotizacionVenta;
import modelo.ventas.ValidacionException;
import modelo.ventas.RegistroEstadoUnidad;
import modelo.ventas.Venta;
import util.Formato;

// Ventas guardadas en un arreglo de objetos, con las validaciones de RF05.
public class GestionVentas {

    public static final int CAPACIDAD = 300;

    private final Venta[] ventas = new Venta[CAPACIDAD];
    private int cantidad;

    // Registra una venta en estado Separada solo si cumple todas las validaciones.
    // Si alguna falla lanza ValidacionException con la causa exacta del rechazo.
    public Venta registrarVenta(Cliente cliente, UnidadInmobiliaria unidad, String asesor,
            Copropietario[] copropietarios, int nCoprop, AdicionalVendible[] adicionales, int nAdic,
            double cuotaInicial, int numeroCuotas, LocalDate hoy,
            RegistroEstadoUnidad registroEstadoUnidad) throws ValidacionException {

        actualizarEstados(hoy);
        if (cliente == null) {
            throw new ValidacionException("Seleccione un cliente.");
        }
        if (unidad == null) {
            throw new ValidacionException("Seleccione una unidad inmobiliaria.");
        }
        if (numeroCuotas < Venta.MIN_CUOTAS || numeroCuotas > Venta.MAX_CUOTAS) {
            throw new ValidacionException("El numero de cuotas directas debe estar entre 1 y 24.");
        }
        validarCopropietarios(cliente, copropietarios, nCoprop);

        // (a) La unidad debe estar Disponible y no separada por otro cliente.
        Venta ocupante = buscarVentaActivaDeUnidad(unidad);
        if (ocupante != null) {
            String quien = ocupante.getCliente().getDni().equals(cliente.getDni())
                    ? "este mismo cliente" : "otro cliente";
            throw new ValidacionException("El departamento " + unidad.getCodigo() + " de la Torre "
                    + unidad.getTorre() + " ya fue separado por " + quien
                    + " (contrato " + ocupante.getNroContratoTexto() + ", estado " + ocupante.getEstado() + ").");
        }
        if (!"Disponible".equalsIgnoreCase(unidad.getEstado())) {
            throw new ValidacionException("El departamento " + unidad.getCodigo() + " de la Torre "
                    + unidad.getTorre() + " no esta disponible (estado: " + unidad.getEstado() + ").");
        }

        // Regla propia de la modalidad (ej. tope de valor para Mivivienda).
        String noElegible = cliente.validarElegibilidad(unidad.calcularPrecio());
        if (noElegible != null) {
            throw new ValidacionException(noElegible);
        }

        // (d) Adicionales con stock en el mismo proyecto.
        if (nAdic > Venta.MAX_ADICIONALES) {
            throw new ValidacionException("Maximo " + Venta.MAX_ADICIONALES + " adicionales por venta.");
        }
        for (int i = 0; i < nAdic; i++) {
            AdicionalVendible a = adicionales[i];
            if (!a.getCodigoProyecto().equals(Formato.codigoProyecto(unidad))) {
                throw new ValidacionException("El adicional '" + a.getNombre() + "' no pertenece al proyecto "
                        + Formato.codigoProyecto(unidad) + ".");
            }
            if (a.getCantidadDisponible() <= 0) {
                throw new ValidacionException("No hay " + a.getNombre() + " disponibles en el proyecto "
                        + Formato.codigoProyecto(unidad) + ".");
            }
        }

        CotizacionVenta cot = new CotizacionVenta(cliente, unidad, adicionales, nAdic, cuotaInicial, numeroCuotas);

        // (b) Cuota inicial minima segun la modalidad.
        if (cuotaInicial < cot.getInicialMinima()) {
            throw new ValidacionException("La cuota inicial de " + Formato.moneda(cuotaInicial)
                    + " no cumple el minimo para " + cliente.getModalidad() + ": "
                    + Formato.moneda(cot.getInicialMinima()) + " ("
                    + Formato.porcentaje(cliente.getPorcentajeInicialMinimo()) + " del precio de venta).");
        }
        if (cuotaInicial > cot.getAporteCliente()) {
            throw new ValidacionException("La cuota inicial no puede superar el aporte del cliente ("
                    + Formato.moneda(cot.getAporteCliente()) + "); el resto lo financia el banco.");
        }

        // (c) La cuota mensual no puede superar el 30% del ingreso familiar.
        if (cot.getCuotaMensual() > cot.getLimiteCuota()) {
            throw new ValidacionException("La cuota mensual de " + Formato.moneda(cot.getCuotaMensual())
                    + " supera el 30% del ingreso familiar (maximo " + Formato.moneda(cot.getLimiteCuota())
                    + "). Aumente la cuota inicial o el numero de cuotas.");
        }

        if (cantidad >= CAPACIDAD) {
            throw new ValidacionException("Se alcanzo el maximo de " + CAPACIDAD + " ventas.");
        }
        Venta venta = new Venta(cliente, unidad, asesor, copropietarios, nCoprop, adicionales, nAdic, cot, hoy,
                registroEstadoUnidad);
        ventas[cantidad++] = venta;
        return venta;
    }

    private void validarCopropietarios(Cliente cliente, Copropietario[] cop, int n) throws ValidacionException {
        if (n > Venta.MAX_COPROPIETARIOS) {
            throw new ValidacionException("Maximo " + Venta.MAX_COPROPIETARIOS + " copropietarios.");
        }
        for (int i = 0; i < n; i++) {
            cop[i].validar();
            if (cop[i].getDni().equals(cliente.getDni())) {
                throw new ValidacionException("El titular no puede registrarse tambien como copropietario.");
            }
            for (int j = 0; j < i; j++) {
                if (cop[j].getDni().equals(cop[i].getDni())) {
                    throw new ValidacionException("El copropietario con DNI " + cop[i].getDni() + " esta repetido.");
                }
            }
        }
    }

    public Venta buscarVentaActivaDeUnidad(UnidadInmobiliaria unidad) {
        for (int i = 0; i < cantidad; i++) {
            UnidadInmobiliaria u = ventas[i].getUnidad();
            if (ventas[i].estaActiva() && u.getCodigo().equals(unidad.getCodigo())
                    && Formato.codigoProyecto(u).equals(Formato.codigoProyecto(unidad))) {
                return ventas[i];
            }
        }
        return null;
    }

    // Aplica vencimientos (separacion vencida, morosidad) a todas las ventas.
    public void actualizarEstados(LocalDate hoy) {
        for (int i = 0; i < cantidad; i++) {
            ventas[i].actualizarEstado(hoy);
        }
    }

    public Venta buscarPorContrato(int nroContrato) {
        for (int i = 0; i < cantidad; i++) {
            if (ventas[i].getNroContrato() == nroContrato) {
                return ventas[i];
            }
        }
        return null;
    }

    public boolean tieneVentas(String dni) {
        for (int i = 0; i < cantidad; i++) {
            if (ventas[i].getCliente().getDni().equals(dni)) {
                return true;
            }
        }
        return false;
    }

    public boolean tieneVentasActivas(String dni) {
        for (int i = 0; i < cantidad; i++) {
            if (ventas[i].getCliente().getDni().equals(dni) && ventas[i].estaActiva()) {
                return true;
            }
        }
        return false;
    }

    // Busca por contrato, cliente, DNI, unidad o estado.
    public Venta[] buscar(String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        Venta[] temporal = new Venta[cantidad];
        int n = 0;
        for (int i = 0; i < cantidad; i++) {
            Venta v = ventas[i];
            String datos = (v.getNroContratoTexto() + " " + v.getCliente().getDni() + " "
                    + v.getCliente().getNombreCompleto() + " " + v.getUnidad().getCodigo() + " "
                    + v.getEstado()).toLowerCase();
            if (t.isEmpty() || datos.contains(t)) {
                temporal[n++] = v;
            }
        }
        Venta[] resultado = new Venta[n];
        for (int i = 0; i < n; i++) {
            resultado[i] = temporal[i];
        }
        return resultado;
    }

    public Venta[] listar() {
        return buscar("");
    }

    // Todos los comprobantes emitidos (sirve para el reporte de ingresos RF08)
    public Comprobante[] listarComprobantes() {
        int total = 0;
        for (int i = 0; i < cantidad; i++) {
            total += ventas[i].getCantidadComprobantes();
        }
        Comprobante[] resultado = new Comprobante[total];
        int n = 0;
        for (int i = 0; i < cantidad; i++) {
            for (int j = 0; j < ventas[i].getCantidadComprobantes(); j++) {
                resultado[n++] = ventas[i].getComprobante(j);
            }
        }
        return resultado;
    }

    public int getCantidad() {
        return cantidad;
    }
}
