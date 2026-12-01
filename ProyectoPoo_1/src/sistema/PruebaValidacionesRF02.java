
package sistema;

import gestion.proyectos.GestionProyectos;
import modelo.proyectos.Proyecto;
import modelo.unidades.*;
import java.time.LocalDate;

public class PruebaValidacionesRF02 {

    public static void main(String[] args) {

        GestionProyectos gestion = new GestionProyectos();

        Proyecto proyecto = new Proyecto(
                "PROY001",
                "Residencial Los Olivos",
                "Av. Los Olivos 250",
                "Surco",
                3,
                15,
                LocalDate.of(2027, 12, 31)
        );

        System.out.println("=== REGISTRO ===");
        System.out.println(gestion.registrarProyecto(proyecto));

        Flat flat = new Flat(
                "FL001", proyecto, 3, 15,
                80, 0, 3,
                UnidadInmobiliaria.VISTA_EXTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                200
        );

        System.out.println("\n=== UNIDAD VALIDA ===");
        System.out.println(gestion.registrarUnidad(flat));

        System.out.println("\n=== REDUCCION DE TORRES Y PISOS ===");

        System.out.println(gestion.modificarProyecto(
                "PROY001",
                "PROY001",
                "Residencial Los Olivos",
                "Av. Los Olivos 250",
                "Surco",
                2,
                10,
                LocalDate.of(2027, 12, 31)
        ));

        System.out.println("\n=== AREA INFINITA ===");

        Flat flatInvalido = new Flat(
                "FL002", proyecto, 1, 5,
                Double.POSITIVE_INFINITY,
                0, 2,
                UnidadInmobiliaria.VISTA_INTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                200
        );

        System.out.println(gestion.registrarUnidad(flatInvalido));

        System.out.println("\n=== PRECIO BASE NAN ===");

        Flat flatPrecioInvalido = new Flat(
                "FL003", proyecto, 1, 6,
                80, 0, 2,
                UnidadInmobiliaria.VISTA_INTERIOR,
                Double.NaN,
                UnidadInmobiliaria.DISPONIBLE,
                200
        );

        System.out.println(gestion.registrarUnidad(flatPrecioInvalido));

        System.out.println("\n=== RECARGO FLAT NAN ===");

        System.out.println(
                gestion.modificarRecargoFlat(
                        "PROY001",
                        "FL001",
                        Double.NaN
                )
        );

        System.out.println("\n=== RECARGO PENTHOUSE INFINITO ===");

        Penthouse penthouse = new Penthouse(
                "PH001", proyecto, 2, 14,
                120, 40, 3,
                UnidadInmobiliaria.VISTA_EXTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                10000,
                15000
        );

        System.out.println(gestion.registrarUnidad(penthouse));

        System.out.println(
                gestion.modificarRecargosPenthouse(
                        "PROY001",
                        "PH001",
                        Double.POSITIVE_INFINITY,
                        15000
                )
        );

        System.out.println("\n=== CANTIDADES FINALES ===");

        System.out.println(
                "Proyectos: " + gestion.getCantidadProyectos()
        );

        System.out.println(
                "Unidades: " + gestion.getCantidadUnidades()
        );

    }
}
