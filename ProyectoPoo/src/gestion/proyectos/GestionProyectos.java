package gestion.proyectos;

import java.time.LocalDate;
import modelo.proyectos.Proyecto;
import modelo.unidades.UnidadInmobiliaria;
import modelo.unidades.Flat;
import modelo.unidades.Duplex;
import modelo.unidades.Penthouse;

public class GestionProyectos {

    private Proyecto[] proyectos;
    private UnidadInmobiliaria[] unidades;
    private int cantidadProyectos;
    private int cantidadUnidades;

    private IntegridadAsignacionIngenieros integridadAsignacionIngenieros;

    private static final int CAPACIDAD_MAXIMA = 100;

    public GestionProyectos() {
        proyectos = new Proyecto[CAPACIDAD_MAXIMA];
        unidades = new UnidadInmobiliaria[CAPACIDAD_MAXIMA];
        cantidadProyectos = 0;
        cantidadUnidades = 0;
        integridadAsignacionIngenieros = null;
    }

    // Vincula el gestor de empleados para proteger las asignaciones de ingenieros.
    public void vincularIntegridadAsignacionIngenieros(
            IntegridadAsignacionIngenieros integridad) {

        if (integridad == null) {
            return;
        }

        if (integridadAsignacionIngenieros != null
                && integridadAsignacionIngenieros != integridad) {
            throw new IllegalArgumentException(
                    "La gestion de proyectos ya esta vinculada a otra gestion de empleados.");
        }

        integridadAsignacionIngenieros = integridad;
    }

    // Registra una copia del proyecto para no conservar la referencia recibida.
    public String registrarProyecto(Proyecto proyecto) {

        if (proyecto == null) {
            return "El proyecto no es valido.";
        }

        if (!datosProyectoValidos(proyecto)) {
            return "Todos los datos del proyecto deben ser validos.";
        }

        if (cantidadProyectos >= CAPACIDAD_MAXIMA) {
            return "Se alcanzo el limite de proyectos.";
        }

        if (buscarProyectoInterno(proyecto.getCodigo()) != null) {
            return "Ya existe un proyecto con ese codigo.";
        }

        Proyecto copia = copiarProyecto(proyecto);
        normalizarProyecto(copia);

        proyectos[cantidadProyectos] = copia;
        cantidadProyectos++;

        return "Proyecto registrado correctamente.";
    }

    // Devuelve una copia independiente del proyecto.
    public Proyecto buscarProyecto(String codigo) {
        return copiarProyecto(buscarProyectoInterno(codigo));
    }

    // Busca el objeto interno. Solo se utiliza dentro de esta clase.
    private Proyecto buscarProyectoInterno(String codigo) {

        if (!textoValido(codigo)) {
            return null;
        }

        for (int i = 0; i < cantidadProyectos; i++) {
            if (proyectos[i].getCodigo().trim()
                    .equalsIgnoreCase(codigo.trim())) {
                return proyectos[i];
            }
        }

        return null;
    }

    // Modifica directamente el registro interno después de validar todos los datos.
    public String modificarProyecto(
            String codigoActual,
            String nuevoCodigo,
            String nuevoNombreCondominio,
            String nuevaDireccion,
            String nuevoDistrito,
            int nuevaCantidadTorres,
            int nuevaCantidadPisos,
            LocalDate nuevaFechaEntrega) {

        Proyecto proyecto = buscarProyectoInterno(codigoActual);

        if (proyecto == null) {
            return "No se encontro el proyecto.";
        }

        if (!textoValido(nuevoCodigo)
                || !textoValido(nuevoNombreCondominio)
                || !textoValido(nuevaDireccion)
                || !textoValido(nuevoDistrito)
                || nuevaCantidadTorres <= 0
                || nuevaCantidadPisos <= 0
                || nuevaFechaEntrega == null) {
            return "Todos los datos del proyecto deben ser validos.";
        }

        if (!proyecto.getCodigo().equalsIgnoreCase(nuevoCodigo.trim())
                && buscarProyectoInterno(nuevoCodigo) != null) {
            return "El nuevo codigo ya esta registrado.";
        }

        if (!unidadesDentroDeLimites(
                proyecto, nuevaCantidadTorres, nuevaCantidadPisos)) {
            return "No se puede reducir la cantidad de torres o pisos porque existen unidades fuera de los nuevos limites.";
        }

        String codigoAnterior = proyecto.getCodigo();
        String codigoNormalizado = nuevoCodigo.trim();

        proyecto.setCodigo(codigoNormalizado);
        proyecto.setNombreCondominio(nuevoNombreCondominio.trim());
        proyecto.setDireccion(nuevaDireccion.trim());
        proyecto.setDistrito(nuevoDistrito.trim());
        proyecto.setCantidadTorres(nuevaCantidadTorres);
        proyecto.setCantidadPisos(nuevaCantidadPisos);
        proyecto.setFechaEstimadaEntrega(nuevaFechaEntrega);

        if (integridadAsignacionIngenieros != null
                && !codigoAnterior.equals(codigoNormalizado)) {
            integridadAsignacionIngenieros.actualizarCodigoProyectoIngenieros(
                    codigoAnterior, codigoNormalizado);
        }

        return "Proyecto modificado correctamente.";
    }

