package sistema;

import gestion.adicionales.GestionAdicionales;
import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import gestion.obra.GestionObra;
import gestion.proyectos.GestionProyectos;
import gestion.ventas.GestionVentas;
import java.time.LocalDate;
import modelo.adicionales.Adicional;
import modelo.adicionales.PaquetePromocional;
import modelo.clientes.Cliente;
import modelo.clientes.ClienteContado;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.Empleado;
import modelo.empleados.IngenieroResidente;
import modelo.obra.AvanceTorre;
import modelo.obra.ObservacionGarantia;
import modelo.proyectos.Proyecto;
import modelo.reportes.Reporte;
import modelo.reportes.ReporteCarteraMorosa;
import modelo.reportes.ReporteIngresos;
import modelo.reportes.ReporteInventario;
import modelo.reportes.ReporteProductividadAsesores;
import modelo.reportes.ReporteProductividadIngenieros;
import modelo.unidades.Flat;
import modelo.ventas.AdicionalVendible;
import modelo.ventas.Copropietario;
import modelo.ventas.RegistroEstadoUnidad;
import modelo.ventas.Reloj;
import modelo.ventas.ValidacionException;
import modelo.ventas.Venta;

// Prueba de RF04 (adicionales y paquetes), RF06 (avance de obra, entrega y
// postventa) y RF08 (reportes) usando las clases reales de los demas modulos.
public class PruebaAdicionalesObraReportes {

