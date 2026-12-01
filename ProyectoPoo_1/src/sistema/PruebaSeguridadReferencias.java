package sistema;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import gestion.proyectos.GestionProyectos;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.Empleado;
import modelo.proyectos.Proyecto;
import modelo.unidades.Flat;
import modelo.unidades.UnidadInmobiliaria;
import java.time.LocalDate;

public class PruebaSeguridadReferencias {

    public static void main(String[] args) {

        GestionProyectos gestionProyectos =
                new GestionProyectos();

        GestionEmpleados gestionEmpleados =
                new GestionEmpleados(gestionProyectos);

        gestionEmpleados.registrarEmpleado(
                new Administrador(
                        "11111111", "Carlos", "Perez",
                        "admin", "12345"));

        gestionEmpleados.registrarEmpleado(
                new AsesorInmobiliario(
                        "22222222", "Maria", "Lopez",
                        "asesor", "12345"));

        SesionEmpleado sesion =
                new SesionEmpleado(
                        gestionEmpleados, gestionProyectos);

        System.out.println("=== REGISTRO CON COPIAS ===");

        sesion.iniciarSesion("admin", "12345");

        Proyecto proyectoEntrada = new Proyecto(
                "PROY001",
                "Residencial Original",
                "Av. Principal 100",
                "Surco",
                2,
                10,
                LocalDate.of(2027, 12, 31));

        comprobar(
                "Registro del proyecto",
                sesion.registrarProyecto(proyectoEntrada)
                        .equals("Proyecto registrado correctamente."));

        proyectoEntrada.setNombreCondominio(
                "Cambio externo del proyecto");

        comprobar(
                "El proyecto registrado no cambia desde el objeto externo",
                gestionProyectos.buscarProyecto("PROY001")
                        .getNombreCondominio()
                        .equals("Residencial Original"));

        Flat flatEntrada = new Flat(
                "FL001",
                proyectoEntrada,
                1,
                5,
                80,
                0,
                3,
                UnidadInmobiliaria.VISTA_EXTERIOR,
                5000,
                UnidadInmobiliaria.DISPONIBLE,
                200);

        comprobar(
                "Registro de la unidad",
                sesion.registrarUnidad(flatEntrada)
                        .equals("Unidad inmobiliaria registrada correctamente."));

        flatEntrada.setEstado(UnidadInmobiliaria.VENDIDA);
        flatEntrada.setPrecioBasePorMetroCuadrado(1);
        flatEntrada.setCodigo("FL999");

        comprobar(
                "La unidad registrada no cambia desde el objeto externo",
                gestionProyectos.buscarUnidad("PROY001", "FL001")
                        .getEstado()
                        .equals(UnidadInmobiliaria.DISPONIBLE)
                && gestionProyectos.buscarUnidad("PROY001", "FL001")
                        .getPrecioBasePorMetroCuadrado() == 5000
                && gestionProyectos.buscarUnidad("PROY001", "FL001")
                        .getCodigo().equals("FL001"));

        AsesorInmobiliario asesorEntrada =
                new AsesorInmobiliario(
                        "33333333", "Luis", "Torres",
                        "luis", "12345");

        comprobar(
                "Registro del empleado desde la sesion",
                sesion.registrarEmpleado(asesorEntrada)
                        .equals("Empleado registrado correctamente."));

        asesorEntrada.setNombres("Nombre externo modificado");

        comprobar(
                "El empleado registrado no cambia desde el objeto externo",
                gestionEmpleados.buscarEmpleado("33333333")
                        .getNombres().equals("Luis"));

        Empleado empleadoActual = sesion.getEmpleadoActual();
        empleadoActual.setNombres("Nombre modificado desde la copia");

        comprobar(
                "La copia del empleado actual no modifica el original",
                gestionEmpleados.buscarEmpleado("11111111")
                        .getNombres().equals("Carlos"));

        comprobar(
                "La copia del empleado actual no expone la contrasena",
                empleadoActual.getContrasena() == null);

        sesion.cerrarSesion();

        System.out.println("\n=== CONSULTAS COMO ASESOR ===");

        sesion.iniciarSesion("asesor", "12345");

        Proyecto proyectoConsultado =
                sesion.buscarProyecto("PROY001");

        proyectoConsultado.setNombreCondominio(
                "Cambio realizado desde la consulta");

        comprobar(
                "Buscar proyecto devuelve una copia independiente",
                gestionProyectos.buscarProyecto("PROY001")
                        .getNombreCondominio()
                        .equals("Residencial Original"));

        Proyecto[] proyectosConsultados =
                sesion.listarProyectos();

        proyectosConsultados[0].setDistrito("Distrito modificado");

        comprobar(
                "Listar proyectos devuelve copias independientes",
                gestionProyectos.buscarProyecto("PROY001")
                        .getDistrito().equals("Surco"));

        UnidadInmobiliaria unidadConsultada =
                sesion.buscarUnidad("PROY001", "FL001");

        unidadConsultada.setEstado(UnidadInmobiliaria.ENTREGADA);
        unidadConsultada.setCodigo("FL888");
        unidadConsultada.getProyecto().setCodigo("PROY999");

        comprobar(
                "Buscar unidad devuelve una copia independiente",
                gestionProyectos.buscarUnidad("PROY001", "FL001")
                        .getEstado()
                        .equals(UnidadInmobiliaria.DISPONIBLE)
                && gestionProyectos.buscarUnidad("PROY001", "FL001")
                        .getProyecto().getCodigo().equals("PROY001"));

        UnidadInmobiliaria[] unidadesConsultadas =
                sesion.listarUnidades();

        unidadesConsultadas[0].setCodigo("FL777");

        comprobar(
                "Listar unidades devuelve copias independientes",
                gestionProyectos.buscarUnidad("PROY001", "FL001")
                        != null);

        UnidadInmobiliaria[] unidadesProyecto =
                sesion.listarUnidadesPorProyecto("PROY001");

        unidadesProyecto[0].setEstado(UnidadInmobiliaria.VENDIDA);

        comprobar(
                "Listar unidades por proyecto devuelve copias independientes",
                gestionProyectos.buscarUnidad("PROY001", "FL001")
                        .getEstado()
                        .equals(UnidadInmobiliaria.DISPONIBLE));

        sesion.cerrarSesion();

        System.out.println("\nTodas las pruebas de referencias finalizaron correctamente.");
    }

    // Comprobar el resultado de una prueba
    private static void comprobar(
            String descripcion, boolean condicion) {

        if (!condicion) {
            throw new IllegalStateException(
                    "FALLO: " + descripcion);
        }

        System.out.println("Correcto: " + descripcion);
    }
}
