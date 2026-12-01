
package gestion.empleados;

import modelo.empleados.Empleado;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.IngenieroResidente;

public class ControlAcceso {

    // Verificar si es administrador
    public boolean esAdministrador(Empleado empleado) {
        return empleado instanceof Administrador;
    }

    // Verificar si es asesor inmobiliario
    public boolean esAsesorInmobiliario(Empleado empleado) {
        return empleado instanceof AsesorInmobiliario;
    }

    // Verificar si es ingeniero residente
    public boolean esIngenieroResidente(Empleado empleado) {
        return empleado instanceof IngenieroResidente;
    }

    // Permisos del administrador
    public boolean puedeGestionarEmpleados(Empleado empleado) {
        return esAdministrador(empleado);
    }

    public boolean puedeModificarProyectos(Empleado empleado) {
        return esAdministrador(empleado);
    }

    public boolean puedeModificarUnidades(Empleado empleado) {
        return esAdministrador(empleado);
    }

    public boolean puedeModificarPrecios(Empleado empleado) {
        return esAdministrador(empleado);
    }

    public boolean puedeGestionarAdicionales(Empleado empleado) {
        return esAdministrador(empleado);
    }

    // Permisos del asesor inmobiliario
    public boolean puedeGestionarClientes(Empleado empleado) {
        return esAsesorInmobiliario(empleado);
    }

    public boolean puedeGestionarVentas(Empleado empleado) {
        return esAsesorInmobiliario(empleado);
    }

    public boolean puedeGestionarPagos(Empleado empleado) {
        return esAsesorInmobiliario(empleado);
    }

    // Permisos del ingeniero residente
    public boolean puedeRegistrarAvanceObra(Empleado empleado) {
        return esIngenieroResidente(empleado);
    }

    public boolean puedeRegistrarEntregaUnidades(Empleado empleado) {
        return esIngenieroResidente(empleado);
    }

    public boolean puedeRegistrarObservacionesPostventa(
            Empleado empleado) {
        return esIngenieroResidente(empleado);
    }
}
