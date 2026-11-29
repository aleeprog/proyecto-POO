
package sistema;

import gestion.proyectos.GestionProyectos;
import modelo.proyectos.Proyecto;
import modelo.unidades.UnidadInmobiliaria;
import modelo.unidades.CalculablePrecio;
import modelo.unidades.Flat;
import modelo.unidades.Duplex;
import modelo.unidades.Penthouse;
import java.time.LocalDate;

public class PruebaGestionProyectos {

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

        System.out.println("=== REGISTRO DE PROYECTO ===");

        System.out.println(gestion.registrarProyecto(proyecto));

        System.out.println(gestion.registrarProyecto(proyecto));

        System.out.println("\n=== REGISTRO DE UNIDADES ===");

        Flat flat = new Flat(
                "FL001", proyecto, 1, 5,
                80, 0, 3,
                UnidadInmobiliaria.VISTA_EXTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                200
        );

        Duplex duplex = new Duplex(
                "DX001", proyecto, 1, 3,
                100, 20, 2,
                UnidadInmobiliaria.VISTA_INTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE
        );

        Penthouse penthouse = new Penthouse(
                "PH001", proyecto, 2, 15,
                120, 40, 3,
                UnidadInmobiliaria.VISTA_EXTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                10000,
                15000
        );

        System.out.println(gestion.registrarUnidad(flat));
        System.out.println(gestion.registrarUnidad(duplex));
        System.out.println(gestion.registrarUnidad(penthouse));

        System.out.println("\n=== VALIDACION DE CODIGOS ===");

        Flat flatDuplicado = new Flat(
                "FL001", proyecto, 1, 4,
                75, 0, 2,
                UnidadInmobiliaria.VISTA_INTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                200
        );

        System.out.println(gestion.registrarUnidad(flatDuplicado));

        System.out.println("\n=== CALCULO DE PRECIOS ===");

        for (UnidadInmobiliaria unidad :
                gestion.listarUnidades()) {

            System.out.println(
                    unidad.getTipo()
                    + " - "
                    + unidad.getCodigo()
                    + " - Precio: S/ "
                    + unidad.calcularPrecio()
            );
        }

        System.out.println("\n=== CALCULO MEDIANTE INTERFAZ ===");

        CalculablePrecio[] unidadesCalculables = {
            flat,
            duplex,
            penthouse
        };

        String[] tipos = {
            "Flat",
            "Duplex",
            "Penthouse"
        };

        for (int i = 0; i < unidadesCalculables.length; i++) {

            CalculablePrecio unidad = unidadesCalculables[i];

            System.out.println(
                    tipos[i]
                    + " - Precio: S/ "
                    + unidad.calcularPrecio()
            );
        }

        System.out.println("\n=== BUSQUEDA DE UNIDAD ===");

        UnidadInmobiliaria encontrada =
                gestion.buscarUnidad("PROY001", "FL001");

        if (encontrada != null) {
            System.out.println("Unidad encontrada: "
                    + encontrada.getCodigo());

            System.out.println("Tipo: "
                    + encontrada.getTipo());
        }

        System.out.println("\n=== MODIFICACION DE UNIDAD ===");

        System.out.println(
                gestion.modificarUnidad(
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
                        UnidadInmobiliaria.DISPONIBLE
                )
        );

        System.out.println(
                gestion.modificarRecargoFlat(
                        "PROY001",
                        "FL002",
                        250
                )
        );

        System.out.println("\n=== MODIFICACION DE PENTHOUSE ===");

        System.out.println(
                gestion.modificarRecargosPenthouse(
                        "PROY001",
                        "PH001",
                        12000,
                        18000
                )
        );

        System.out.println("\n=== LISTADO DE UNIDADES ===");

        UnidadInmobiliaria[] lista =
                gestion.listarUnidadesPorProyecto("PROY001");

        for (UnidadInmobiliaria unidad : lista) {

            System.out.println(
                    unidad.getCodigo()
                    + " - "
                    + unidad.getTipo()
                    + " - S/ "
                    + unidad.calcularPrecio()
            );
        }

        System.out.println("\n=== ELIMINACION DE PROYECTO ===");

        System.out.println(
                gestion.eliminarProyecto("PROY001")
        );

        System.out.println("\n=== ELIMINACION DE UNIDADES ===");

        System.out.println(
                gestion.eliminarUnidad("PROY001", "FL002")
        );

        System.out.println(
                gestion.eliminarUnidad("PROY001", "DX001")
        );

        System.out.println(
                gestion.eliminarUnidad("PROY001", "PH001")
        );

        System.out.println("\n=== ELIMINACION FINAL ===");

        System.out.println(
                gestion.eliminarProyecto("PROY001")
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
