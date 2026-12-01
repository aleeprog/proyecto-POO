package gestion.obra;

import java.time.LocalDate;
import modelo.empleados.IngenieroResidente;
import modelo.obra.AvanceTorre;
import modelo.obra.ObservacionGarantia;
import modelo.obra.RegistroAvance;
import modelo.proyectos.Proyecto;
import modelo.ventas.ValidacionException;
import modelo.ventas.Venta;
import util.Formato;

// RF06 (parte del Ingeniero Residente): avance de obra por torre y partida,
// entrega de unidades y observaciones de garantia. Todo en arreglos de objetos.
public class GestionObra {

    public static final int CAPACIDAD_TORRES = 300;
    public static final int CAPACIDAD_REGISTROS = 3000;
    public static final int CAPACIDAD_OBSERVACIONES = 1000;

    private final AvanceTorre[] torres = new AvanceTorre[CAPACIDAD_TORRES];
    private int cantidadTorres;
    private final RegistroAvance[] registros = new RegistroAvance[CAPACIDAD_REGISTROS];
    private int cantidadRegistros;
    private final ObservacionGarantia[] observaciones = new ObservacionGarantia[CAPACIDAD_OBSERVACIONES];
    private int cantidadObservaciones;

    // ------------------------------------------------------------------ avance de obra

    // El ingeniero registra el % de una partida de una torre de SU proyecto.
    public RegistroAvance registrarAvance(IngenieroResidente ingeniero, Proyecto proyecto, int torre,
            String partida, double porcentaje, LocalDate fecha) throws ValidacionException {
        verificarIngenieroDelProyecto(ingeniero, proyecto);
        if (torre < 1 || torre > proyecto.getCantidadTorres()) {
            throw new ValidacionException("El proyecto " + proyecto.getCodigo() + " tiene torres del 1 al "
                    + proyecto.getCantidadTorres() + ".");
        }
        if (cantidadRegistros >= CAPACIDAD_REGISTROS) {
            throw new ValidacionException("Se alcanzo el maximo de registros de avance.");
        }
        AvanceTorre avance = obtenerOCrear(proyecto.getCodigo(), torre);
        double anterior = avance.registrarAvance(partida, porcentaje);
        RegistroAvance registro = new RegistroAvance(fecha, proyecto.getCodigo(), torre,
                avance.buscarPartida(partida).getNombre(), anterior, Formato.redondear(porcentaje),
                ingeniero.getUsuario(), ingeniero.getNombreCompleto());
        registros[cantidadRegistros++] = registro;
        return registro;
    }

    // Devuelve el avance de la torre; si aun no tiene registros devuelve uno en 0%.
    public AvanceTorre buscarAvanceTorre(String codigoProyecto, int torre) {
        for (int i = 0; i < cantidadTorres; i++) {
            if (torres[i].getCodigoProyecto().equalsIgnoreCase(codigoProyecto) && torres[i].getTorre() == torre) {
                return torres[i];
            }
        }
        return new AvanceTorre(codigoProyecto, torre);
    }

    private AvanceTorre obtenerOCrear(String codigoProyecto, int torre) throws ValidacionException {
        for (int i = 0; i < cantidadTorres; i++) {
            if (torres[i].getCodigoProyecto().equalsIgnoreCase(codigoProyecto) && torres[i].getTorre() == torre) {
                return torres[i];
            }
        }
        if (cantidadTorres >= CAPACIDAD_TORRES) {
            throw new ValidacionException("Se alcanzo el maximo de torres con avance registrado.");
        }
        AvanceTorre nuevo = new AvanceTorre(codigoProyecto, torre);
        torres[cantidadTorres++] = nuevo;
        return nuevo;
    }

    public double getAvancePonderado(String codigoProyecto, int torre) {
        return buscarAvanceTorre(codigoProyecto, torre).calcularAvancePonderado();
    }

    public boolean torreAl100(String codigoProyecto, int torre) {
        return buscarAvanceTorre(codigoProyecto, torre).estaAl100();
    }

    // Promedio del avance de todas las torres de un proyecto.
    public double getAvanceProyecto(Proyecto proyecto) {
        if (proyecto == null || proyecto.getCantidadTorres() <= 0) {
            return 0;
        }
        double suma = 0;
        for (int t = 1; t <= proyecto.getCantidadTorres(); t++) {
            suma += getAvancePonderado(proyecto.getCodigo(), t);
        }
        return Formato.redondear(suma / proyecto.getCantidadTorres());
    }

    // Historial de avance de un proyecto (o de todos si el codigo esta vacio).
    public RegistroAvance[] listarRegistros(String codigoProyecto) {
        RegistroAvance[] temporal = new RegistroAvance[cantidadRegistros];
        int n = 0;
        for (int i = cantidadRegistros - 1; i >= 0; i--) {
            if (codigoProyecto == null || codigoProyecto.isEmpty()
                    || registros[i].getCodigoProyecto().equalsIgnoreCase(codigoProyecto)) {
                temporal[n++] = registros[i];
            }
        }
        RegistroAvance[] resultado = new RegistroAvance[n];
        for (int i = 0; i < n; i++) {
            resultado[i] = temporal[i];
        }
        return resultado;
    }

    // ------------------------------------------------------------------ entrega