    // Impide eliminar proyectos que todavía tienen unidades o ingenieros asignados.
    public String eliminarProyecto(String codigo) {

        Proyecto proyecto = buscarProyectoInterno(codigo);

        if (proyecto == null) {
            return "No se encontro el proyecto.";
        }

        if (tieneUnidades(proyecto.getCodigo())) {
            return "No se puede eliminar el proyecto porque tiene unidades registradas.";
        }

        if (integridadAsignacionIngenieros != null
                && integridadAsignacionIngenieros.tieneIngenierosAsignados(
                        proyecto.getCodigo())) {
            return "No se puede eliminar el proyecto porque tiene ingenieros residentes asignados.";
        }

        int posicion = buscarPosicionProyecto(proyecto);
        if (posicion == -1) {
            return "No se encontro el proyecto.";
        }

        for (int i = posicion; i < cantidadProyectos - 1; i++) {
            proyectos[i] = proyectos[i + 1];
        }

        proyectos[cantidadProyectos - 1] = null;
        cantidadProyectos--;

        return "Proyecto eliminado correctamente.";
    }

    // Devuelve una lista con copias independientes.
    public Proyecto[] listarProyectos() {

        Proyecto[] lista = new Proyecto[cantidadProyectos];
        for (int i = 0; i < cantidadProyectos; i++) {
            lista[i] = copiarProyecto(proyectos[i]);
        }
        return lista;
    }

    public boolean existeCodigoProyecto(String codigo) {
        return buscarProyectoInterno(codigo) != null;
    }

    // Registra una copia de la unidad y la vincula al proyecto interno real.
    public String registrarUnidad(UnidadInmobiliaria unidad) {

        if (unidad == null) {
            return "La unidad inmobiliaria no es valida.";
        }

        if (!datosUnidadValidos(unidad)) {
            return "Los datos de la unidad inmobiliaria no son validos.";
        }

        if (cantidadUnidades >= CAPACIDAD_MAXIMA) {
            return "Se alcanzo el limite de unidades inmobiliarias.";
        }

        Proyecto proyecto = buscarProyectoInterno(
                unidad.getProyecto().getCodigo());

        if (proyecto == null) {
            return "El proyecto asociado no existe.";
        }

        if (unidad.getTorre() > proyecto.getCantidadTorres()
                || unidad.getPiso() > proyecto.getCantidadPisos()) {
            return "La torre o el piso exceden los limites del proyecto.";
        }

        if (buscarUnidadInterna(proyecto.getCodigo(), unidad.getCodigo()) != null) {
            return "Ya existe una unidad con ese codigo en el proyecto.";
        }

        UnidadInmobiliaria copia = copiarUnidad(unidad, proyecto);
        copia.setCodigo(copia.getCodigo().trim());
        copia.setVista(copia.getVista().trim());
        copia.setEstado(copia.getEstado().trim());

        unidades[cantidadUnidades] = copia;
        cantidadUnidades++;

        return "Unidad inmobiliaria registrada correctamente.";
    }

    // Devuelve una copia profunda de la unidad y de su proyecto asociado.
    public UnidadInmobiliaria buscarUnidad(
            String codigoProyecto, String codigoUnidad) {

        UnidadInmobiliaria unidad = buscarUnidadInterna(
                codigoProyecto, codigoUnidad);

        if (unidad == null) {
            return null;
        }

        return copiarUnidad(unidad, copiarProyecto(unidad.getProyecto()));
    }

