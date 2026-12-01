
package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;

public class PruebaEliminarSesion {

    public static void main(String[] args) {

        GestionEmpleados gestion = new GestionEmpleados();

        gestion.registrarEmpleado(
                new Administrador(
                        "11111111",
                        "Carlos",
                        "Perez",
                        "admin",
                        "12345"));

        SesionEmpleado sesion =
                new SesionEmpleado(gestion);

        System.out.println("=== INICIO DE SESION ===");

        System.out.println(
                sesion.iniciarSesion("admin", "12345"));

        System.out.println(
                "Autenticado: " + sesion.estaAutenticado());

        System.out.println("\n=== ELIMINAR CUENTA ACTIVA ===");

        System.out.println(
                sesion.eliminarEmpleado("11111111"));

        System.out.println(
                "Autenticado: " + sesion.estaAutenticado());

        System.out.println(
                "Puede gestionar empleados: "
                + sesion.puedeGestionarEmpleados());

        System.out.println("\n=== INTENTO DE ACCESO ===");

        System.out.println(
                sesion.registrarEmpleado(
                        new AsesorInmobiliario(
                                "22222222",
                                "Maria",
                                "Lopez",
                                "maria",
                                "12345")));

        System.out.println("\n=== RESULTADO FINAL ===");

        System.out.println(
                "Empleados registrados: "
                + gestion.getCantidad());
    }
}
