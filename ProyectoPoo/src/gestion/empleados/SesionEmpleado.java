package gestion.empleados;

import gestion.proyectos.GestionProyectos;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.Empleado;
import modelo.empleados.IngenieroResidente;
import modelo.proyectos.Proyecto;
import modelo.unidades.Duplex;
import modelo.unidades.Flat;
import modelo.unidades.Penthouse;
import modelo.unidades.UnidadInmobiliaria;

public class SesionEmpleado {

    private AutenticacionEmpleados autenticacion;
    private ControlAcceso controlAcceso;
    private GestionEmpleados gestionEmpleados;
    private GestionProyectos gestionProyectos;
    private Empleado empleadoActual;

    // Constructor compatible con la gestion de empleados
    public SesionEmpleado(GestionEmpleados gestionEmpleados) {
        this(
                gestionEmpleados,
                gestionEmpleados != null
                        ? gestionEmpleados.getGestionProyectos()
                        : null);
    }

    // Constructor con gestion de empleados y proyectos
    public SesionEmpleado(
            GestionEmpleados gestionEmpleados,
            GestionProyectos gestionProyectos) {

        this.gestionEmpleados = gestionEmpleados;
        this.gestionProyectos = gestionProyectos;

        if (this.gestionEmpleados != null
                && this.gestionProyectos != null) {

            this.gestionEmpleados.vincularGestionProyectos(
                    this.gestionProyectos);
        }

        autenticacion =
                new AutenticacionEmpleados(gestionEmpleados);

        controlAcceso = new ControlAcceso();
        empleadoActual = null;
    }

    // Iniciar sesion
    public String iniciarSesion(
            String usuario, String contrasena) {

        Empleado empleado =
                autenticacion.autenticar(usuario, contrasena);

        if (empleado == null) {
            empleadoActual = null;
            return "Acceso denegado. Usuario o contrasena incorrectos.";
        }

        empleadoActual = empleado;

        return "Inicio de sesion exitoso.";
    }

    // Cerrar sesion
    public void cerrarSesion() {
        empleadoActual = null;
    }

    // Obtener una copia del empleado autenticado sin exponer su contrasena
    public Empleado getEmpleadoActual() {
        return copiarEmpleado(empleadoActual, false);
    }

    // Verificar si existe una sesion activa
    public boolean estaAutenticado() {
        return empleadoActual != null;
    }

    // Verificar permiso para gestionar empleados
    public boolean puedeGestionarEmpleados() {
        return estaAutenticado()
                && controlAcceso.puedeGestionarEmpleados(
                        empleadoActual);
    }

    // Modificar rol de un empleado
    public String modificarRolEmpleado(
            String dni,
            String nuevoRol,
            String nuevoNumeroCIP,
            String nuevoCodigoProyecto) {

        if (!puedeGestionarEmpleados()) {
            return "Acceso denegado. Solo el administrador puede modificar roles.";
        }

        if (gestionEmpleados == null) {
            return "La gestion de empleados no esta disponible.";
        }

        boolean modificaCuentaActual = mismoDni(
                empleadoActual.getDni(), dni);

        Empleado empleado = gestionEmpleados.buscarEmpleado(dni);
        if (empleado == null) {
            return "No se encontro el empleado.";
        }

        String resultado =
                gestionEmpleados.modificarRolEmpleado(
                        dni,
                        nuevoRol,
                        nuevoNumeroCIP,
                        nuevoCodigoProyecto);

        // Las consultas del gestor ahora devuelven copias; por eso la
        // identidad de objeto no sirve para detectar la cuenta de la sesion.
        if (resultado.equals(
                "Rol del empleado modificado correctamente.")
                && modificaCuentaActual) {
            empleadoActual = gestionEmpleados.buscarEmpleado(dni);
        }

        return resultado;
    }

    // Registrar empleado usando una copia para evitar referencias externas
    public String registrarEmpleado(Empleado empleado) {

        if (!puedeGestionarEmpleados()) {
            return "Acceso denegado. Solo el administrador puede gestionar empleados.";
        }

        if (gestionEmpleados == null) {
            return "La gestion de empleados no esta disponible.";
        }

        return gestionEmpleados.registrarEmpleado(
                copiarEmpleado(empleado, true));
    }