    // Busca la unidad interna. Solo se utiliza dentro de esta clase.
    private UnidadInmobiliaria buscarUnidadInterna(
            String codigoProyecto, String codigoUnidad) {

        if (!textoValido(codigoProyecto) || !textoValido(codigoUnidad)) {
            return null;
        }

        for (int i = 0; i < cantidadUnidades; i++) {
            UnidadInmobiliaria unidad = unidades[i];

            if (unidad.getProyecto() != null
                    && unidad.getProyecto().getCodigo() != null
                    && unidad.getCodigo() != null
                    && unidad.getProyecto().getCodigo().equalsIgnoreCase(
                            codigoProyecto.trim())
                    && unidad.getCodigo().trim().equalsIgnoreCase(
                            codigoUnidad.trim())) {
                return unidad;
            }
        }

        return null;
    }

    // Cambia solo el estado de una unidad. Lo usa el modulo de ventas (RF05, RF06).
    public String cambiarEstadoUnidad(
            String codigoProyecto, String codigoUnidad, String nuevoEstado) {

        UnidadInmobiliaria unidad = buscarUnidadInterna(
                codigoProyecto, codigoUnidad);

        if (unidad == null) {
            return "No se encontro la unidad inmobiliaria.";
        }

        if (!estadoValido(nuevoEstado)) {
            return "El estado de la unidad no es valido.";
        }

        unidad.setEstado(nuevoEstado.trim());

        return "Estado de la unidad actualizado.";
    }

    // Modifica la unidad interna después de validar los nuevos datos.
    public String modificarUnidad(
            String codigoProyecto,
            String codigoUnidadActual,
            String nuevoCodigo,
            int nuevaTorre,
            int nuevoPiso,
            double nuevaAreaTechada,
            double nuevaAreaLibre,
            int nuevosDormitorios,
            String nuevaVista,
            double nuevoPrecioBase,
            String nuevoEstado) {

        UnidadInmobiliaria unidad = buscarUnidadInterna(
                codigoProyecto, codigoUnidadActual);

        if (unidad == null) {
            return "No se encontro la unidad inmobiliaria.";
        }

        Proyecto proyecto = buscarProyectoInterno(codigoProyecto);
        if (proyecto == null) {
            return "No se encontro el proyecto.";
        }

        if (!textoValido(nuevoCodigo)
                || nuevaTorre <= 0
                || nuevaTorre > proyecto.getCantidadTorres()
                || nuevoPiso <= 0
                || nuevoPiso > proyecto.getCantidadPisos()
                || !Double.isFinite(nuevaAreaTechada)
                || nuevaAreaTechada <= 0
                || !Double.isFinite(nuevaAreaLibre)
                || nuevaAreaLibre < 0
                || nuevosDormitorios < 0
                || !vistaValida(nuevaVista)
                || !Double.isFinite(nuevoPrecioBase)
                || nuevoPrecioBase <= 0
                || !estadoValido(nuevoEstado)) {
            return "Los nuevos datos de la unidad no son validos.";
        }

        if (!unidad.getCodigo().equalsIgnoreCase(nuevoCodigo.trim())
                && buscarUnidadInterna(codigoProyecto, nuevoCodigo) != null) {
            return "El nuevo codigo ya existe en este proyecto.";
        }

        // Una unidad separada, vendida o entregada pertenece a una venta:
        // su estado y su codigo solo cambian desde el modulo de ventas (RF06).
        if (!unidad.getEstado().equalsIgnoreCase(UnidadInmobiliaria.DISPONIBLE)) {

            if (!unidad.getEstado().equalsIgnoreCase(nuevoEstado.trim())) {
                return "La unidad esta " + unidad.getEstado()
                        + " por una venta: su estado lo actualiza el modulo de ventas.";
            }

            if (!unidad.getCodigo().equalsIgnoreCase(nuevoCodigo.trim())) {
                return "No se puede cambiar el codigo de una unidad "
                        + unidad.getEstado() + ".";
            }
        }

        unidad.setCodigo(nuevoCodigo.trim());
        unidad.setTorre(nuevaTorre);
        unidad.setPiso(nuevoPiso);
        unidad.setAreaTechada(nuevaAreaTechada);
        unidad.setAreaLibre(nuevaAreaLibre);
        unidad.setNumeroDormitorios(nuevosDormitorios);
        unidad.setVista(nuevaVista.trim());
        unidad.setPrecioBasePorMetroCuadrado(nuevoPrecioBase);
        unidad.setEstado(nuevoEstado.trim());

        return "Unidad inmobiliaria modificada correctamente.";
    }

