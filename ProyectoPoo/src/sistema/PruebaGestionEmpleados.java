
package sistema;

import gestion.empleados.GestionEmpleados;
import modelo.empleados.*;

public class PruebaGestionEmpleados {

    public static void main(String[] args) {

        GestionEmpleados gestion = new GestionEmpleados();

        // =====================================
        // 1. REGISTRO
        // =====================================

        System.out.println("=== REGISTRO ===");

        System.out.println(gestion.registrarEmpleado(
                new Administrador("11111111", "Carlos", "Perez",
                        "cperez", "12345")));

        System.out.println(gestion.registrarEmpleado(
                new AsesorInmobiliario("22222222", "Maria", "Lopez",
                        "mlopez", "12345")));

        System.out.println(gestion.registrarEmpleado(
                new IngenieroResidente("33333333", "Jose", "Garcia",
                        "jgarcia", "12345", "CIP12345", "PROY001")));


        // =====================================
        // 2. VALIDACIONES DE REGISTRO
        // =====================================

        System.out.println("\n=== VALIDACIONES DE REGISTRO ===");

        System.out.println(gestion.registrarEmpleado(
                new IngenieroResidente("44444444", "Luis", "Torres",
                        "ltorres", "12345", "", "PROY003")));

        System.out.println(gestion.registrarEmpleado(
                new IngenieroResidente("55555555", "Ana", "Ruiz",
                        "aruiz", "12345", "CIP45678", "")));

        System.out.println(gestion.registrarEmpleado(
                new Administrador("11111111", "Pedro", "Diaz",
                        "pdiaz", "12345")));

        System.out.println(gestion.registrarEmpleado(
                new Administrador("66666666", "Pedro", "Diaz",
                        "mlopez", "12345")));


        // =====================================
        // 3. BUSQUEDA
        // =====================================

        System.out.println("\n=== BUSQUEDA ===");

        Empleado encontrado = gestion.buscarEmpleado("22222222");

        if (encontrado != null) {
            System.out.println(encontrado.getNombreCompleto());
            System.out.println(encontrado.getRol());
        } else {
            System.out.println("Empleado no encontrado.");
        }


        // =====================================
        // 4. VALIDAR MODIFICACION DE DNI DUPLICADO
        // =====================================

        System.out.println("\n=== DNI DUPLICADO AL MODIFICAR ===");

        System.out.println(gestion.modificarEmpleado(
                "22222222", "33333333",
                "Maria", "Lopez", "mlopez", "54321"));


        // =====================================
        // 5. VALIDAR USUARIO DUPLICADO
        // =====================================

        System.out.println("\n=== USUARIO DUPLICADO AL MODIFICAR ===");

        System.out.println(gestion.modificarEmpleado(
                "22222222", "22222222",
                "Maria", "Lopez", "jgarcia", "54321"));


        // =====================================
        // 6. VALIDAR CAMPOS VACIOS
        // =====================================

        System.out.println("\n=== CAMPOS VACIOS AL MODIFICAR ===");

        System.out.println(gestion.modificarEmpleado(
                "22222222", "22222222",
                "Maria", " ", "mlopez", "54321"));


        // =====================================
        // 7. MODIFICACION CORRECTA
        // =====================================

        System.out.println("\n=== MODIFICACION ===");

        System.out.println(gestion.modificarEmpleado(
                "22222222", "22222223",
                "Maria", "Lopez", "mlopez2", "54321"));


        // =====================================
        // 8. VALIDAR MODIFICACION DEL INGENIERO
        // =====================================

        System.out.println("\n=== VALIDACION MODIFICACION INGENIERO ===");

        // CIP vacio
        System.out.println(gestion.modificarDatosIngeniero(
                "33333333", "", "PROY002"));

        // Proyecto vacio
        System.out.println(gestion.modificarDatosIngeniero(
                "33333333", "CIP98765", ""));

        // Intentar modificar datos de un asesor como ingeniero
        System.out.println(gestion.modificarDatosIngeniero(
                "22222223", "CIP98765", "PROY002"));


        // =====================================
        // 9. MODIFICACION CORRECTA DEL INGENIERO
        // =====================================

        System.out.println("\n=== MODIFICACION DE INGENIERO ===");

        System.out.println(gestion.modificarDatosIngeniero(
                "33333333", "CIP98765", "PROY002"));

        Empleado empleadoIngeniero =
                gestion.buscarEmpleado("33333333");

        if (empleadoIngeniero instanceof IngenieroResidente) {

            IngenieroResidente ingeniero =
                    (IngenieroResidente) empleadoIngeniero;

            System.out.println("Nuevo CIP: "
                    + ingeniero.getNumeroCIP());

            System.out.println("Nuevo proyecto: "
                    + ingeniero.getCodigoProyectoCargo());
        }


        // =====================================
        // 10. ELIMINACION
        // =====================================

        System.out.println("\n=== ELIMINACION ===");

        System.out.println(gestion.eliminarEmpleado("11111111"));


        // =====================================
        // 11. LISTADO FINAL
        // =====================================

        System.out.println("\n=== EMPLEADOS REGISTRADOS ===");

        for (Empleado empleado : gestion.listarEmpleados()) {

            System.out.println(
                    empleado.getNombreCompleto()
                    + " - " + empleado.getRol()
            );
        }

        System.out.println("\nTotal: " + gestion.getCantidad());

    }
}
