
package sistema;

import gestion.empleados.GestionEmpleados;
import modelo.empleados.*;

public class PruebaGestionEmpleados {

    public static void main(String[] args) {

        GestionEmpleados gestion = new GestionEmpleados();

        // =====================================
        // 1. REGISTRO DE EMPLEADOS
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
        // 2. VALIDAR DNI DUPLICADO
        // =====================================

        System.out.println("\n=== VALIDACION DNI ===");

        System.out.println(gestion.registrarEmpleado(
                new Administrador("11111111", "Pedro", "Diaz",
                        "pdiaz", "12345")));


        // =====================================
        // 3. VALIDAR USUARIO DUPLICADO
        // =====================================

        System.out.println("\n=== VALIDACION USUARIO ===");

        System.out.println(gestion.registrarEmpleado(
                new Administrador("44444444", "Pedro", "Diaz",
                        "mlopez", "12345")));


        // =====================================
        // 4. BUSCAR EMPLEADO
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
        // 5. MODIFICAR EMPLEADO
        // =====================================

        System.out.println("\n=== MODIFICACION ===");

        System.out.println(gestion.modificarEmpleado(
                "22222222",
                "22222223",
                "Maria",
                "Lopez",
                "mlopez2",
                "54321"));


        // =====================================
        // 6. MODIFICAR DATOS DEL INGENIERO
        // =====================================

        System.out.println("\n=== MODIFICACION DE INGENIERO ===");

        System.out.println(gestion.modificarDatosIngeniero(
                "33333333",
                "CIP98765",
                "PROY002"));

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
        // 7. ELIMINAR EMPLEADO
        // =====================================

        System.out.println("\n=== ELIMINACION ===");

        System.out.println(gestion.eliminarEmpleado("11111111"));


        // =====================================
        // 8. LISTAR EMPLEADOS
        // =====================================

        System.out.println("\n=== EMPLEADOS REGISTRADOS ===");

        for (Empleado empleado : gestion.listarEmpleados()) {

            System.out.println(
                    empleado.getNombreCompleto()
                    + " - " + empleado.getRol()
            );
        }


        // =====================================
        // 9. CANTIDAD FINAL
        // =====================================

        System.out.println("\nTotal: " + gestion.getCantidad());

    }
}
