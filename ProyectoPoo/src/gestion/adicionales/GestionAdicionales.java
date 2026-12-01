package gestion.adicionales;

import gestion.ventas.GestionVentas;
import modelo.adicionales.Adicional;
import modelo.adicionales.ItemComercial;
import modelo.adicionales.PaquetePromocional;
import modelo.ventas.AdicionalVendible;
import modelo.ventas.ProveedorAdicionales;
import modelo.ventas.ValidacionException;
import modelo.ventas.Venta;

// RF04 - Adicionales y paquetes promocionales guardados en arreglos de objetos.
// Implementa ProveedorAdicionales para que la ventana de ventas (RF05) los muestre.
public class GestionAdicionales implements ProveedorAdicionales {

    public static final int CAPACIDAD_ADICIONALES = 200;
    public static final int CAPACIDAD_PAQUETES = 100;

    private final Adicional[] adicionales = new Adicional[CAPACIDAD_ADICIONALES];
    private int cantidadAdicionales;
    private final PaquetePromocional[] paquetes = new PaquetePromocional[CAPACIDAD_PAQUETES];
    private int cantidadPaquetes;

    // Para saber si un adicional o paquete ya forma parte de una venta.
    private final GestionVentas gestionVentas;

    public GestionAdicionales(GestionVentas gestionVentas) {
        this.gestionVentas = gestionVentas;
    }

    // ------------------------------------------------------------------ adicionales

    public void registrarAdicional(Adicional adicional) throws ValidacionException {
        if (adicional == null) {
            throw new ValidacionException("Ingrese los datos del adicional.");
        }
        adicional.validar();
        verificarCodigoLibre(adicional.getCodigoProyecto(), adicional.getCodigo());
        if (cantidadAdicionales >= CAPACIDAD_ADICIONALES) {
            throw new ValidacionException("Se alcanzo el maximo de " + CAPACIDAD_ADICIONALES + " adicionales.");
        }
        adicionales[cantidadAdicionales++] = adicional;
    }

    // Modifica nombre, categoria, precio y stock. El codigo y el proyecto no cambian.
    public void modificarAdicional(String codigoProyecto, String codigo, String nombre, String categoria,
            double precio, int cantidadDisponible) throws ValidacionException {
        Adicional actual = buscarAdicional(codigoProyecto, codigo);
        if (actual == null) {
            throw new ValidacionException("No se encontro el adicional " + codigo + ".");
        }
        // Se valida con un objeto temporal para no dejar datos a medias.
        Adicional temporal = new Adicional(codigo, nombre, codigoProyecto, categoria, precio, cantidadDisponible);
        temporal.validar();
        actual.actualizar(nombre, categoria, precio, cantidadDisponible);
    }

