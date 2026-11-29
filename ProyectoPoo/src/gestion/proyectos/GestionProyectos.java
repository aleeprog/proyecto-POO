
package gestion.proyectos;

import modelo.proyectos.Proyecto;
import modelo.unidades.UnidadInmobiliaria;
import modelo.unidades.Flat;
import modelo.unidades.Duplex;
import modelo.unidades.Penthouse;

public class GestionProyectos {

    // Arreglos de objetos
    private Proyecto[] proyectos;
    private UnidadInmobiliaria[] unidades;

    private int cantidadProyectos;
    private int cantidadUnidades;

    private IntegridadAsignacionIngenieros integridadAsignacionIngenieros;

    private static final int CAPACIDAD_MAXIMA = 100;

    // Constructor
    public GestionProyectos() {

        proyectos = new Proyecto[CAPACIDAD_MAXIMA];
        unidades = new UnidadInmobiliaria[CAPACIDAD_MAXIMA];

        cantidadProyectos = 0;
        cantidadUnidades = 0;
        integridadAsignacionIngenieros = null;
    }

    // Vincular el control de asignaciones de ingenieros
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

    // Registrar proyecto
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

        if (existeCodigoProyecto(proyecto.getCodigo())) {
            return "Ya existe un proyecto con ese codigo.";
        }

        proyecto.setCodigo(proyecto.getCodigo().trim());
        proyecto.setNombreCondominio(
                proyecto.getNombreCondominio().trim());
        proyecto.setDireccion(proyecto.getDireccion().trim());
        proyecto.setDistrito(proyecto.getDistrito().trim());

        proyectos[cantidadProyectos] = proyecto;
        cantidadProyectos++;

