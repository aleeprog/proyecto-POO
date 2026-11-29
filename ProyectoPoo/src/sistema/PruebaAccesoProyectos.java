
package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import gestion.proyectos.GestionProyectos;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.proyectos.Proyecto;
import modelo.unidades.UnidadInmobiliaria;
import modelo.unidades.Flat;
import modelo.unidades.Duplex;
import modelo.unidades.Penthouse;
import java.time.LocalDate;

public class PruebaAccesoProyectos {

    public static void main(String[] args) {

        GestionProyectos gestionProyectos =
                new GestionProyectos();

        GestionEmpleados gestionEmpleados =
                new GestionEmpleados(gestionProyectos);

        gestionEmpleados.registrarEmpleado(
                new Administrador(
                        "70000001", "Carlos", "Ramirez",
                        "admin", "admin123"));

        gestionEmpleados.registrarEmpleado(
                new AsesorInmobiliario(
                        "70000002", "Maria", "Lopez",
                        "asesor", "asesor123"));

        SesionEmpleado sesion =
                new SesionEmpleado(
                        gestionEmpleados, gestionProyectos);

        Proyecto proyecto = new Proyecto(
                "PROY001",
                "Residencial Los Olivos",
                "Av. Los Olivos 250",
                "Surco",
                3,
                15,
                LocalDate.of(2027, 12, 31));

        Flat flat = new Flat(
                "FL001", proyecto, 1, 5,
                80, 0, 3,
                UnidadInmobiliaria.VISTA_EXTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                200);

        Duplex duplex = new Duplex(
                "DX001", proyecto, 1, 3,
                100, 20, 2,
                UnidadInmobiliaria.VISTA_INTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE);

        Penthouse penthouse = new Penthouse(
                "PH001", proyecto, 2, 15,
                120, 40, 3,
                UnidadInmobiliaria.VISTA_EXTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                10000,
                15000);

        // Acceso sin autenticacion
        System.out.println("=== ACCESO SIN AUTENTICACION ===");

        System.out.println(
                sesion.registrarProyecto(proyecto));

        System.out.println(
                sesion.registrarUnidad(flat));

        // Sesion administrador
        System.out.println("\n=== SESION ADMINISTRADOR ===");

        System.out.println(
                sesion.iniciarSesion("admin", "admin123"));

        System.out.println("Registrar proyecto:");

        System.out.println(
                sesion.registrarProyecto(proyecto));

        System.out.println("Registrar proyecto duplicado:");

        System.out.println(
                sesion.registrarProyecto(proyecto));

        // Registro de unidades
        System.out.println("\n=== REGISTRO DE UNIDADES ===");

        System.out.println(sesion.registrarUnidad(flat));
        System.out.println(sesion.registrarUnidad(duplex));
        System.out.println(sesion.registrarUnidad(penthouse));

        Flat flatDuplicado = new Flat(
                "FL001", proyecto, 1, 4,
                75, 0, 2,
                UnidadInmobiliaria.VISTA_INTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                200);

        System.out.println("Registrar unidad duplicada:");

        System.out.println(
                sesion.registrarUnidad(flatDuplicado));

        // Calculo polimorfico
        System.out.println("\n=== CALCULO POLIMORFICO ===");

        for (UnidadInmobiliaria unidad :
                sesion.listarUnidades()) {

            System.out.println(
                    unidad.getTipo()
                    + " - " + unidad.getCodigo()
                    + " - Precio: S/ "
                    + unidad.calcularPrecio());
        }

        // Busqueda
        System.out.println("\n=== BUSQUEDA ===");

        Proyecto proyectoEncontrado =
                sesion.buscarProyecto("PROY001");

        System.out.println(
                proyectoEncontrado != null
                ? proyectoEncontrado
                : "Proyecto no encontrado.");

        UnidadInmobiliaria unidadEncontrada =
                sesion.buscarUnidad("PROY001", "FL001");

        System.out.println(
                unidadEncontrada != null
                ? unidadEncontrada
                : "Unidad no encontrada.");

        // Modificacion de proyecto
        System.out.println("\n=== MODIFICACION DE PROYECTO ===");

        System.out.println(
                sesion.modificarProyecto(
                        "PROY001",
                        "PROY001",
                        "Residencial Los Olivos II",
                        "Av. Los Olivos 300",
                        "Surco",
                        3,
                        15,
                        LocalDate.of(2028, 6, 30)));

        // Modificacion de Flat
        System.out.println("\n=== MODIFICACION DE FLAT ===");

        System.out.println(
                sesion.modificarUnidad(
                        "PROY001",
                        "FL001",
                        "FL002",
                        1,
                        6,
                        82,
                        0,
                        3,
                        UnidadInmobiliaria.VISTA_EXTERIOR,
                        5200,
                        UnidadInmobiliaria.DISPONIBLE));

        System.out.println(
                sesion.modificarRecargoFlat(
                        "PROY001", "FL002", 250));

        // Modificacion de Penthouse
        System.out.println("\n=== MODIFICACION DE PENTHOUSE ===");

        System.out.println(
                sesion.modificarRecargosPenthouse(
                        "PROY001",
                        "PH001",
                        12000,
                        18000));

        // Precios actualizados
        System.out.println("\n=== PRECIOS ACTUALIZADOS ===");

        for (UnidadInmobiliaria unidad :
                sesion.listarUnidadesPorProyecto("PROY001")) {

            System.out.println(
                    unidad.getTipo()
                    + " - " + unidad.getCodigo()
                    + " - Precio: S/ "
                    + unidad.calcularPrecio());
        }

        // Intentar eliminar proyecto con unidades
        System.out.println("\n=== ELIMINACION DE PROYECTO CON UNIDADES ===");

        System.out.println(
                sesion.eliminarProyecto("PROY001"));

        sesion.cerrarSesion();

        // Sesion asesor
        System.out.println("\n=== SESION ASESOR ===");

        System.out.println(
                sesion.iniciarSesion("asesor", "asesor123"));

        System.out.println(
                "Puede modificar proyectos: "
                + sesion.puedeModificarProyectos());

        System.out.println(
                "Puede modificar unidades: "
                + sesion.puedeModificarUnidades());

        System.out.println("Intento de modificar proyecto:");

        System.out.println(
                sesion.modificarProyecto(
                        "PROY001",
                        "PROY002",
                        "Proyecto no autorizado",
                        "Direccion",
                        "Surco",
                        2,
                        10,
                        LocalDate.of(2028, 12, 31)));

        System.out.println("Intento de eliminar unidad:");

        System.out.println(
                sesion.eliminarUnidad("PROY001", "FL002"));

        System.out.println("Consulta de proyectos:");

        System.out.println(
                sesion.buscarProyecto("PROY001"));

        System.out.println("Unidades visibles: "
                + sesion.listarUnidades().length);

        sesion.cerrarSesion();

        // Acceso sin sesion
        System.out.println("\n=== ACCESO SIN SESION ===");

        System.out.println(
                sesion.eliminarUnidad("PROY001", "FL002"));

        // Administrador para eliminacion
        System.out.println("\n=== SESION ADMINISTRADOR PARA ELIMINACION ===");

        System.out.println(
                sesion.iniciarSesion("admin", "admin123"));

        System.out.println(
                sesion.eliminarUnidad("PROY001", "FL002"));

        System.out.println(
                sesion.eliminarUnidad("PROY001", "DX001"));

        System.out.println(
                sesion.eliminarUnidad("PROY001", "PH001"));

        System.out.println(
                sesion.eliminarProyecto("PROY001"));

        // Cantidades finales
        System.out.println("\n=== CANTIDADES FINALES ===");

        System.out.println(
                "Proyectos: "
                + gestionProyectos.getCantidadProyectos());

        System.out.println(
                "Unidades: "
                + gestionProyectos.getCantidadUnidades());

        sesion.cerrarSesion();
    }
}