    // Modificar empleado
    public String modificarEmpleado(
            String dniActual,
            String nuevoDni,
            String nuevosNombres,
            String nuevosApellidos,
            String nuevoUsuario,
            String nuevaContrasena) {

        if (!puedeGestionarEmpleados()) {
            return "Acceso denegado. Solo el administrador puede gestionar empleados.";
        }

        if (gestionEmpleados == null) {
            return "La gestion de empleados no esta disponible.";
        }

        boolean modificaCuentaActual = mismoDni(
                empleadoActual.getDni(), dniActual);

        String resultado = gestionEmpleados.modificarEmpleado(
                dniActual,
                nuevoDni,
                nuevosNombres,
                nuevosApellidos,
                nuevoUsuario,
                nuevaContrasena);

        if (resultado.equals("Empleado modificado correctamente.")
                && modificaCuentaActual) {
            empleadoActual = gestionEmpleados.buscarEmpleado(nuevoDni);
        }

        return resultado;
    }

    // Modificar datos del ingeniero
    public String modificarDatosIngeniero(
            String dni,
            String nuevoNumeroCIP,
            String nuevoCodigoProyecto) {

        if (!puedeGestionarEmpleados()) {
            return "Acceso denegado. Solo el administrador puede gestionar empleados.";
        }

        if (gestionEmpleados == null) {
            return "La gestion de empleados no esta disponible.";
        }

        return gestionEmpleados.modificarDatosIngeniero(
                dni,
                nuevoNumeroCIP,
                nuevoCodigoProyecto);
    }

    // Eliminar empleado
    public String eliminarEmpleado(String dni) {

        if (!puedeGestionarEmpleados()) {
            return "Acceso denegado. Solo el administrador puede gestionar empleados.";
        }

        if (gestionEmpleados == null) {
            return "La gestion de empleados no esta disponible.";
        }

        boolean eliminaCuentaActual = mismoDni(
                empleadoActual.getDni(), dni);

        String resultado = gestionEmpleados.eliminarEmpleado(dni);

        if (resultado.equals("Empleado eliminado correctamente.")
                && eliminaCuentaActual) {
            cerrarSesion();
        }

        return resultado;
    }

    // Buscar empleado y devolver una copia sin contrasena
    public Empleado buscarEmpleado(String dni) {

        if (!puedeGestionarEmpleados() || gestionEmpleados == null) {
            return null;
        }

        return copiarEmpleado(
                gestionEmpleados.buscarEmpleado(dni), false);
    }

    // Listar empleados mediante copias sin contrasenas
    public Empleado[] listarEmpleados() {

        if (!puedeGestionarEmpleados() || gestionEmpleados == null) {
            return new Empleado[0];
        }

        return copiarEmpleados(
                gestionEmpleados.listarEmpleados());
    }

    // Verificar permiso para modificar proyectos
    public boolean puedeModificarProyectos() {
        return estaAutenticado()
                && controlAcceso.puedeModificarProyectos(
                        empleadoActual);
    }

    // Verificar permiso para modificar unidades
    public boolean puedeModificarUnidades() {
        return estaAutenticado()
                && controlAcceso.puedeModificarUnidades(
                        empleadoActual);
    }

    // Verificar permiso para modificar precios
    public boolean puedeModificarPrecios() {
        return estaAutenticado()
                && controlAcceso.puedeModificarPrecios(
                        empleadoActual);
    }

    // Validar acceso a proyectos
    private String validarAccesoProyectos() {

        if (!estaAutenticado()) {
            return "Acceso denegado. Debe iniciar sesion.";
        }

        if (!puedeModificarProyectos()) {
            return "Acceso denegado. Solo el administrador puede gestionar proyectos.";
        }

        if (gestionProyectos == null) {
            return "La gestion de proyectos no esta disponible.";
        }

        return null;
    }