    public String modificarRecargoFlat(
            String codigoProyecto, String codigoUnidad, double nuevoRecargo) {

        UnidadInmobiliaria unidad = buscarUnidadInterna(
                codigoProyecto, codigoUnidad);

        if (unidad == null) {
            return "No se encontro la unidad inmobiliaria.";
        }
        if (!(unidad instanceof Flat)) {
            return "La unidad no es de tipo Flat.";
        }
        if (!Double.isFinite(nuevoRecargo) || nuevoRecargo < 0) {
            return "El recargo debe ser un valor valido y no negativo.";
        }

        ((Flat) unidad).setRecargoPorPiso(nuevoRecargo);
        return "Recargo del Flat modificado correctamente.";
    }

    public String modificarRecargosPenthouse(
            String codigoProyecto,
            String codigoUnidad,
            double nuevoRecargoVista,
            double nuevoRecargoAzotea) {

        UnidadInmobiliaria unidad = buscarUnidadInterna(
                codigoProyecto, codigoUnidad);

        if (unidad == null) {
            return "No se encontro la unidad inmobiliaria.";
        }
        if (!(unidad instanceof Penthouse)) {
            return "La unidad no es de tipo Penthouse.";
        }
        if (!Double.isFinite(nuevoRecargoVista)
                || !Double.isFinite(nuevoRecargoAzotea)
                || nuevoRecargoVista < 0
                || nuevoRecargoAzotea < 0) {
            return "Los recargos deben ser valores validos y no negativos.";
        }

        Penthouse penthouse = (Penthouse) unidad;
        penthouse.setRecargoPorVista(nuevoRecargoVista);
        penthouse.setRecargoPorAzoteaPrivada(nuevoRecargoAzotea);

        return "Recargos del Penthouse modificados correctamente.";
    }

    // Actualiza el precio base y los recargos de una unidad en una sola operacion.
    public String modificarPreciosUnidad(
            String codigoProyecto,
            String codigoUnidad,
            double nuevoPrecioBase,
            double nuevoRecargoFlat,
            double nuevoRecargoVista,
            double nuevoRecargoAzotea) {

        UnidadInmobiliaria unidad = buscarUnidadInterna(
                codigoProyecto, codigoUnidad);

        if (unidad == null) {
            return "No se encontro la unidad inmobiliaria.";
        }

        if (!Double.isFinite(nuevoPrecioBase)
                || nuevoPrecioBase <= 0
                || !Double.isFinite(nuevoRecargoFlat)
                || !Double.isFinite(nuevoRecargoVista)
                || !Double.isFinite(nuevoRecargoAzotea)
                || nuevoRecargoFlat < 0
                || nuevoRecargoVista < 0
                || nuevoRecargoAzotea < 0) {
            return "Los precios y recargos deben ser valores validos y no negativos.";
        }

        if (unidad instanceof Flat
                && (nuevoRecargoVista != 0 || nuevoRecargoAzotea != 0)) {
            return "El Flat solo admite recargo por piso.";
        }

        if (unidad instanceof Penthouse && nuevoRecargoFlat != 0) {
            return "El Penthouse no admite recargo por piso.";
        }

        if (unidad instanceof Duplex
                && (nuevoRecargoFlat != 0
                || nuevoRecargoVista != 0
                || nuevoRecargoAzotea != 0)) {
            return "El Duplex no admite recargos adicionales.";
        }

        unidad.setPrecioBasePorMetroCuadrado(nuevoPrecioBase);

        if (unidad instanceof Flat) {
            ((Flat) unidad).setRecargoPorPiso(nuevoRecargoFlat);
        }

        if (unidad instanceof Penthouse) {
            Penthouse penthouse = (Penthouse) unidad;
            penthouse.setRecargoPorVista(nuevoRecargoVista);
            penthouse.setRecargoPorAzoteaPrivada(nuevoRecargoAzotea);
        }

        return "Precios y recargos actualizados correctamente.";
    }

    public String eliminarUnidad(String codigoProyecto, String codigoUnidad) {

        UnidadInmobiliaria unidad = buscarUnidadInterna(
                codigoProyecto, codigoUnidad);

        if (unidad == null) {
            return "No se encontro la unidad inmobiliaria.";
        }

        int posicion = buscarPosicionUnidad(unidad);
        if (posicion == -1) {
            return "No se encontro la unidad inmobiliaria.";
        }

        // No se elimina una unidad que ya tiene una venta (RF06)
        if (!unidad.getEstado().equalsIgnoreCase(UnidadInmobiliaria.DISPONIBLE)) {
            return "No se puede eliminar la unidad porque esta "
                    + unidad.getEstado() + ".";
        }

        for (int i = posicion; i < cantidadUnidades - 1; i++) {
            unidades[i] = unidades[i + 1];
        }

        unidades[cantidadUnidades - 1] = null;
        cantidadUnidades--;

        return "Unidad inmobiliaria eliminada correctamente.";
    }

