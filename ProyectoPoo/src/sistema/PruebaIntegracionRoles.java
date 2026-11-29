
package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import gestion.proyectos.GestionProyectos;
import modelo.empleados.*;
import modelo.proyectos.Proyecto;
import java.time.LocalDate;

public class PruebaIntegracionRoles {

    public static void main(String[] args) {

        GestionProyectos proyectos = new GestionProyectos();

        GestionEmpleados empleados =
                new GestionEmpleados(proyectos);

        empleados.registrarEmpleado(
                new Administrador(
                        "11111111", "Carlos", "Perez",
                        "admin", "12345"));

        empleados.registrarEmpleado(
                new AsesorInmobiliario(
                        "22222222", "Maria", "Lopez",
                        "asesor", "12345"));

        SesionEmpleado sesion =
                new SesionEmpleado(empleados, proyectos);

        // Iniciar sesion como administrador
        System.out.println("=== ADMINISTRADOR ===");

        System.out.println(
                sesion.iniciarSesion("admin", "12345"));

        Proyecto proyecto = new Proyecto(
                "PROY001",
                "Residencial Los Olivos",
                "Av. Los Olivos 250",
                "Surco",
                3,
                15,
                LocalDate.of(2027, 12, 31));

        System.out.println("\nRegistrar proyecto:");

        System.out.println(
                sesion.registrarProyecto(proyecto));

        // Cambiar el rol del administrador
        System.out.println("\n=== CAMBIO DE ROL ===");

        System.out.println(
                sesion.modificarRolEmpleado(
                        "11111111",
                        "Asesor Inmobiliario",
                        "",
                        ""));

        System.out.println(
                "Nuevo rol: "
                + sesion.getEmpleadoActual().getRol());

        // Comprobar actualizacion de permisos
        System.out.println("\n=== PERMISOS ACTUALIZADOS ===");

        System.out.println(
                "Gestionar empleados: "
                + sesion.puedeGestionarEmpleados());

        System.out.println(
                "Modificar proyectos: "
                + sesion.puedeModificarProyectos());

        System.out.println(
                "Modificar unidades: "
                + sesion.puedeModificarUnidades());

        // Intentar modificar proyectos
        System.out.println("\n=== INTENTOS NO AUTORIZADOS ===");

        System.out.println(
                sesion.eliminarProyecto("PROY001"));

        System.out.println(
                sesion.registrarProyecto(
                        new Proyecto(
                                "PROY002",
                                "Proyecto no autorizado",
                                "Direccion",
                                "Surco",
                                2,
                                10,
                                LocalDate.of(2028, 12, 31))));

        // Comprobar consulta permitida
        System.out.println("\n=== CONSULTA COMO ASESOR ===");

        System.out.println(
                sesion.buscarProyecto("PROY001"));

        System.out.println(
                "Proyectos visibles: "
                + sesion.listarProyectos().length);

        sesion.cerrarSesion();

        System.out.println("\n=== FINALIZACION ===");

        System.out.println(
                "Sesion activa: "
                + sesion.estaAutenticado());

        System.out.println(
                "Total de proyectos: "
                + proyectos.getCantidadProyectos());
    }
}
