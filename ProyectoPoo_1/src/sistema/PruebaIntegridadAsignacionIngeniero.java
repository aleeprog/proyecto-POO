package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import gestion.proyectos.GestionProyectos;
import modelo.empleados.Administrador;
import modelo.empleados.IngenieroResidente;
import modelo.empleados.Empleado;
import modelo.proyectos.Proyecto;
import java.time.LocalDate;

public class PruebaIntegridadAsignacionIngeniero {

    public static void main(String[] args) {

        GestionProyectos gestionProyectos =
                new GestionProyectos();

        System.out.println("=== REGISTRO DE PROYECTOS ===");

        System.out.println(
                gestionProyectos.registrarProyecto(
                        crearProyecto("PROY001")));

        System.out.println(
                gestionProyectos.registrarProyecto(
                        crearProyecto("PROY002")));

        GestionEmpleados gestionEmpleados =
                new GestionEmpleados(gestionProyectos);

        System.out.println("\n=== REGISTRO DE EMPLEADOS ===");

        System.out.println(
                gestionEmpleados.registrarEmpleado(
                        new Administrador(
                                "11111111",
                                "Carlos",
                                "Perez",
                                "admin",
                                "12345")));

        System.out.println(
                gestionEmpleados.registrarEmpleado(
                        new IngenieroResidente(
                                "33333333",
                                "Jose",
                                "Garcia",
                                "ingeniero",
                                "12345",
                                "CIP12345",
                                "PROY001")));

        SesionEmpleado sesion =
                new SesionEmpleado(gestionEmpleados);

        System.out.println("\n=== INICIO DE SESION ===");

        System.out.println(
                sesion.iniciarSesion("admin", "12345"));

        System.out.println("\n=== CAMBIO DE CODIGO DE PROYECTO ===");

        System.out.println(
                sesion.modificarProyecto(
                        "PROY001",
                        "PROY010",
                        "Residencial Los Olivos",
                        "Av. Los Olivos 250",
                        "Surco",
                        3,
                        15,
                        LocalDate.of(2028, 12, 31)));

        Empleado empleadoEncontrado =
                gestionEmpleados.buscarEmpleado("33333333");

        IngenieroResidente ingeniero =
                (IngenieroResidente) empleadoEncontrado;

        comprobar(
                "PROY010".equals(
                        ingeniero.getCodigoProyectoCargo()),
                "La asignacion del ingeniero se actualiza al cambiar el codigo");

        comprobar(
                gestionProyectos.buscarProyecto("PROY010") != null,
                "El proyecto conserva su nuevo codigo");

        System.out.println("\n=== VALIDACION DE CAMBIO DUPLICADO ===");

        System.out.println(
                sesion.modificarProyecto(
                        "PROY010",
                        "PROY002",
                        "Nombre duplicado",
                        "Av. Central 100",
                        "Surco",
                        3,
                        15,
                        LocalDate.of(2028, 12, 31)));

        ingeniero = (IngenieroResidente)
                gestionEmpleados.buscarEmpleado("33333333");

        comprobar(
                "PROY010".equals(
                        ingeniero.getCodigoProyectoCargo()),
                "Un cambio rechazado no altera la asignacion del ingeniero");

        System.out.println("\n=== ELIMINACION DE PROYECTO ASIGNADO ===");

        System.out.println(
                gestionProyectos.eliminarProyecto("PROY010"));

        comprobar(
                gestionProyectos.buscarProyecto("PROY010") != null,
                "El gestor de proyectos impide eliminar un proyecto con ingenieros asignados");

        System.out.println(
                sesion.eliminarProyecto("PROY010"));

        comprobar(
                gestionProyectos.buscarProyecto("PROY010") != null,
                "La sesion tambien respeta la integridad de asignaciones");

        System.out.println("\n=== ELIMINACION DE PROYECTO SIN ASIGNACIONES ===");

        System.out.println(
                sesion.eliminarProyecto("PROY002"));

        comprobar(
                gestionProyectos.buscarProyecto("PROY002") == null,
                "Se permite eliminar un proyecto sin ingenieros asignados ni unidades");

        System.out.println("\n=== ELIMINACION DEL INGENIERO ===");

        System.out.println(
                sesion.eliminarEmpleado("33333333"));

        comprobar(
                gestionEmpleados.buscarEmpleado("33333333") == null,
                "El ingeniero fue eliminado correctamente");

        System.out.println("\n=== ELIMINACION FINAL DEL PROYECTO ===");

        System.out.println(
                sesion.eliminarProyecto("PROY010"));

        comprobar(
                gestionProyectos.buscarProyecto("PROY010") == null,
                "Se permite eliminar el proyecto cuando ya no tiene ingenieros asignados");

        sesion.cerrarSesion();

        System.out.println("\nTodas las pruebas de integridad finalizaron correctamente.");
    }

    // Crear un proyecto de prueba
    private static Proyecto crearProyecto(String codigo) {

        return new Proyecto(
                codigo,
                "Proyecto " + codigo,
                "Av. Central 100",
                "Surco",
                3,
                15,
                LocalDate.of(2028, 12, 31));
    }

    // Comprobar el resultado de una prueba
    private static void comprobar(
            boolean condicion,
            String descripcion) {

        if (!condicion) {
            throw new IllegalStateException(
                    "FALLO: " + descripcion);
        }

        System.out.println("Correcto: " + descripcion);
    }
}
