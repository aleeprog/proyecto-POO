
package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.IngenieroResidente;

public class PruebaSesionEmpleado {

    public static void main(String[] args) {

        GestionEmpleados gestion = new GestionEmpleados(
                DatosPrueba.crearProyectos("PROY001")
        );

        // Registrar usuarios iniciales
        Administrador administrador = new Administrador(
                "70000001",
                "Carlos",
                "Ramirez",
                "admin",
                "admin123"
        );

        AsesorInmobiliario asesor = new AsesorInmobiliario(
                "70000002",
                "Maria",
                "Lopez",
                "asesor",
                "asesor123"
        );

        System.out.println("=== REGISTRO INICIAL ===");

        System.out.println(
                gestion.registrarEmpleado(administrador));

        System.out.println(
                gestion.registrarEmpleado(asesor));

        SesionEmpleado sesion = new SesionEmpleado(gestion);

        // Prueba de administrador
        System.out.println("\n=== SESION ADMINISTRADOR ===");

        System.out.println(
                sesion.iniciarSesion("admin", "admin123"));

        System.out.println(
                "Autenticado: " + sesion.estaAutenticado());

        System.out.println(
                "Puede gestionar empleados: "
                + sesion.puedeGestionarEmpleados());

        // Registrar ingeniero desde la sesion
        System.out.println("\n=== REGISTRO DESDE SESION ===");

        IngenieroResidente ingeniero = new IngenieroResidente(
                "70000003",
                "Jose",
                "Garcia",
                "ingeniero",
                "ing123",
                "CIP98765",
                "PROY001"
        );

        System.out.println(
                sesion.registrarEmpleado(ingeniero));

        // Cerrar sesion
        System.out.println("\n=== CIERRE DE SESION ===");

        sesion.cerrarSesion();

        System.out.println(
                "Autenticado: " + sesion.estaAutenticado());

        System.out.println(
                "Intento de eliminacion: "
                + sesion.eliminarEmpleado("70000003"));

        // Prueba de asesor
        System.out.println("\n=== SESION ASESOR ===");

        System.out.println(
                sesion.iniciarSesion("asesor", "asesor123"));

        System.out.println(
                "Puede gestionar empleados: "
                + sesion.puedeGestionarEmpleados());

        System.out.println(
                "Intento de eliminacion: "
                + sesion.eliminarEmpleado("70000003"));

        System.out.println("\n=== CANTIDAD FINAL ===");

        System.out.println(
                "Empleados registrados: " + gestion.getCantidad());
    }
}
