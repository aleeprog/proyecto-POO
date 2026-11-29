
package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import modelo.empleados.*;

public class PruebaMatrizPermisos {

    public static void main(String[] args) {

        GestionEmpleados gestion = new GestionEmpleados(
                DatosPrueba.crearProyectos("PROY001")
        );

        gestion.registrarEmpleado(
                new Administrador(
                        "11111111", "Carlos", "Perez",
                        "admin", "12345"));

        gestion.registrarEmpleado(
                new AsesorInmobiliario(
                        "22222222", "Maria", "Lopez",
                        "asesor", "12345"));

        gestion.registrarEmpleado(
                new IngenieroResidente(
                        "33333333", "Jose", "Garcia",
                        "ingeniero", "12345",
                        "CIP12345", "PROY001"));

        SesionEmpleado sesion = new SesionEmpleado(gestion);

        // Acceso sin autenticacion
        System.out.println("=== SIN AUTENTICACION ===");
        mostrarPermisos(sesion);

        // Administrador
        System.out.println("\n=== ADMINISTRADOR ===");

        System.out.println(
                sesion.iniciarSesion("admin", "12345"));

        mostrarPermisos(sesion);

        sesion.cerrarSesion();

        // Asesor inmobiliario
        System.out.println("\n=== ASESOR INMOBILIARIO ===");

        System.out.println(
                sesion.iniciarSesion("asesor", "12345"));

        mostrarPermisos(sesion);

        sesion.cerrarSesion();

        // Ingeniero residente
        System.out.println("\n=== INGENIERO RESIDENTE ===");

        System.out.println(
                sesion.iniciarSesion("ingeniero", "12345"));

        mostrarPermisos(sesion);

        sesion.cerrarSesion();

        System.out.println("\n=== FINALIZACION ===");

        System.out.println("Sesion activa: "
                + sesion.estaAutenticado());
    }

    // Mostrar permisos de la sesion actual
    private static void mostrarPermisos(SesionEmpleado sesion) {

        System.out.println("Gestionar empleados: "
                + sesion.puedeGestionarEmpleados());

        System.out.println("Modificar proyectos: "
                + sesion.puedeModificarProyectos());

        System.out.println("Modificar unidades: "
                + sesion.puedeModificarUnidades());

        System.out.println("Modificar precios: "
                + sesion.puedeModificarPrecios());

        System.out.println("Gestionar adicionales: "
                + sesion.puedeGestionarAdicionales());

        System.out.println("Gestionar clientes: "
                + sesion.puedeGestionarClientes());

        System.out.println("Gestionar ventas: "
                + sesion.puedeGestionarVentas());

        System.out.println("Gestionar pagos: "
                + sesion.puedeGestionarPagos());

        System.out.println("Registrar avance de obra: "
                + sesion.puedeRegistrarAvanceObra());

        System.out.println("Registrar entrega: "
                + sesion.puedeRegistrarEntregaUnidades());

        System.out.println("Registrar postventa: "
                + sesion.puedeRegistrarObservacionesPostventa());
    }
}