    // Validar acceso a unidades y precios
    private String validarAccesoUnidades() {

        if (!estaAutenticado()) {
            return "Acceso denegado. Debe iniciar sesion.";
        }

        if (!puedeModificarUnidades()) {
            return "Acceso denegado. Solo el administrador puede gestionar unidades.";
        }

        if (!puedeModificarPrecios()) {
            return "Acceso denegado. No tiene permiso para modificar precios.";
        }

        if (gestionProyectos == null) {
            return "La gestion de proyectos no esta disponible.";
        }

        return null;
    }

    // Registrar proyecto usando una copia para evitar referencias externas
    public String registrarProyecto(Proyecto proyecto) {

        String error = validarAccesoProyectos();

        if (error != null) {
            return error;
        }

        return gestionProyectos.registrarProyecto(
                copiarProyecto(proyecto));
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

        String error = validarAccesoProyectos();

        if (error != null) {
            return error;
        }

        return gestionProyectos.modificarProyecto(
                codigoActual,
                nuevoCodigo,
                nuevoNombreCondominio,
                nuevaDireccion,
                nuevoDistrito,
                nuevaCantidadTorres,
                nuevaCantidadPisos,
                nuevaFechaEntrega);
    }

    // Eliminar proyecto
    public String eliminarProyecto(String codigo) {

        String error = validarAccesoProyectos();

        if (error != null) {
            return error;
        }

        return gestionProyectos.eliminarProyecto(codigo);
    }

    // Registrar unidad usando una copia para evitar referencias externas
    public String registrarUnidad(UnidadInmobiliaria unidad) {

        String error = validarAccesoUnidades();

        if (error != null) {
            return error;
        }

        return gestionProyectos.registrarUnidad(
                copiarUnidad(unidad));
    }

    // Modificar unidad inmobiliaria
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

        String error = validarAccesoUnidades();

        if (error != null) {
            return error;
        }

