
package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.IngenieroResidente;

public class PruebaSeguridad {

    public static void main(String[] args) {

        GestionEmpleados gestion = new GestionEmpleados(
                DatosPrueba.crearProyectos("PROY001")
        );

        // Registrar empleados de prueba
        gestion.registrarEmpleado(
                new Administrador(
                        "11111111", "Carlos", "Perez",
                        "cperez", "12345"));

        gestion.registrarEmpleado(
                new AsesorInmobiliario(
                        "22222222", "Maria", "Lopez",
                        "mlopez", "12345"));

        gestion.registrarEmpleado(
                new IngenieroResidente(
                        "33333333", "Jose", "Garcia",
                        "jgarcia", "12345",
                        "CIP12345", "PROY001"));

        SesionEmpleado sesion = new SesionEmpleado(gestion);

        // Acceso sin autenticacion
        System.out.println("=== ACCESO SIN AUTENTICACION ===");

        System.out.println("Autenticado: "
                + sesion.estaAutenticado());

        System.out.println("Puede modificar proyectos: "
                + sesion.puedeModificarProyectos());

        // Credenciales incorrectas
        System.out.println("\n=== CREDENCIALES INCORRECTAS ===");

        System.out.println(
                sesion.iniciarSesion("cperez", "incorrecta"));

        System.out.println("Autenticado: "
                + sesion.estaAutenticado());

        // Administrador
        System.out.println("\n=== SESION ADMINISTRADOR ===");

        System.out.println(
                sesion.iniciarSesion("cperez", "12345"));

        System.out.println("Modificar proyectos: "
                + sesion.puedeModificarProyectos());

        System.out.println("Modificar unidades: "
                + sesion.puedeModificarUnidades());

        System.out.println("Modificar precios: "
                + sesion.puedeModificarPrecios());

        System.out.println("Gestionar clientes: "
                + sesion.puedeGestionarClientes());

        sesion.cerrarSesion();

        // Asesor inmobiliario
        System.out.println("\n=== SESION ASESOR ===");

        System.out.println(
                sesion.iniciarSesion("mlopez", "12345"));

        System.out.println("Gestionar clientes: "
                + sesion.puedeGestionarClientes());

        System.out.println("Gestionar ventas: "
                + sesion.puedeGestionarVentas());

        System.out.println("Gestionar pagos: "
                + sesion.puedeGestionarPagos());

        System.out.println("Modificar proyectos: "
                + sesion.puedeModificarProyectos());

        sesion.cerrarSesion();

        // Ingeniero residente
        System.out.println("\n=== SESION INGENIERO ===");

        System.out.println(
                sesion.iniciarSesion("jgarcia", "12345"));

        System.out.println("Registrar avance de obra: "
                + sesion.puedeRegistrarAvanceObra());

        System.out.println("Registrar entrega: "
                + sesion.puedeRegistrarEntregaUnidades());

        System.out.println("Registrar postventa: "
                + sesion.puedeRegistrarObservacionesPostventa());

        System.out.println("Gestionar clientes: "
                + sesion.puedeGestionarClientes());

        sesion.cerrarSesion();

        // Cierre de sesion
        System.out.println("\n=== CIERRE DE SESION ===");

        System.out.println("Autenticado: "
                + sesion.estaAutenticado());

        System.out.println("Puede registrar avance: "
                + sesion.puedeRegistrarAvanceObra());
    }
}