    // Devuelve copias profundas de las unidades asociadas al proyecto indicado.
    public UnidadInmobiliaria[] listarUnidadesPorProyecto(String codigoProyecto) {

        if (buscarProyectoInterno(codigoProyecto) == null) {
            return new UnidadInmobiliaria[0];
        }

        int contador = 0;
        for (int i = 0; i < cantidadUnidades; i++) {
            if (perteneceAlProyecto(unidades[i], codigoProyecto)) {
                contador++;
            }
        }

        UnidadInmobiliaria[] lista = new UnidadInmobiliaria[contador];
        int posicion = 0;

        for (int i = 0; i < cantidadUnidades; i++) {
            if (perteneceAlProyecto(unidades[i], codigoProyecto)) {
                lista[posicion] = copiarUnidad(
                        unidades[i], copiarProyecto(unidades[i].getProyecto()));
                posicion++;
            }
        }

        return lista;
    }

    // Devuelve copias profundas de todas las unidades.
    public UnidadInmobiliaria[] listarUnidades() {

        UnidadInmobiliaria[] lista =
                new UnidadInmobiliaria[cantidadUnidades];

        for (int i = 0; i < cantidadUnidades; i++) {
            lista[i] = copiarUnidad(
                    unidades[i], copiarProyecto(unidades[i].getProyecto()));
        }

        return lista;
    }

    public boolean existeCodigoUnidad(
            String codigoProyecto, String codigoUnidad) {
        return buscarUnidadInterna(codigoProyecto, codigoUnidad) != null;
    }

    private boolean datosProyectoValidos(Proyecto proyecto) {
        return textoValido(proyecto.getCodigo())
                && textoValido(proyecto.getNombreCondominio())
                && textoValido(proyecto.getDireccion())
                && textoValido(proyecto.getDistrito())
                && proyecto.getCantidadTorres() > 0
                && proyecto.getCantidadPisos() > 0
                && proyecto.getFechaEstimadaEntrega() != null;
    }

    private boolean datosUnidadValidos(UnidadInmobiliaria unidad) {

        boolean tipoValido = unidad instanceof Flat
                || unidad instanceof Duplex
                || unidad instanceof Penthouse;

        if (!tipoValido
                || !textoValido(unidad.getCodigo())
                || unidad.getProyecto() == null
                || !textoValido(unidad.getProyecto().getCodigo())
                || unidad.getTorre() <= 0
                || unidad.getPiso() <= 0
                || !Double.isFinite(unidad.getAreaTechada())
                || unidad.getAreaTechada() <= 0
                || !Double.isFinite(unidad.getAreaLibre())
                || unidad.getAreaLibre() < 0
                || unidad.getNumeroDormitorios() < 0
                || !vistaValida(unidad.getVista())
                || !Double.isFinite(unidad.getPrecioBasePorMetroCuadrado())
                || unidad.getPrecioBasePorMetroCuadrado() <= 0
                || !estadoValido(unidad.getEstado())
                || !textoValido(unidad.getTipo())) {
            return false;
        }

        if (unidad instanceof Flat) {
            Flat flat = (Flat) unidad;
            if (!Double.isFinite(flat.getRecargoPorPiso())
                    || flat.getRecargoPorPiso() < 0) {
                return false;
            }
        }

        if (unidad instanceof Penthouse) {
            Penthouse penthouse = (Penthouse) unidad;
            if (!Double.isFinite(penthouse.getRecargoPorVista())
                    || !Double.isFinite(penthouse.getRecargoPorAzoteaPrivada())
                    || penthouse.getRecargoPorVista() < 0
                    || penthouse.getRecargoPorAzoteaPrivada() < 0) {
                return false;
            }
        }

        return true;
    }

    private boolean vistaValida(String vista) {
        return textoValido(vista)
                && (vista.equalsIgnoreCase(UnidadInmobiliaria.VISTA_EXTERIOR)
                || vista.equalsIgnoreCase(UnidadInmobiliaria.VISTA_INTERIOR));
    }