    private static int correctas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) throws Exception {

        // Proyecto con 2 torres y sus unidades (RF02)
        GestionProyectos gestionProyectos = new GestionProyectos();
        gestionProyectos.registrarProyecto(new Proyecto("P001", "Condominio Los Alamos",
                "Av. Primavera 123", "Surco", 2, 15, LocalDate.of(2028, 12, 31)));
        Proyecto p001 = gestionProyectos.buscarProyecto("P001");
        gestionProyectos.registrarUnidad(new Flat("101", p001, 1, 1, 70, 0, 2, "Interior", 4500, "Disponible", 2000));
        gestionProyectos.registrarUnidad(new Flat("102", p001, 1, 1, 70, 0, 2, "Exterior", 4500, "Disponible", 2000));
        gestionProyectos.registrarUnidad(new Flat("201", p001, 2, 2, 80, 0, 3, "Exterior", 4600, "Disponible", 2000));

        // Empleados (RF01)
        GestionEmpleados gestionEmpleados = new GestionEmpleados(gestionProyectos);
        gestionEmpleados.registrarEmpleado(new AsesorInmobiliario("70000001", "Rosa", "Diaz", "asesor1", "Asesor123*"));
        gestionEmpleados.registrarEmpleado(new IngenieroResidente("70000002", "Luis", "Paredes", "ing1",
                "Ingeniero123*", "CIP12345", "P001"));
        SesionEmpleado sesion = new SesionEmpleado(gestionEmpleados, gestionProyectos);
        sesion.iniciarSesion("asesor1", "Asesor123*");

        RegistroEstadoUnidad registro = new RegistroEstadoUnidad() {
            @Override
            public void cambiarEstado(String proyecto, String unidad, String estado) {
                sesion.cambiarEstadoUnidadPorVenta(proyecto, unidad, estado);
            }
        };

        GestionVentas ventas = new GestionVentas();
        GestionAdicionales gestionAdicionales = new GestionAdicionales(ventas);
        GestionObra obra = new GestionObra();

        System.out.println("=== RF04: ADICIONALES Y PAQUETES ===");
        Adicional est = new Adicional("E01", "Estacionamiento sotano 1", "P001", "Estacionamiento", 25000, 3);
        Adicional dep = new Adicional("D01", "Deposito", "P001", "Deposito", 9000, 2);
        gestionAdicionales.registrarAdicional(est);
        gestionAdicionales.registrarAdicional(dep);
        verificar("Se registran 2 adicionales", gestionAdicionales.getCantidadAdicionales() == 2);
        debeFallar("Codigo repetido en el mismo proyecto", () -> gestionAdicionales.registrarAdicional(
                new Adicional("E01", "Otro", "P001", "Estacionamiento", 1000, 1)));
        debeFallar("Precio cero", () -> gestionAdicionales.registrarAdicional(
                new Adicional("X01", "Gratis", "P001", "Otro", 0, 1)));

        PaquetePromocional familia = new PaquetePromocional("PK1", "Pack Familia", "P001", 52000);
        familia.agregarAdicional(est, 2);
        familia.agregarAdicional(dep, 1);
        gestionAdicionales.registrarPaquete(familia);
        verificar("El paquete respeta su precio promocional (no la suma)", familia.getPrecio() == 52000
                && familia.getPrecioRegular() == 59000);
        verificar("Paquetes disponibles segun stock (3 est / 2 = 1)", familia.getCantidadDisponible() == 1);
        PaquetePromocional uno = new PaquetePromocional("PK2", "Pack Solo", "P001", 20000);
        uno.agregarAdicional(dep, 1);
        debeFallar("Un paquete necesita al menos dos adicionales", () -> gestionAdicionales.registrarPaquete(uno));
        verificar("La ventana de ventas recibe adicionales y paquetes del proyecto",
                gestionAdicionales.listarAdicionales("P001").length == 3);

        // Venta con el paquete (RF05 usa los objetos de RF04)
        ClienteContado cliente = new ClienteContado("45871236", "Lucia", "Ramirez Soto", "Soltero", null,
                "987654321", "lucia@correo.com", 80000);
        Cliente lucia = cliente;
        AdicionalVendible[] conPaquete = {familia};
        Venta v1 = ventas.registrarVenta(lucia, sesion.buscarUnidad("P001", "101"), "asesor1",
                new Copropietario[0], 0, conPaquete, 1, 120000, 24, Reloj.hoy(), registro);
        verificar("Vender el paquete descuenta 2 estacionamientos y 1 deposito",
                est.getCantidadDisponible() == 1 && dep.getCantidadDisponible() == 1);
        verificar("Sin stock suficiente el paquete queda en 0", familia.getCantidadDisponible() == 0);
        debeFallar("No se elimina un adicional incluido en un paquete",
                () -> gestionAdicionales.eliminarAdicional("P001", "E01"));
        debeFallar("No se elimina un paquete ya vendido", () -> gestionAdicionales.eliminarPaquete("P001", "PK1"));

        // Pago completo de la venta para poder entregarla
        for (int i = 0; i < v1.getCantidadCuotas(); i++) {
            v1.registrarPago(i, "Boleta", "", "", Reloj.hoy());
        }
        verificar("Venta pagada sin saldo", v1.getSaldoPendiente() <= 0.009);

        System.out.println();
        System.out.println("=== RF06: AVANCE DE OBRA, ENTREGA Y POSTVENTA ===");
        IngenieroResidente ing = (IngenieroResidente) gestionEmpleados.buscarEmpleado("70000002");
        IngenieroResidente ajeno = new IngenieroResidente("70000003", "Ana", "Rojas", "ing2", "x", "CIP999", "P999");
        debeFallar("Un ingeniero de otro proyecto no registra avance",
                () -> obra.registrarAvance(ajeno, p001, 1, "Estructuras", 50, Reloj.hoy()));
        debeFallar("Torre fuera de rango", () -> obra.registrarAvance(ing, p001, 5, "Estructuras", 50, Reloj.hoy()));
        debeFallar("Porcentaje mayor a 100", () -> obra.registrarAvance(ing, p001, 1, "Estructuras", 120, Reloj.hoy()));
        obra.registrarAvance(ing, p001, 1, "Estructuras", 100, Reloj.hoy());
        obra.registrarAvance(ing, p001, 1, "Albanileria", 80, Reloj.hoy());
        verificar("Avance ponderado = 100*0.40 + 80*0.25 = 60%", obra.getAvancePonderado("P001", 1) == 60.0);
        debeFallar("El avance no puede retroceder", () -> obra.registrarAvance(ing, p001, 1, "Albanileria", 50,
                Reloj.hoy()));
        debeFallar("No se entrega con la torre al 60%", () -> obra.entregarUnidad(ing, v1, Reloj.hoy()));
        obra.registrarAvance(ing, p001, 1, "Albanileria", 100, Reloj.hoy());
        obra.registrarAvance(ing, p001, 1, "Instalaciones", 100, Reloj.hoy());
        obra.registrarAvance(ing, p001, 1, "Acabados", 100, Reloj.hoy());
        AvanceTorre t1 = obra.buscarAvanceTorre("P001", 1);
        verificar("Torre 1 al 100%", t1.estaAl100());

        sesion.cerrarSesion();
        sesion.iniciarSesion("ing1", "Ingeniero123*");
        debeFallar("Postventa solo para unidades entregadas", () -> obra.registrarObservacion(ing, v1,
                "Acabados", "Fisura en tarrajeo", Reloj.hoy()));
        obra.entregarUnidad(ing, v1, Reloj.hoy());
        verificar("La venta pasa a Entregada", Venta.ENTREGADA.equals(v1.getEstado()));
        verificar("La unidad real pasa a Entregada",
                "Entregada".equals(gestionProyectos.buscarUnidad("P001", "101").getEstado()));
        debeFallar("Una venta entregada no se vuelve a entregar", () -> obra.entregarUnidad(ing, v1, Reloj.hoy()));

        ObservacionGarantia obs = obra.registrarObservacion(ing, v1, "Instalaciones sanitarias",
                "Filtracion en el lavadero de la cocina", Reloj.hoy());
        verificar("Observacion registrada como Abierta " + obs.getNumeroTexto(), obs.estaAbierta());
        debeFallar("Cerrar sin describir la solucion", () -> obra.cerrarObservacion(ing, obs.getNumero(), "",
                Reloj.hoy()));
        obra.cerrarObservacion(ing, obs.getNumero(), "Se cambio el empalme del desague", Reloj.hoy());
        verificar("Observacion cerrada", !obs.estaAbierta());
        debeFallar("No se cierra dos veces", () -> obra.cerrarObservacion(ing, obs.getNumero(), "Otra",
                Reloj.hoy()));
        System.out.println(obs.generarTexto());

        // Segunda venta que caera en morosidad, para el reporte de cartera morosa
        sesion.cerrarSesion();
        sesion.iniciarSesion("asesor1", "Asesor123*");
        ClienteContado jorge = new ClienteContado("40112233", "Jorge", "Quispe", "Soltero", null, "912345678",
                "jorge@correo.com", 50000);
        AdicionalVendible[] conDeposito = {dep};
        Venta v2 = ventas.registrarVenta(jorge, sesion.buscarUnidad("P001", "201"), "asesor1",
                new Copropietario[0], 0, conDeposito, 1, 80000, 24, Reloj.hoy(), registro);
        v2.registrarPago(0, "Boleta", "", "", Reloj.hoy());
        v2.registrarPago(1, "Boleta", "", "", Reloj.hoy());
        Reloj.avanzarDias(130);
        ventas.actualizarEstados(Reloj.hoy());

        System.out.println();
        System.out.println("=== RF08: REPORTES ===");
        Empleado[] empleados = gestionEmpleados.listarEmpleados();
        Reporte[] reportes = {
            new ReporteInventario(gestionProyectos.listarUnidades(), ""),
            new ReporteProductividadAsesores(empleados, ventas.listar()),
            new ReporteProductividadIngenieros(empleados, gestionProyectos.listarProyectos(), obra),
            new ReporteCarteraMorosa(ventas.listar(), Reloj.hoy()),
            new ReporteIngresos(ventas.listarComprobantes(), ventas.listar(), LocalDate.now().minusDays(1),
                    Reloj.hoy())
        };
        // Polimorfismo: todos los reportes se imprimen con el mismo codigo
        for (Reporte r : reportes) {
            System.out.println(r.generarTexto());
        }
        verificar("Inventario: 1 entregada, 1 vendida, 1 disponible",
                reportes[0].getFilaTotales()[3].equals(1) && reportes[0].getFilaTotales()[5].equals(1)
                && reportes[0].getFilaTotales()[6].equals(1));
        verificar("Productividad: asesor1 con 2 ventas cerradas", reportes[1].generarFilas()[0][2].equals(2));
        verificar("Cartera morosa: 1 cliente moroso", reportes[3].generarFilas().length == 1);
        double cobrado = 0;
        for (int i = 0; i < ventas.listarComprobantes().length; i++) {
            cobrado += ventas.listarComprobantes()[i].getTotal();
        }
        verificar("Ingresos del reporte = total de comprobantes",
                Math.abs(((ReporteIngresos) reportes[4]).getTotalIngresos() - cobrado) < 0.05);

        System.out.println();
        System.out.println("RESULTADO: " + correctas + " pruebas correctas, " + fallidas + " fallidas");
        Reloj.reiniciar();
    }

    interface Accion {
        void ejecutar() throws ValidacionException;
    }

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            correctas++;
            System.out.println("[OK] " + nombre);
        } else {
            fallidas++;
            System.out.println("[FALLA] " + nombre);
        }
    }

    private static void debeFallar(String nombre, Accion accion) {
        try {
            accion.ejecutar();
            fallidas++;
            System.out.println("[FALLA] " + nombre + " (se esperaba un rechazo)");
        } catch (ValidacionException e) {
            correctas++;
            System.out.println("[OK] " + nombre);
            System.out.println("     -> " + e.getMessage());
        }
    }
}
