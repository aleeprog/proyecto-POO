
package gestion.empleados;

import gestion.proyectos.GestionProyectos;
import modelo.empleados.Empleado;
import modelo.proyectos.Proyecto;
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

    // Obtener empleado autenticado
    public Empleado getEmpleadoActual() {
        return empleadoActual;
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

        if (resultado.equals(
                "Rol del empleado modificado correctamente.")
                && empleadoActual == empleado) {

            empleadoActual = gestionEmpleados.buscarEmpleado(dni);
        }

        return resultado;
    }

    // Registrar empleado
    public String registrarEmpleado(Empleado empleado) {

        if (!puedeGestionarEmpleados()) {
            return "Acceso denegado. Solo el administrador puede gestionar empleados.";
        }

        return gestionEmpleados.registrarEmpleado(empleado);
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

        return gestionEmpleados.modificarEmpleado(
                dniActual,
                nuevoDni,
                nuevosNombres,
                nuevosApellidos,
                nuevoUsuario,
                nuevaContrasena);
    }

    // Modificar datos del ingeniero
    public String modificarDatosIngeniero(
            String dni,
            String nuevoNumeroCIP,
            String nuevoCodigoProyecto) {

        if (!puedeGestionarEmpleados()) {
            return "Acceso denegado. Solo el administrador puede gestionar empleados.";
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

        Empleado empleadoAEliminar =
                gestionEmpleados.buscarEmpleado(dni);

        String resultado =
                gestionEmpleados.eliminarEmpleado(dni);

        if (resultado.equals(
                "Empleado eliminado correctamente.")
                && empleadoActual == empleadoAEliminar) {

            cerrarSesion();
        }

        return resultado;
    }

    // Buscar empleado
    public Empleado buscarEmpleado(String dni) {

        if (!puedeGestionarEmpleados()) {
            return null;
        }

        return gestionEmpleados.buscarEmpleado(dni);
    }

    // Listar empleados
    public Empleado[] listarEmpleados() {

        if (!puedeGestionarEmpleados()) {
            return new Empleado[0];
        }

        return gestionEmpleados.listarEmpleados();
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

    // Registrar proyecto
    public String registrarProyecto(Proyecto proyecto) {

        String error = validarAccesoProyectos();

        if (error != null) {
            return error;
        }

        return gestionProyectos.registrarProyecto(proyecto);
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

    // Registrar unidad inmobiliaria
    public String registrarUnidad(UnidadInmobiliaria unidad) {

        String error = validarAccesoUnidades();

        if (error != null) {
            return error;
        }

        return gestionProyectos.registrarUnidad(unidad);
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

    // Buscar proyecto
    public Proyecto buscarProyecto(String codigo) {

        if (!estaAutenticado() || gestionProyectos == null) {
            return null;
        }

        return gestionProyectos.buscarProyecto(codigo);
    }

    // Listar proyectos
    public Proyecto[] listarProyectos() {

        if (!estaAutenticado() || gestionProyectos == null) {
            return new Proyecto[0];
        }

        return gestionProyectos.listarProyectos();
    }

    // Buscar unidad
    public UnidadInmobiliaria buscarUnidad(
            String codigoProyecto,
            String codigoUnidad) {

        if (!estaAutenticado() || gestionProyectos == null) {
            return null;
        }

        return gestionProyectos.buscarUnidad(
                codigoProyecto,
                codigoUnidad);
    }

    // Listar unidades de un proyecto
    public UnidadInmobiliaria[] listarUnidadesPorProyecto(
            String codigoProyecto) {

        if (!estaAutenticado() || gestionProyectos == null) {
            return new UnidadInmobiliaria[0];
        }

        return gestionProyectos.listarUnidadesPorProyecto(
                codigoProyecto);
    }

    // Listar todas las unidades
    public UnidadInmobiliaria[] listarUnidades() {

        if (!estaAutenticado() || gestionProyectos == null) {
            return new UnidadInmobiliaria[0];
        }

        return gestionProyectos.listarUnidades();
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
}