        return gestionProyectos.modificarUnidad(
                codigoProyecto,
                codigoUnidadActual,
                nuevoCodigo,
                nuevaTorre,
                nuevoPiso,
                nuevaAreaTechada,
                nuevaAreaLibre,
                nuevosDormitorios,
                nuevaVista,
                nuevoPrecioBase,
                nuevoEstado);
    }

    // Modificar recargo de Flat
    public String modificarRecargoFlat(
            String codigoProyecto,
            String codigoUnidad,
            double nuevoRecargo) {

        String error = validarAccesoUnidades();

        if (error != null) {
            return error;
        }

        return gestionProyectos.modificarRecargoFlat(
                codigoProyecto,
                codigoUnidad,
                nuevoRecargo);
    }

    // Modificar recargos de Penthouse
    public String modificarRecargosPenthouse(
            String codigoProyecto,
            String codigoUnidad,
            double nuevoRecargoVista,
            double nuevoRecargoAzotea) {

        String error = validarAccesoUnidades();

        if (error != null) {
            return error;
        }

        return gestionProyectos.modificarRecargosPenthouse(
                codigoProyecto,
                codigoUnidad,
                nuevoRecargoVista,
                nuevoRecargoAzotea);
    }

    // Modificar el precio base y los recargos sin alterar los datos de la unidad
    public String modificarPreciosUnidad(
            String codigoProyecto,
            String codigoUnidad,
            double nuevoPrecioBase,
            double nuevoRecargoFlat,
            double nuevoRecargoVista,
            double nuevoRecargoAzotea) {

        String error = validarAccesoUnidades();

        if (error != null) {
            return error;
        }

        return gestionProyectos.modificarPreciosUnidad(
                codigoProyecto,
                codigoUnidad,
                nuevoPrecioBase,
                nuevoRecargoFlat,
                nuevoRecargoVista,
                nuevoRecargoAzotea);
    }

    // Eliminar unidad inmobiliaria
    public String eliminarUnidad(
            String codigoProyecto,
            String codigoUnidad) {

        String error = validarAccesoUnidades();

        if (error != null) {
            return error;
        }

        return gestionProyectos.eliminarUnidad(
                codigoProyecto,
                codigoUnidad);
    }

    // Buscar proyecto y devolver una copia independiente
    public Proyecto buscarProyecto(String codigo) {

        if (!estaAutenticado() || gestionProyectos == null) {
            return null;
        }

        return copiarProyecto(
                gestionProyectos.buscarProyecto(codigo));
    }

    // Listar proyectos mediante copias independientes
    public Proyecto[] listarProyectos() {

        if (!estaAutenticado() || gestionProyectos == null) {
            return new Proyecto[0];
        }

        return copiarProyectos(
                gestionProyectos.listarProyectos());
    }

    // Buscar unidad y devolver una copia independiente
    public UnidadInmobiliaria buscarUnidad(
            String codigoProyecto,
            String codigoUnidad) {

        if (!estaAutenticado() || gestionProyectos == null) {
            return null;
        }

        return copiarUnidad(
                gestionProyectos.buscarUnidad(
                        codigoProyecto,
                        codigoUnidad));
    }

    // Listar unidades de un proyecto mediante copias independientes
    public UnidadInmobiliaria[] listarUnidadesPorProyecto(
            String codigoProyecto) {

        if (!estaAutenticado() || gestionProyectos == null) {
            return new UnidadInmobiliaria[0];
        }

        return copiarUnidades(
                gestionProyectos.listarUnidadesPorProyecto(
                        codigoProyecto));
    }

    // Listar todas las unidades mediante copias independientes
    public UnidadInmobiliaria[] listarUnidades() {

        if (!estaAutenticado() || gestionProyectos == null) {
            return new UnidadInmobiliaria[0];
        }

        return copiarUnidades(
                gestionProyectos.listarUnidades());
    }

    // Actualizar el estado de una unidad por una venta (separada, vendida, etc.)
    public String cambiarEstadoUnidadPorVenta(
            String codigoProyecto,
            String codigoUnidad,
            String nuevoEstado) {

        if (gestionProyectos == null) {
            return "No hay gestion de proyectos.";
        }

        if (!puedeGestionarVentas()
                && !puedeGestionarPagos()
                && !puedeRegistrarEntregaUnidades()) {
            return "Acceso denegado. Su rol no puede cambiar el estado de unidades.";
        }

        return gestionProyectos.cambiarEstadoUnidad(
                codigoProyecto, codigoUnidad, nuevoEstado);
    }

    // Verificar permiso para gestionar adicionales
    public boolean puedeGestionarAdicionales() {
        return estaAutenticado()
                && controlAcceso.puedeGestionarAdicionales(
                        empleadoActual);
    }

    // Verificar permiso para gestionar clientes
    public boolean puedeGestionarClientes() {
        return estaAutenticado()
                && controlAcceso.puedeGestionarClientes(
                        empleadoActual);
    }

    // Verificar permiso para gestionar ventas
    public boolean puedeGestionarVentas() {
        return estaAutenticado()
                && controlAcceso.puedeGestionarVentas(
                        empleadoActual);
    }

    // Verificar permiso para gestionar pagos
    public boolean puedeGestionarPagos() {
        return estaAutenticado()
                && controlAcceso.puedeGestionarPagos(
                        empleadoActual);
    }

    // Verificar permiso para registrar avance de obra
    public boolean puedeRegistrarAvanceObra() {
        return estaAutenticado()
                && controlAcceso.puedeRegistrarAvanceObra(
                        empleadoActual);
    }

    // Verificar permiso para registrar entrega de unidades
    public boolean puedeRegistrarEntregaUnidades() {
        return estaAutenticado()
                && controlAcceso.puedeRegistrarEntregaUnidades(
                        empleadoActual);
    }

    // Verificar permiso para registrar observaciones de postventa
    public boolean puedeRegistrarObservacionesPostventa() {
        return estaAutenticado()
                && controlAcceso.puedeRegistrarObservacionesPostventa(
                        empleadoActual);
    }

    // Compara identificadores sin depender de la identidad de los objetos.
    private boolean mismoDni(String dniA, String dniB) {
        return dniA != null && dniB != null
                && dniA.trim().equals(dniB.trim());
    }

    // Crear copia de un empleado
    private Empleado copiarEmpleado(
            Empleado empleado, boolean incluirContrasena) {

        if (empleado == null) {
            return null;
        }

        String contrasena = incluirContrasena
                ? empleado.getContrasena() : null;

        if (empleado instanceof Administrador) {
            return new Administrador(
                    empleado.getDni(),
                    empleado.getNombres(),
                    empleado.getApellidos(),
                    empleado.getUsuario(),
                    contrasena);
        }

        if (empleado instanceof AsesorInmobiliario) {
            return new AsesorInmobiliario(
                    empleado.getDni(),
                    empleado.getNombres(),
                    empleado.getApellidos(),
                    empleado.getUsuario(),
                    contrasena);
        }

        if (empleado instanceof IngenieroResidente) {

            IngenieroResidente ingeniero =
                    (IngenieroResidente) empleado;

            return new IngenieroResidente(
                    empleado.getDni(),
                    empleado.getNombres(),
                    empleado.getApellidos(),
                    empleado.getUsuario(),
                    contrasena,
                    ingeniero.getNumeroCIP(),
                    ingeniero.getCodigoProyectoCargo());
        }

        return null;
    }

    // Crear copia de un proyecto
    private Proyecto copiarProyecto(Proyecto proyecto) {

        if (proyecto == null) {
            return null;
        }

        return new Proyecto(
                proyecto.getCodigo(),
                proyecto.getNombreCondominio(),
                proyecto.getDireccion(),
                proyecto.getDistrito(),
                proyecto.getCantidadTorres(),
                proyecto.getCantidadPisos(),
                proyecto.getFechaEstimadaEntrega());
    }

    // Crear copia de una unidad inmobiliaria
    private UnidadInmobiliaria copiarUnidad(
            UnidadInmobiliaria unidad) {

        if (unidad == null) {
            return null;
        }

        Proyecto proyecto = copiarProyecto(
                unidad.getProyecto());

        if (unidad instanceof Flat) {

            Flat flat = (Flat) unidad;

            return new Flat(
                    flat.getCodigo(),
                    proyecto,
                    flat.getTorre(),
                    flat.getPiso(),
                    flat.getAreaTechada(),
                    flat.getAreaLibre(),
                    flat.getNumeroDormitorios(),
                    flat.getVista(),
                    flat.getPrecioBasePorMetroCuadrado(),
                    flat.getEstado(),
                    flat.getRecargoPorPiso());
        }

        if (unidad instanceof Duplex) {

            return new Duplex(
                    unidad.getCodigo(),
                    proyecto,
                    unidad.getTorre(),
                    unidad.getPiso(),
                    unidad.getAreaTechada(),
                    unidad.getAreaLibre(),
                    unidad.getNumeroDormitorios(),
                    unidad.getVista(),
                    unidad.getPrecioBasePorMetroCuadrado(),
                    unidad.getEstado());
        }

        if (unidad instanceof Penthouse) {

            Penthouse penthouse = (Penthouse) unidad;

            return new Penthouse(
                    penthouse.getCodigo(),
                    proyecto,
                    penthouse.getTorre(),
                    penthouse.getPiso(),
                    penthouse.getAreaTechada(),
                    penthouse.getAreaLibre(),
                    penthouse.getNumeroDormitorios(),
                    penthouse.getVista(),
                    penthouse.getPrecioBasePorMetroCuadrado(),
                    penthouse.getEstado(),
                    penthouse.getRecargoPorVista(),
                    penthouse.getRecargoPorAzoteaPrivada());
        }

        return null;
    }

    // Copiar una lista de empleados
    private Empleado[] copiarEmpleados(Empleado[] originales) {

        Empleado[] copias = new Empleado[originales.length];

        for (int i = 0; i < originales.length; i++) {
            copias[i] = copiarEmpleado(originales[i], false);
        }

        return copias;
    }

    // Copiar una lista de proyectos
    private Proyecto[] copiarProyectos(Proyecto[] originales) {

        Proyecto[] copias = new Proyecto[originales.length];

        for (int i = 0; i < originales.length; i++) {
            copias[i] = copiarProyecto(originales[i]);
        }

        return copias;
    }

    // Copiar una lista de unidades
    private UnidadInmobiliaria[] copiarUnidades(
            UnidadInmobiliaria[] originales) {

        UnidadInmobiliaria[] copias =
                new UnidadInmobiliaria[originales.length];

        for (int i = 0; i < originales.length; i++) {
            copias[i] = copiarUnidad(originales[i]);
        }

        return copias;
    }
}