    private boolean estadoValido(String estado) {
        return textoValido(estado)
                && (estado.equalsIgnoreCase(UnidadInmobiliaria.DISPONIBLE)
                || estado.equalsIgnoreCase(UnidadInmobiliaria.SEPARADA)
                || estado.equalsIgnoreCase(UnidadInmobiliaria.VENDIDA)
                || estado.equalsIgnoreCase(UnidadInmobiliaria.ENTREGADA));
    }

    private boolean unidadesDentroDeLimites(
            Proyecto proyecto, int nuevaCantidadTorres, int nuevaCantidadPisos) {

        for (int i = 0; i < cantidadUnidades; i++) {
            UnidadInmobiliaria unidad = unidades[i];
            if (unidad.getProyecto() == proyecto
                    && (unidad.getTorre() > nuevaCantidadTorres
                    || unidad.getPiso() > nuevaCantidadPisos)) {
                return false;
            }
        }
        return true;
    }

    private boolean tieneUnidades(String codigoProyecto) {
        for (int i = 0; i < cantidadUnidades; i++) {
            if (perteneceAlProyecto(unidades[i], codigoProyecto)) {
                return true;
            }
        }
        return false;
    }

    private boolean perteneceAlProyecto(
            UnidadInmobiliaria unidad, String codigoProyecto) {
        return unidad != null
                && unidad.getProyecto() != null
                && textoValido(unidad.getProyecto().getCodigo())
                && textoValido(codigoProyecto)
                && unidad.getProyecto().getCodigo().equalsIgnoreCase(
                        codigoProyecto.trim());
    }

    private int buscarPosicionProyecto(Proyecto proyecto) {
        for (int i = 0; i < cantidadProyectos; i++) {
            if (proyectos[i] == proyecto) {
                return i;
            }
        }
        return -1;
    }

    private int buscarPosicionUnidad(UnidadInmobiliaria unidad) {
        for (int i = 0; i < cantidadUnidades; i++) {
            if (unidades[i] == unidad) {
                return i;
            }
        }
        return -1;
    }

    private Proyecto copiarProyecto(Proyecto original) {
        if (original == null) {
            return null;
        }
        return new Proyecto(
                original.getCodigo(),
                original.getNombreCondominio(),
                original.getDireccion(),
                original.getDistrito(),
                original.getCantidadTorres(),
                original.getCantidadPisos(),
                original.getFechaEstimadaEntrega());
    }

    // proyectoDestino permite conservar la referencia interna al registrar una unidad.
    private UnidadInmobiliaria copiarUnidad(
            UnidadInmobiliaria original, Proyecto proyectoDestino) {

        if (original == null) {
            return null;
        }

        if (original instanceof Flat) {
            Flat flat = (Flat) original;
            return new Flat(
                    flat.getCodigo(), proyectoDestino,
                    flat.getTorre(), flat.getPiso(),
                    flat.getAreaTechada(), flat.getAreaLibre(),
                    flat.getNumeroDormitorios(), flat.getVista(),
                    flat.getPrecioBasePorMetroCuadrado(), flat.getEstado(),
                    flat.getRecargoPorPiso());
        }

        if (original instanceof Duplex) {
            return new Duplex(
                    original.getCodigo(), proyectoDestino,
                    original.getTorre(), original.getPiso(),
                    original.getAreaTechada(), original.getAreaLibre(),
                    original.getNumeroDormitorios(), original.getVista(),
                    original.getPrecioBasePorMetroCuadrado(), original.getEstado());
        }

        if (original instanceof Penthouse) {
            Penthouse penthouse = (Penthouse) original;
            return new Penthouse(
                    penthouse.getCodigo(), proyectoDestino,
                    penthouse.getTorre(), penthouse.getPiso(),
                    penthouse.getAreaTechada(), penthouse.getAreaLibre(),
                    penthouse.getNumeroDormitorios(), penthouse.getVista(),
                    penthouse.getPrecioBasePorMetroCuadrado(), penthouse.getEstado(),
                    penthouse.getRecargoPorVista(),
                    penthouse.getRecargoPorAzoteaPrivada());
        }

        return null;
    }

    private void normalizarProyecto(Proyecto proyecto) {
        proyecto.setCodigo(proyecto.getCodigo().trim());
        proyecto.setNombreCondominio(proyecto.getNombreCondominio().trim());
        proyecto.setDireccion(proyecto.getDireccion().trim());
        proyecto.setDistrito(proyecto.getDistrito().trim());
    }

    private boolean textoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public int getCantidadProyectos() {
        return cantidadProyectos;
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }
}