    public void eliminarAdicional(String codigoProyecto, String codigo) throws ValidacionException {
        int pos = posicionAdicional(codigoProyecto, codigo);
        if (pos < 0) {
            throw new ValidacionException("No se encontro el adicional " + codigo + ".");
        }
        Adicional adicional = adicionales[pos];
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].incluye(adicional)) {
                throw new ValidacionException("No se puede eliminar '" + adicional.getNombre()
                        + "': forma parte del paquete " + paquetes[i].getNombre() + ".");
            }
        }
        if (estaEnVentas(adicional)) {
            throw new ValidacionException("No se puede eliminar '" + adicional.getNombre()
                    + "': ya fue incluido en una venta.");
        }
        for (int i = pos; i < cantidadAdicionales - 1; i++) {
            adicionales[i] = adicionales[i + 1];
        }
        adicionales[--cantidadAdicionales] = null;
    }

    public Adicional buscarAdicional(String codigoProyecto, String codigo) {
        int pos = posicionAdicional(codigoProyecto, codigo);
        return pos < 0 ? null : adicionales[pos];
    }

    private int posicionAdicional(String codigoProyecto, String codigo) {
        for (int i = 0; i < cantidadAdicionales; i++) {
            if (coincide(adicionales[i], codigoProyecto, codigo)) {
                return i;
            }
        }
        return -1;
    }

    // Adicionales de un proyecto (o de todos si el codigo esta vacio).
    public Adicional[] listarAdicionales(String codigoProyecto, String texto) {
        Adicional[] temporal = new Adicional[cantidadAdicionales];
        int n = 0;
        for (int i = 0; i < cantidadAdicionales; i++) {
            if (perteneceAlProyecto(adicionales[i], codigoProyecto) && contieneTexto(adicionales[i], texto)) {
                temporal[n++] = adicionales[i];
            }
        }
        Adicional[] resultado = new Adicional[n];
        for (int i = 0; i < n; i++) {
            resultado[i] = temporal[i];
        }
        return resultado;
    }

    // ------------------------------------------------------------------ paquetes

    public void registrarPaquete(PaquetePromocional paquete) throws ValidacionException {
        if (paquete == null) {
            throw new ValidacionException("Ingrese los datos del paquete.");
        }
        paquete.validar();
        verificarCodigoLibre(paquete.getCodigoProyecto(), paquete.getCodigo());
        if (cantidadPaquetes >= CAPACIDAD_PAQUETES) {
            throw new ValidacionException("Se alcanzo el maximo de " + CAPACIDAD_PAQUETES + " paquetes.");
        }
        paquetes[cantidadPaquetes++] = paquete;
    }

    // Recibe el paquete con los nuevos datos y los copia al paquete guardado.
    public void modificarPaquete(PaquetePromocional nuevosDatos) throws ValidacionException {
        if (nuevosDatos == null) {
            throw new ValidacionException("Ingrese los datos del paquete.");
        }
        PaquetePromocional actual = buscarPaquete(nuevosDatos.getCodigoProyecto(), nuevosDatos.getCodigo());
        if (actual == null) {
            throw new ValidacionException("No se encontro el paquete " + nuevosDatos.getCodigo() + ".");
        }
        nuevosDatos.validar();
        // Si ya se vendio, cambiar su contenido descuadraria el stock reservado.
        if (estaEnVentasActivas(actual) && !actual.mismoContenido(nuevosDatos)) {
            throw new ValidacionException("El paquete '" + actual.getNombre()
                    + "' ya esta en ventas activas: solo se puede cambiar su nombre y precio.");
        }
        actual.actualizarDesde(nuevosDatos);
    }

    public void eliminarPaquete(String codigoProyecto, String codigo) throws ValidacionException {
        int pos = -1;
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (coincide(paquetes[i], codigoProyecto, codigo)) {
                pos = i;
            }
        }
        if (pos < 0) {
            throw new ValidacionException("No se encontro el paquete " + codigo + ".");
        }
        if (estaEnVentas(paquetes[pos])) {
            throw new ValidacionException("No se puede eliminar el paquete '" + paquetes[pos].getNombre()
                    + "': ya fue incluido en una venta.");
        }
        for (int i = pos; i < cantidadPaquetes - 1; i++) {
            paquetes[i] = paquetes[i + 1];
        }
        paquetes[--cantidadPaquetes] = null;
    }

    public PaquetePromocional buscarPaquete(String codigoProyecto, String codigo) {
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (coincide(paquetes[i], codigoProyecto, codigo)) {
                return paquetes[i];
            }
        }
        return null;
    }

    public PaquetePromocional[] listarPaquetes(String codigoProyecto, String texto) {
        PaquetePromocional[] temporal = new PaquetePromocional[cantidadPaquetes];
        int n = 0;
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (perteneceAlProyecto(paquetes[i], codigoProyecto) && contieneTexto(paquetes[i], texto)) {
                temporal[n++] = paquetes[i];
            }
        }
        PaquetePromocional[] resultado = new PaquetePromocional[n];
        for (int i = 0; i < n; i++) {
            resultado[i] = temporal[i];
        }
        return resultado;
    }

    // ------------------------------------------------------------------ conexion con ventas

    // Adicionales y paquetes de un proyecto para la ventana de ventas (RF05).
    @Override
    public AdicionalVendible[] listarAdicionales(String codigoProyecto) {
        Adicional[] ad = listarAdicionales(codigoProyecto, "");
        PaquetePromocional[] pq = listarPaquetes(codigoProyecto, "");
        AdicionalVendible[] resultado = new AdicionalVendible[ad.length + pq.length];
        int n = 0;
        for (Adicional a : ad) {
            resultado[n++] = a;
        }
        for (PaquetePromocional p : pq) {
            resultado[n++] = p;
        }
        return resultado;
    }

    // ------------------------------------------------------------------ apoyo

    // El codigo es unico por proyecto entre adicionales y paquetes.
    private void verificarCodigoLibre(String codigoProyecto, String codigo) throws ValidacionException {
        if (buscarAdicional(codigoProyecto, codigo) != null || buscarPaquete(codigoProyecto, codigo) != null) {
            throw new ValidacionException("Ya existe un adicional o paquete con el codigo " + codigo
                    + " en el proyecto " + codigoProyecto + ".");
        }
    }

    private boolean estaEnVentas(AdicionalVendible item) {
        return contarVentas(item, false) > 0;
    }

    private boolean estaEnVentasActivas(AdicionalVendible item) {
        return contarVentas(item, true) > 0;
    }

    // Cuenta las ventas que incluyen el item (solo las activas si se indica).
    private int contarVentas(AdicionalVendible item, boolean soloActivas) {
        if (gestionVentas == null) {
            return 0;
        }
        int total = 0;
        Venta[] ventas = gestionVentas.listar();
        for (Venta v : ventas) {
            if (soloActivas && !v.estaActiva()) {
                continue;
            }
            for (int j = 0; j < v.getCantidadAdicionales(); j++) {
                if (v.getAdicional(j) == item) {
                    total++;
                }
            }
        }
        return total;
    }

    private boolean coincide(ItemComercial item, String codigoProyecto, String codigo) {
        return codigoProyecto != null && codigo != null
                && item.getCodigoProyecto().equalsIgnoreCase(codigoProyecto.trim())
                && item.getCodigo().equalsIgnoreCase(codigo.trim());
    }

    private boolean perteneceAlProyecto(ItemComercial item, String codigoProyecto) {
        return codigoProyecto == null || codigoProyecto.trim().isEmpty()
                || item.getCodigoProyecto().equalsIgnoreCase(codigoProyecto.trim());
    }

    private boolean contieneTexto(ItemComercial item, String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return true;
        }
        String datos = (item.getCodigo() + " " + item.getNombre() + " " + item.getDetalle()).toLowerCase();
        return datos.contains(texto.trim().toLowerCase());
    }

    public int getCantidadAdicionales() {
        return cantidadAdicionales;
    }

    public int getCantidadPaquetes() {
        return cantidadPaquetes;
    }
}
