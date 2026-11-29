
package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import modelo.empleados.*;

public class PruebaGestionPersonalSesion {

    public static void main(String[] args) {

        GestionEmpleados gestion = new GestionEmpleados();

        // Registrar empleados iniciales
        gestion.registrarEmpleado(
                new Administrador(
                        "11111111", "Carlos", "Perez",
                        "admin", "12345"));

        gestion.registrarEmpleado(
                new AsesorInmobiliario(
                        "22222222", "Maria", "Lopez",
                        "asesor", "12345"));

        gestion.registrarEmpleado(
                new AsesorInmobiliario(
                        "33333333", "Ana", "Ruiz",
                        "asesor2", "12345"));

        gestion.registrarEmpleado(
                new IngenieroResidente(
                        "44444444", "Jose", "Garcia",
                        "ingeniero", "12345",
                        "CIP12345", "PROY001"));

        SesionEmpleado sesion = new SesionEmpleado(gestion);

        // Pruebas del administrador
        System.out.println("=== ADMINISTRADOR ===");

        System.out.println(
                sesion.iniciarSesion("admin", "12345"));

        // Registrar empleado
        System.out.println("\nRegistro:");

        System.out.println(
                sesion.registrarEmpleado(
                        new AsesorInmobiliario(
                                "55555555", "Luis", "Torres",
                                "ltorres", "12345")));

        // Validar DNI duplicado
        System.out.println("\nDNI duplicado:");

        System.out.println(
                sesion.registrarEmpleado(
                        new AsesorInmobiliario(
                                "22222222", "Pedro", "Diaz",
                                "pdiaz", "12345")));

        // Modificar datos generales
        System.out.println("\nModificar empleado:");

        System.out.println(
                sesion.modificarEmpleado(
                        "22222222",
                        "22222222",
                        "Maria Elena",
                        "Lopez",
                        "mlopez",
                        "54321"));

        // Modificar rol
        System.out.println("\nModificar rol:");

        System.out.println(
                sesion.modificarRolEmpleado(
                        "22222222",
                        "Ingeniero Residente",
                        "CIP98765",
                        "PROY002"));

        // Modificar datos particulares
        System.out.println("\nModificar datos del ingeniero:");

        System.out.println(
                sesion.modificarDatosIngeniero(
                        "22222222",
                        "CIP11111",
                        "PROY003"));

        // Buscar empleado
        System.out.println("\nBuscar empleado:");

        Empleado encontrado =
                sesion.buscarEmpleado("22222222");

        if (encontrado != null) {
            System.out.println(encontrado.getNombreCompleto());
            System.out.println(encontrado.getRol());
        }

        // Listar empleados
        System.out.println("\nCantidad visible:");

        System.out.println(sesion.listarEmpleados().length);

        sesion.cerrarSesion();

        // Pruebas del asesor
        System.out.println("\n=== ASESOR ===");

        System.out.println(
                sesion.iniciarSesion("asesor2", "12345"));

        System.out.println("Intentar registrar:");

        System.out.println(
                sesion.registrarEmpleado(
                        new Administrador(
                                "66666666", "Pedro", "Diaz",
                                "pdiaz", "12345")));

        System.out.println("Intentar modificar:");

        System.out.println(
                sesion.modificarEmpleado(
                        "33333333",
                        "33333333",
                        "Ana",
                        "Ruiz",
                        "ana",
                        "12345"));

        System.out.println("Intentar modificar rol:");

        System.out.println(
                sesion.modificarRolEmpleado(
                        "33333333",
                        "Administrador",
                        "",
                        ""));

        System.out.println("Intentar eliminar:");

        System.out.println(
                sesion.eliminarEmpleado("33333333"));

        System.out.println("Empleados visibles:");

        System.out.println(sesion.listarEmpleados().length);

        sesion.cerrarSesion();

        // Volver a iniciar como administrador
        System.out.println("\n=== ELIMINACION ADMINISTRADOR ===");

        System.out.println(
                sesion.iniciarSesion("admin", "12345"));

        System.out.println(
                sesion.eliminarEmpleado("55555555"));

        System.out.println("\n=== RESULTADO FINAL ===");

        for (Empleado empleado : sesion.listarEmpleados()) {

            System.out.println(
                    empleado.getNombreCompleto()
                    + " - " + empleado.getRol());
        }

        System.out.println(
                "Total: " + gestion.getCantidad());

        sesion.cerrarSesion();
    }
}
