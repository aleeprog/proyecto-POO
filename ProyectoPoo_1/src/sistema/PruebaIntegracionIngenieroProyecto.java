
package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import gestion.proyectos.GestionProyectos;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.Empleado;
import modelo.empleados.IngenieroResidente;
import modelo.proyectos.Proyecto;
import java.time.LocalDate;

public class PruebaIntegracionIngenieroProyecto {

    public static void main(String[] args) {

        GestionProyectos proyectos = new GestionProyectos();
        proyectos.registrarProyecto(crearProyecto("PROY001"));
        proyectos.registrarProyecto(crearProyecto("PROY002"));

        GestionEmpleados sinGestor = new GestionEmpleados();

        comprobar(
                sinGestor.registrarEmpleado(ingeniero(
                        "99999999", "sinproyecto", "PROY001"))
                        .equals("La gestion de proyectos no esta disponible."),
                "No registra ingenieros sin gestor de proyectos");

        GestionEmpleados empleados = new GestionEmpleados(proyectos);

        comprobar(
                empleados.registrarEmpleado(ingeniero(
                        "33333333", "jgarcia", "PROY999"))
                        .equals("El proyecto asignado al ingeniero no existe."),
                "Rechaza registro con proyecto inexistente");

        comprobar(empleados.getCantidad() == 0,
                "No guarda registros rechazados");

        comprobar(
                empleados.registrarEmpleado(ingeniero(
                        "33333333", "jgarcia", "proy001"))
                        .equals("Empleado registrado correctamente."),
                "Registra ingeniero con proyecto existente");

        IngenieroResidente ingeniero = (IngenieroResidente)
                empleados.buscarEmpleado("33333333");

        comprobar(ingeniero.getCodigoProyectoCargo().equals("PROY001"),
                "Normaliza el codigo al codigo oficial del proyecto");

        empleados.registrarEmpleado(new AsesorInmobiliario(
                "22222222", "Maria", "Lopez", "mlopez", "12345"));

        comprobar(
                empleados.modificarRolEmpleado(
                        "22222222", "Ingeniero Residente",
                        "CIP22222", "PROY999")
                        .equals("El proyecto asignado al ingeniero no existe."),
                "Rechaza cambio de rol con proyecto inexistente");

        comprobar(empleados.buscarEmpleado("22222222")
                instanceof AsesorInmobiliario,
                "Conserva el rol anterior si falla la validacion");

        comprobar(
                empleados.modificarRolEmpleado(
                        "22222222", "Ingeniero Residente",
                        "CIP22222", "PROY001")
                        .equals("Rol del empleado modificado correctamente."),
                "Permite cambio de rol con proyecto existente");

        comprobar(
                empleados.modificarDatosIngeniero(
                        "33333333", "CIP99999", "PROY999")
                        .equals("El proyecto asignado al ingeniero no existe."),
                "Rechaza modificar datos con proyecto inexistente");

        ingeniero = (IngenieroResidente)
                empleados.buscarEmpleado("33333333");

        comprobar(ingeniero.getNumeroCIP().equals("CIP12345")
                && ingeniero.getCodigoProyectoCargo().equals("PROY001"),
                "Conserva los datos si falla la validacion");

        comprobar(
                empleados.modificarDatosIngeniero(
                        "33333333", "CIP98765", "proy002")
                        .equals("Datos del ingeniero modificados correctamente."),
                "Permite modificar con proyecto existente");

        ingeniero = (IngenieroResidente)
                empleados.buscarEmpleado("33333333");

        comprobar(ingeniero.getNumeroCIP().equals("CIP98765")
                && ingeniero.getCodigoProyectoCargo().equals("PROY002"),
                "Actualiza CIP y proyecto correctamente");

        GestionProyectos proyectosSesion = new GestionProyectos();
        proyectosSesion.registrarProyecto(crearProyecto("PROY010"));

        GestionEmpleados empleadosSesion = new GestionEmpleados();
        empleadosSesion.registrarEmpleado(new Administrador(
                "11111111", "Carlos", "Perez", "admin", "12345"));

        SesionEmpleado sesion = new SesionEmpleado(
                empleadosSesion, proyectosSesion);

        comprobar(empleadosSesion.getGestionProyectos() == proyectosSesion,
                "Sesion y empleados comparten el mismo gestor");

        sesion.iniciarSesion("admin", "12345");

        comprobar(
                sesion.registrarEmpleado(ingeniero(
                        "44444444", "ltorres", "PROY010"))
                        .equals("Empleado registrado correctamente."),
                "Registra ingeniero desde sesion con proyecto valido");

        System.out.println("Todas las pruebas de integracion finalizaron correctamente.");
    }

    // Crear un proyecto de prueba
    private static Proyecto crearProyecto(String codigo) {
        return new Proyecto(
                codigo, "Proyecto " + codigo,
                "Av. Central 100", "Surco",
                3, 15, LocalDate.of(2028, 12, 31));
    }

    // Crear un ingeniero de prueba
    private static IngenieroResidente ingeniero(
            String dni, String usuario, String codigoProyecto) {
        return new IngenieroResidente(
                dni, "Jose", "Garcia", usuario, "12345",
                "CIP12345", codigoProyecto);
    }

    // Comprobar el resultado de una prueba
    private static void comprobar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new IllegalStateException("FALLO: " + descripcion);
        }
        System.out.println("Correcto: " + descripcion);
    }
}
