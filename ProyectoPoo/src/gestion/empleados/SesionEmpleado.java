package gestion.empleados;

import modelo.empleados.Empleado;

public class SesionEmpleado {

    private AutenticacionEmpleados autenticacion;
    private ControlAcceso controlAcceso;
    private Empleado empleadoActual;

    // Constructor
    public SesionEmpleado(GestionEmpleados gestionEmpleados) {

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

    // Verificar permisos del administrador
    public boolean puedeModificarProyectos() {

        return estaAutenticado()
                && controlAcceso.puedeModificarProyectos(
                        empleadoActual);
    }

    public boolean puedeModificarUnidades() {

        return estaAutenticado()
                && controlAcceso.puedeModificarUnidades(
                        empleadoActual);
    }

    public boolean puedeModificarPrecios() {

        return estaAutenticado()
                && controlAcceso.puedeModificarPrecios(
                        empleadoActual);
    }

    public boolean puedeGestionarAdicionales() {

        return estaAutenticado()
                && controlAcceso.puedeGestionarAdicionales(
                        empleadoActual);
    }

    // Verificar permisos del asesor inmobiliario
    public boolean puedeGestionarClientes() {

        return estaAutenticado()
                && controlAcceso.puedeGestionarClientes(
                        empleadoActual);
    }

    public boolean puedeGestionarVentas() {

        return estaAutenticado()
                && controlAcceso.puedeGestionarVentas(
                        empleadoActual);
    }

    public boolean puedeGestionarPagos() {

        return estaAutenticado()
                && controlAcceso.puedeGestionarPagos(
                        empleadoActual);
    }

    // Verificar permisos del ingeniero residente
    public boolean puedeRegistrarAvanceObra() {

        return estaAutenticado()
                && controlAcceso.puedeRegistrarAvanceObra(
                        empleadoActual);
    }

    public boolean puedeRegistrarEntregaUnidades() {

        return estaAutenticado()
                && controlAcceso.puedeRegistrarEntregaUnidades(
                        empleadoActual);
    }

    public boolean puedeRegistrarObservacionesPostventa() {

        return estaAutenticado()
                && controlAcceso.puedeRegistrarObservacionesPostventa(
                        empleadoActual);
    }
}