    // Entrega la unidad solo si la torre esta al 100% y la venta no tiene saldo.
    // La regla esta en Venta.marcarEntregada (modulo de ventas).
    public void entregarUnidad(IngenieroResidente ingeniero, Venta venta, LocalDate hoy)
            throws ValidacionException {
        if (venta == null) {
            throw new ValidacionException("Seleccione la venta de la unidad a entregar.");
        }
        String codigoProyecto = Formato.codigoProyecto(venta.getUnidad());
        if (ingeniero == null || !codigoProyecto.equalsIgnoreCase(ingeniero.getCodigoProyectoCargo())) {
            throw new ValidacionException("Solo el ingeniero a cargo del proyecto " + codigoProyecto
                    + " puede entregar esta unidad.");
        }
        venta.actualizarEstado(hoy);
        venta.marcarEntregada(torreAl100(codigoProyecto, venta.getUnidad().getTorre()), hoy);
    }

    // Motivo por el que una venta aun no se puede entregar (null si ya se puede).
    public String motivoNoEntrega(Venta venta) {
        if (Venta.ENTREGADA.equals(venta.getEstado())) {
            return "Ya fue entregada.";
        }
        if (!venta.estaActiva()) {
            return "La venta esta " + venta.getEstado() + ".";
        }
        String codigoProyecto = Formato.codigoProyecto(venta.getUnidad());
        if (!torreAl100(codigoProyecto, venta.getUnidad().getTorre())) {
            return "Torre " + venta.getUnidad().getTorre() + " al "
                    + getAvancePonderado(codigoProyecto, venta.getUnidad().getTorre()) + "%.";
        }
        if (venta.getSaldoPendiente() > 0.009) {
            return "Saldo pendiente " + Formato.moneda(venta.getSaldoPendiente()) + ".";
        }
        if (!Venta.CONTRATO_FIRMADO.equals(venta.getEstado())) {
            return "La venta esta " + venta.getEstado() + ".";
        }
        return null;
    }

    // ------------------------------------------------------------------ postventa

    public ObservacionGarantia registrarObservacion(IngenieroResidente ingeniero, Venta venta,
            String categoria, String descripcion, LocalDate fecha) throws ValidacionException {
        if (venta == null) {
            throw new ValidacionException("Seleccione la unidad entregada.");
        }
        if (!Venta.ENTREGADA.equals(venta.getEstado())) {
            throw new ValidacionException("Solo se registran observaciones de garantia de unidades entregadas.");
        }
        String codigoProyecto = Formato.codigoProyecto(venta.getUnidad());
        if (ingeniero == null || !codigoProyecto.equalsIgnoreCase(ingeniero.getCodigoProyectoCargo())) {
            throw new ValidacionException("Solo el ingeniero a cargo del proyecto " + codigoProyecto
                    + " atiende su postventa.");
        }
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new ValidacionException("Seleccione la categoria de la observacion.");
        }
        if (descripcion == null || descripcion.trim().length() < 5) {
            throw new ValidacionException("Describa la observacion del cliente (minimo 5 caracteres).");
        }
        if (cantidadObservaciones >= CAPACIDAD_OBSERVACIONES) {
            throw new ValidacionException("Se alcanzo el maximo de observaciones registradas.");
        }
        ObservacionGarantia obs = new ObservacionGarantia(venta, categoria, descripcion, fecha,
                ingeniero.getNombreCompleto());
        observaciones[cantidadObservaciones++] = obs;
        return obs;
    }

    public void cerrarObservacion(IngenieroResidente ingeniero, int numero, String solucion, LocalDate fecha)
            throws ValidacionException {
        ObservacionGarantia obs = buscarObservacion(numero);
        if (obs == null) {
            throw new ValidacionException("Seleccione una observacion de la tabla.");
        }
        String codigoProyecto = Formato.codigoProyecto(obs.getVenta().getUnidad());
        if (ingeniero == null || !codigoProyecto.equalsIgnoreCase(ingeniero.getCodigoProyectoCargo())) {
            throw new ValidacionException("Solo el ingeniero a cargo del proyecto " + codigoProyecto
                    + " puede cerrar esta observacion.");
        }
        obs.cerrar(solucion, fecha, ingeniero.getNombreCompleto());
    }

    public ObservacionGarantia buscarObservacion(int numero) {
        for (int i = 0; i < cantidadObservaciones; i++) {
            if (observaciones[i].getNumero() == numero) {
                return observaciones[i];
            }
        }
        return null;
    }

    public ObservacionGarantia[] listarObservaciones(String codigoProyecto) {
        ObservacionGarantia[] temporal = new ObservacionGarantia[cantidadObservaciones];
        int n = 0;
        for (int i = cantidadObservaciones - 1; i >= 0; i--) {
            if (codigoProyecto == null || codigoProyecto.isEmpty() || codigoProyecto.equalsIgnoreCase(
                    Formato.codigoProyecto(observaciones[i].getVenta().getUnidad()))) {
                temporal[n++] = observaciones[i];
            }
        }
        ObservacionGarantia[] resultado = new ObservacionGarantia[n];
        for (int i = 0; i < n; i++) {
            resultado[i] = temporal[i];
        }
        return resultado;
    }

    // ------------------------------------------------------------------ apoyo

    private void verificarIngenieroDelProyecto(IngenieroResidente ingeniero, Proyecto proyecto)
            throws ValidacionException {
        if (ingeniero == null) {
            throw new ValidacionException("Solo un Ingeniero Residente registra el avance de obra.");
        }
        if (proyecto == null) {
            throw new ValidacionException("El proyecto no existe.");
        }
        if (!proyecto.getCodigo().equalsIgnoreCase(ingeniero.getCodigoProyectoCargo())) {
            throw new ValidacionException("El ingeniero " + ingeniero.getNombreCompleto()
                    + " no esta a cargo del proyecto " + proyecto.getCodigo() + ".");
        }
    }

    public int getCantidadRegistros() {
        return cantidadRegistros;
    }

    public int getCantidadObservaciones() {
        return cantidadObservaciones;
    }
}
