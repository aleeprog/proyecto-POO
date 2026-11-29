
package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import modelo.empleados.*;

public class PruebaCambioRol {

    public static void main(String[] args) {

        GestionEmpleados gestion = new GestionEmpleados(
                DatosPrueba.crearProyectos("PROY001")
        );

        // Registrar empleados de prueba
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

        SesionEmpleado sesion = new SesionEmpleado(gestion);

        // Modificacion de rol por administrador
        System.out.println("=== ADMINISTRADOR ===");

        System.out.println(
                sesion.iniciarSesion("admin", "12345"));

        System.out.println(
                "Puede gestionar empleados: "
                + sesion.puedeGestionarEmpleados());

        System.out.println("\nConvertir asesor en ingeniero:");

        System.out.println(
                sesion.modificarRolEmpleado(
                        "22222222",
                        "Ingeniero Residente",
                        "CIP98765",
                        "PROY001"));

        Empleado empleado = gestion.buscarEmpleado("22222222");

        System.out.println(
                "Es ingeniero: "
                + (empleado instanceof IngenieroResidente));

        if (empleado instanceof IngenieroResidente) {

            IngenieroResidente ingeniero =
                    (IngenieroResidente) empleado;

            System.out.println(
                    "CIP: " + ingeniero.getNumeroCIP());

            System.out.println(
                    "Proyecto: "
                    + ingeniero.getCodigoProyectoCargo());
        }

        sesion.cerrarSesion();

        // Acceso no autorizado
        System.out.println("\n=== ASESOR ===");

        System.out.println(
                sesion.iniciarSesion("asesor2", "12345"));

        System.out.println(
                "Puede gestionar empleados: "
                + sesion.puedeGestionarEmpleados());

        System.out.println("Intentar cambiar su propio rol:");

        System.out.println(
                sesion.modificarRolEmpleado(
                        "33333333",
                        "Administrador",
                        "",
                        ""));

        empleado = gestion.buscarEmpleado("33333333");

        System.out.println(
                "Continua siendo asesor: "
                + (empleado instanceof AsesorInmobiliario));

        sesion.cerrarSesion();

        // Actualizacion de permisos del propio usuario
        System.out.println("\n=== CAMBIO DE ROL DEL ADMINISTRADOR ===");

        System.out.println(
                sesion.iniciarSesion("admin", "12345"));

        System.out.println(
                "Permiso antes del cambio: "
                + sesion.puedeGestionarEmpleados());

        System.out.println(
                sesion.modificarRolEmpleado(
                        "11111111",
                        "Asesor Inmobiliario",
                        "",
                        ""));

        System.out.println(
                "Permiso despues del cambio: "
                + sesion.puedeGestionarEmpleados());

        System.out.println(
                "Nuevo rol de la sesion: "
                + (sesion.getEmpleadoActual()
                        instanceof AsesorInmobiliario));

        System.out.println("\nIntentar modificar otro rol:");

        System.out.println(
                sesion.modificarRolEmpleado(
                        "33333333",
                        "Administrador",
                        "",
                        ""));

        System.out.println("\n=== RESULTADO FINAL ===");

        for (Empleado e : gestion.listarEmpleados()) {

            System.out.println(
                    e.getNombreCompleto()
                    + " - " + e.getRol());
        }

        System.out.println(
                "\nTotal de empleados: " + gestion.getCantidad());

        sesion.cerrarSesion();
    }
}