        return "Proyecto registrado correctamente.";
    }

    // Buscar proyecto por codigo
    public Proyecto buscarProyecto(String codigo) {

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

    // Modificar proyecto
    public String modificarProyecto(
            String codigoActual,
            String nuevoCodigo,
            String nuevoNombreCondominio,
            String nuevaDireccion,
            String nuevoDistrito,
            int nuevaCantidadTorres,
            int nuevaCantidadPisos,
            java.time.LocalDate nuevaFechaEntrega) {

        Proyecto proyecto = buscarProyecto(codigoActual);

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

        if (!proyecto.getCodigo().equalsIgnoreCase(
                nuevoCodigo.trim())
                && existeCodigoProyecto(nuevoCodigo)) {

            return "El nuevo codigo ya esta registrado.";
        }

        if (!unidadesDentroDeLimites(
                proyecto, nuevaCantidadTorres, nuevaCantidadPisos)) {

            return "No se puede reducir la cantidad de torres o pisos porque existen unidades fuera de los nuevos limites.";
        }

        String codigoAnterior = proyecto.getCodigo();

        proyecto.setCodigo(nuevoCodigo.trim());
        proyecto.setNombreCondominio(
                nuevoNombreCondominio.trim());
        proyecto.setDireccion(nuevaDireccion.trim());
        proyecto.setDistrito(nuevoDistrito.trim());
        proyecto.setCantidadTorres(nuevaCantidadTorres);
        proyecto.setCantidadPisos(nuevaCantidadPisos);
        proyecto.setFechaEstimadaEntrega(nuevaFechaEntrega);

        if (integridadAsignacionIngenieros != null
                && !codigoAnterior.equals(nuevoCodigo.trim())) {

            integridadAsignacionIngenieros
                    .actualizarCodigoProyectoIngenieros(
                            codigoAnterior,
                            nuevoCodigo.trim());
        }

        return "Proyecto modificado correctamente.";
    }

    // Eliminar proyecto
    public String eliminarProyecto(String codigo) {

        Proyecto proyecto = buscarProyecto(codigo);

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

        int posicion = -1;

        for (int i = 0; i < cantidadProyectos; i++) {

            if (proyectos[i] == proyecto) {
                posicion = i;
                break;
            }
        }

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

    // Listar proyectos
    public Proyecto[] listarProyectos() {

        Proyecto[] lista = new Proyecto[cantidadProyectos];

        for (int i = 0; i < cantidadProyectos; i++) {
            lista[i] = proyectos[i];
        }

        return lista;
    }

    // Validar codigo de proyecto duplicado
    public boolean existeCodigoProyecto(String codigo) {
        return buscarProyecto(codigo) != null;
    }

    // Registrar unidad inmobiliaria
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

        Proyecto proyecto = buscarProyecto(
                unidad.getProyecto().getCodigo());

        if (proyecto == null) {
            return "El proyecto asociado no existe.";
        }

        if (unidad.getTorre() > proyecto.getCantidadTorres()
                || unidad.getPiso() > proyecto.getCantidadPisos()) {

            return "La torre o el piso exceden los limites del proyecto.";
        }

        if (existeCodigoUnidad(
                proyecto.getCodigo(), unidad.getCodigo())) {

            return "Ya existe una unidad con ese codigo en el proyecto.";
        }

        unidad.setProyecto(proyecto);
        unidad.setCodigo(unidad.getCodigo().trim());
        unidad.setVista(unidad.getVista().trim());
        unidad.setEstado(unidad.getEstado().trim());

        unidades[cantidadUnidades] = unidad;
        cantidadUnidades++;

        return "Unidad inmobiliaria registrada correctamente.";
    }

    // Buscar unidad por proyecto y codigo
    public UnidadInmobiliaria buscarUnidad(
            String codigoProyecto,
            String codigoUnidad) {

        if (!textoValido(codigoProyecto)
                || !textoValido(codigoUnidad)) {

            return null;
        }

        for (int i = 0; i < cantidadUnidades; i++) {

            UnidadInmobiliaria unidad = unidades[i];

            if (unidad.getProyecto() != null
                    && unidad.getProyecto().getCodigo() != null
                    && unidad.getCodigo() != null
                    && unidad.getProyecto().getCodigo()
                            .equalsIgnoreCase(codigoProyecto.trim())
                    && unidad.getCodigo().trim()
                            .equalsIgnoreCase(codigoUnidad.trim())) {

                return unidad;
            }
        }

        return null;
    }

    // Modificar datos generales de una unidad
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

        UnidadInmobiliaria unidad = buscarUnidad(
                codigoProyecto, codigoUnidadActual);

        if (unidad == null) {
            return "No se encontro la unidad inmobiliaria.";
        }

        Proyecto proyecto = buscarProyecto(codigoProyecto);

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

        if (!unidad.getCodigo().equalsIgnoreCase(
                nuevoCodigo.trim())
                && existeCodigoUnidad(
                        codigoProyecto, nuevoCodigo)) {

            return "El nuevo codigo ya existe en este proyecto.";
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

    // Modificar recargo de un Flat
    public String modificarRecargoFlat(
            String codigoProyecto,
            String codigoUnidad,
            double nuevoRecargo) {

        UnidadInmobiliaria unidad = buscarUnidad(
                codigoProyecto, codigoUnidad);

        if (unidad == null) {
            return "No se encontro la unidad inmobiliaria.";
        }

        if (!(unidad instanceof Flat)) {
            return "La unidad no es de tipo Flat.";
        }

        if (!Double.isFinite(nuevoRecargo)
                || nuevoRecargo < 0) {

            return "El recargo debe ser un valor valido y no negativo.";
        }

        Flat flat = (Flat) unidad;
        flat.setRecargoPorPiso(nuevoRecargo);

        return "Recargo del Flat modificado correctamente.";
    }

    // Modificar recargos de un Penthouse
    public String modificarRecargosPenthouse(
            String codigoProyecto,
            String codigoUnidad,
            double nuevoRecargoVista,
            double nuevoRecargoAzotea) {

        UnidadInmobiliaria unidad = buscarUnidad(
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

    // Eliminar unidad inmobiliaria
    public String eliminarUnidad(
            String codigoProyecto,
            String codigoUnidad) {

        UnidadInmobiliaria unidad = buscarUnidad(
                codigoProyecto, codigoUnidad);

        if (unidad == null) {
            return "No se encontro la unidad inmobiliaria.";
        }

        int posicion = -1;

        for (int i = 0; i < cantidadUnidades; i++) {

            if (unidades[i] == unidad) {
                posicion = i;
                break;
            }
        }

        if (posicion == -1) {
            return "No se encontro la unidad inmobiliaria.";
        }

        for (int i = posicion; i < cantidadUnidades - 1; i++) {
            unidades[i] = unidades[i + 1];
        }

        unidades[cantidadUnidades - 1] = null;
        cantidadUnidades--;

        return "Unidad inmobiliaria eliminada correctamente.";
    }

    // Listar unidades de un proyecto
    public UnidadInmobiliaria[] listarUnidadesPorProyecto(
            String codigoProyecto) {

        if (!existeCodigoProyecto(codigoProyecto)) {
            return new UnidadInmobiliaria[0];
        }

        int contador = 0;

        for (int i = 0; i < cantidadUnidades; i++) {

            if (unidades[i].getProyecto() != null
                    && unidades[i].getProyecto().getCodigo() != null
                    && unidades[i].getProyecto().getCodigo()
                            .equalsIgnoreCase(codigoProyecto.trim())) {

                contador++;
            }
        }

        UnidadInmobiliaria[] lista =
                new UnidadInmobiliaria[contador];

        int posicion = 0;

        for (int i = 0; i < cantidadUnidades; i++) {

            if (unidades[i].getProyecto() != null
                    && unidades[i].getProyecto().getCodigo() != null
                    && unidades[i].getProyecto().getCodigo()
                            .equalsIgnoreCase(codigoProyecto.trim())) {

                lista[posicion] = unidades[i];
                posicion++;
            }
        }

        return lista;
    }

    // Listar todas las unidades
    public UnidadInmobiliaria[] listarUnidades() {

        UnidadInmobiliaria[] lista =
                new UnidadInmobiliaria[cantidadUnidades];

        for (int i = 0; i < cantidadUnidades; i++) {
            lista[i] = unidades[i];
        }

        return lista;
    }

    // Validar codigo unico de unidad dentro de un proyecto
    public boolean existeCodigoUnidad(
            String codigoProyecto,
            String codigoUnidad) {

        if (!textoValido(codigoProyecto)
                || !textoValido(codigoUnidad)) {

            return false;
        }

        return buscarUnidad(codigoProyecto, codigoUnidad) != null;
    }

    // Validar datos del proyecto
    private boolean datosProyectoValidos(Proyecto proyecto) {

        return textoValido(proyecto.getCodigo())
                && textoValido(proyecto.getNombreCondominio())
                && textoValido(proyecto.getDireccion())
                && textoValido(proyecto.getDistrito())
                && proyecto.getCantidadTorres() > 0
                && proyecto.getCantidadPisos() > 0
                && proyecto.getFechaEstimadaEntrega() != null;
    }

    // Validar datos de una unidad
    private boolean datosUnidadValidos(
            UnidadInmobiliaria unidad) {

        boolean tipoValido = unidad instanceof Flat
                || unidad instanceof Duplex
                || unidad instanceof Penthouse;

        if (!tipoValido) {
            return false;
        }

        if (!textoValido(unidad.getCodigo())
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
                || !Double.isFinite(
                        unidad.getPrecioBasePorMetroCuadrado())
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
                    || !Double.isFinite(
                            penthouse.getRecargoPorAzoteaPrivada())
                    || penthouse.getRecargoPorVista() < 0
                    || penthouse.getRecargoPorAzoteaPrivada() < 0) {

                return false;
            }
        }

        return true;
    }

    // Validar vista
    private boolean vistaValida(String vista) {

        return textoValido(vista)
                && (vista.equalsIgnoreCase(
                        UnidadInmobiliaria.VISTA_EXTERIOR)
                || vista.equalsIgnoreCase(
                        UnidadInmobiliaria.VISTA_INTERIOR));
    }

    // Validar estado
    private boolean estadoValido(String estado) {

        return textoValido(estado)
                && (estado.equalsIgnoreCase(
                        UnidadInmobiliaria.DISPONIBLE)
                || estado.equalsIgnoreCase(
                        UnidadInmobiliaria.SEPARADA)
                || estado.equalsIgnoreCase(
                        UnidadInmobiliaria.VENDIDA)
                || estado.equalsIgnoreCase(
                        UnidadInmobiliaria.ENTREGADA));
    }

    // Verificar que las unidades respeten los nuevos limites del proyecto
    private boolean unidadesDentroDeLimites(
            Proyecto proyecto,
            int nuevaCantidadTorres,
            int nuevaCantidadPisos) {

        for (int i = 0; i < cantidadUnidades; i++) {

            UnidadInmobiliaria unidad = unidades[i];

            if (unidad.getProyecto() == proyecto) {

                if (unidad.getTorre() > nuevaCantidadTorres
                        || unidad.getPiso() > nuevaCantidadPisos) {

                    return false;
                }
            }
        }

        return true;
    }

    // Verificar si un proyecto tiene unidades
    private boolean tieneUnidades(String codigoProyecto) {

        for (int i = 0; i < cantidadUnidades; i++) {

            if (unidades[i].getProyecto() != null
                    && unidades[i].getProyecto().getCodigo() != null
                    && unidades[i].getProyecto().getCodigo()
                            .equalsIgnoreCase(codigoProyecto)) {

                return true;
            }
        }

        return false;
    }

    // Validar texto vacio
    private boolean textoValido(String texto) {

        return texto != null && !texto.trim().isEmpty();
    }

    // Obtener cantidad de proyectos
    public int getCantidadProyectos() {
        return cantidadProyectos;
    }

    // Obtener cantidad de unidades
    public int getCantidadUnidades() {
        return cantidadUnidades;
    }
}
