package sistema;

import gestion.clientes.GestionClientes;
import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import gestion.proyectos.GestionProyectos;
import gestion.ventas.GestionVentas;
import java.time.LocalDate;
import modelo.clientes.Cliente;
import modelo.clientes.ClienteContado;
import modelo.clientes.ClienteCreditoHipotecario;
import modelo.clientes.ClienteMivivienda;
import modelo.clientes.Conyuge;
import modelo.comprobantes.Comprobante;
import modelo.comprobantes.EstadoCuenta;
import modelo.empleados.AsesorInmobiliario;
import modelo.proyectos.Proyecto;
import modelo.unidades.Flat;
import modelo.unidades.Penthouse;
import modelo.unidades.UnidadInmobiliaria;
import modelo.ventas.AdicionalVendible;
import modelo.ventas.Copropietario;
import modelo.ventas.RegistroEstadoUnidad;
import modelo.ventas.Reloj;
import modelo.ventas.ValidacionException;
import modelo.ventas.Venta;

// Prueba de RF05, RF06 y RF07 usando las clases reales de proyectos y unidades
public class PruebaGestionVentas {

    private static int correctas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) throws Exception {

        // Proyecto y unidades reales (RF02)
        GestionProyectos gestionProyectos = new GestionProyectos();
        gestionProyectos.registrarProyecto(new Proyecto("P001", "Condominio Los Alamos",
                "Av. Primavera 123", "Surco", 3, 15, LocalDate.of(2028, 12, 31)));
        gestionProyectos.registrarUnidad(new Flat("701", gestionProyectos.buscarProyecto("P001"),
                1, 7, 85, 0, 3, "Exterior", 4700, "Disponible", 2000));
        gestionProyectos.registrarUnidad(new Flat("1203", gestionProyectos.buscarProyecto("P001"),
                2, 12, 90, 0, 3, "Exterior", 4600, "Disponible", 2000));
        gestionProyectos.registrarUnidad(new Flat("301", gestionProyectos.buscarProyecto("P001"),
                3, 3, 62, 0, 2, "Interior", 4500, "Disponible", 2000));
        gestionProyectos.registrarUnidad(new Penthouse("1501", gestionProyectos.buscarProyecto("P001"),
                2, 15, 160, 60, 4, "Exterior", 5200, "Disponible", 40000, 60000));

        // Sesion de un asesor (RF01, RF09)
        GestionEmpleados gestionEmpleados = new GestionEmpleados(gestionProyectos);
        gestionEmpleados.registrarEmpleado(new AsesorInmobiliario("70000001", "Rosa", "Diaz",
                "asesor1", "Asesor123*"));
        SesionEmpleado sesion = new SesionEmpleado(gestionEmpleados, gestionProyectos);
        System.out.println(sesion.iniciarSesion("asesor1", "Asesor123*"));

        RegistroEstadoUnidad registro = new RegistroEstadoUnidad() {
            @Override
            public void cambiarEstado(String proyecto, String unidad, String estado) {
                sesion.cambiarEstadoUnidadPorVenta(proyecto, unidad, estado);
            }
        };

        // Clientes (RF03)
        GestionVentas ventas = new GestionVentas();
        GestionClientes clientes = new GestionClientes(ventas);
        clientes.registrarCliente(new ClienteContado("45871236", "Lucia", "Ramirez Soto",
                "Soltero", null, "987654321", "lucia@correo.com", 25000));
        clientes.registrarCliente(new ClienteCreditoHipotecario("40112233", "Jorge", "Quispe Flores",
                "Casado", new Conyuge("40998877", "Ana", "Torres Vega"),
                "912345678", "jorge@correo.com", 12000, "BCP"));
        clientes.registrarCliente(new ClienteMivivienda("72345678", "Carlos", "Mendoza Rios",
                "Soltero", null, "923456789", "carlos@correo.com", 4500, "Interbank"));
        Cliente lucia = clientes.buscarCliente("45871236");
        Cliente jorge = clientes.buscarCliente("40112233");
        Cliente carlos = clientes.buscarCliente("72345678");

        UnidadInmobiliaria a701 = sesion.buscarUnidad("P001", "701");
        UnidadInmobiliaria b1203 = sesion.buscarUnidad("P001", "1203");
        UnidadInmobiliaria c301 = sesion.buscarUnidad("P001", "301");
        UnidadInmobiliaria ph1501 = sesion.buscarUnidad("P001", "1501");

        AdicionalPrueba estacionamiento = new AdicionalPrueba("E01", "Estacionamiento", 25000, 1);
        Copropietario[] sinCop = new Copropietario[0];
        AdicionalVendible[] sinAdic = new AdicionalVendible[0];

        System.out.println();
        System.out.println("=== RF05: VALIDACIONES DE LA VENTA ===");
        debeFallar("(c) Cuota mensual mayor al 30% del ingreso", () -> ventas.registrarVenta(lucia, a701,
                "asesor1", sinCop, 0, sinAdic, 0, 150000, 24, Reloj.hoy(), registro));
        debeFallar("(b) Cuota inicial menor al minimo", () -> ventas.registrarVenta(jorge, b1203,
                "asesor1", sinCop, 0, sinAdic, 0, 10000, 12, Reloj.hoy(), registro));
        debeFallar("Mivivienda: unidad supera el valor maximo", () -> ventas.registrarVenta(carlos, ph1501,
                "asesor1", sinCop, 0, sinAdic, 0, 100000, 24, Reloj.hoy(), registro));

        Copropietario[] cop = {new Copropietario("40998877", "Ana", "Torres Vega")};
        AdicionalVendible[] adic = {estacionamiento};
        Venta v1 = ventas.registrarVenta(jorge, b1203, "asesor1", cop, 1, adic, 1,
                60000, 12, Reloj.hoy(), registro);
        verificar("Venta registrada en estado Separada", Venta.SEPARADA.equals(v1.getEstado()));
        verificar("La unidad real del proyecto pasa a Separada",
                "Separada".equals(gestionProyectos.buscarUnidad("P001", "1203").getEstado()));
        verificar("Se descuenta el stock del estacionamiento", estacionamiento.getCantidadDisponible() == 0);

        UnidadInmobiliaria b1203Otra = sesion.buscarUnidad("P001", "1203");
        debeFallar("(a) Unidad ya separada por otro cliente", () -> ventas.registrarVenta(lucia, b1203Otra,
                "asesor1", sinCop, 0, sinAdic, 0, 220000, 24, Reloj.hoy(), registro));
        AdicionalVendible[] adicSinStock = {estacionamiento};
        debeFallar("(d) Adicional sin stock en el proyecto", () -> ventas.registrarVenta(lucia, a701,
                "asesor1", sinCop, 0, adicSinStock, 1, 220000, 24, Reloj.hoy(), registro));

        Venta v2 = ventas.registrarVenta(carlos, c301, "asesor1", sinCop, 0, sinAdic, 0,
                22000, 24, Reloj.hoy(), registro);

        System.out.println();
        System.out.println("=== RF06 / RF07: PAGOS, COMPROBANTES Y ESTADOS ===");
        debeFallar("Pagar la cuota inicial antes que la separacion",
                () -> v1.registrarPago(1, "Boleta", "", "", Reloj.hoy()));
        Comprobante boleta = v1.registrarPago(0, "Boleta", "", "", Reloj.hoy());
        verificar("Boleta con numero correlativo " + boleta.getNumero(), boleta.getNumero().startsWith("B001-"));
        debeFallar("Factura sin RUC", () -> v1.registrarPago(1, "Factura", "", "", Reloj.hoy()));
        Comprobante factura = v1.registrarPago(1, "Factura", "20123456789", "Quispe Inversiones SAC", Reloj.hoy());
        verificar("Factura con numero correlativo " + factura.getNumero(), factura.getNumero().startsWith("F001-"));
        verificar("Al pagar la cuota inicial se firma el contrato", Venta.CONTRATO_FIRMADO.equals(v1.getEstado()));
        verificar("La unidad real pasa a Vendida",
                "Vendida".equals(gestionProyectos.buscarUnidad("P001", "1203").getEstado()));
        System.out.println(factura.generarTexto());

        Reloj.avanzarDias(125);
        ventas.actualizarEstados(Reloj.hoy());
        verificar("Con 3 o mas cuotas vencidas pasa a En Morosidad", Venta.EN_MOROSIDAD.equals(v1.getEstado()));
        verificar("Separacion vencida sin firma pasa a Desistida", Venta.DESISTIDA.equals(v2.getEstado()));
        verificar("La unidad de la venta desistida vuelve a Disponible",
                "Disponible".equals(gestionProyectos.buscarUnidad("P001", "301").getEstado()));
        debeFallar("Una venta Desistida no se puede modificar",
                () -> v2.registrarPago(0, "Boleta", "", "", Reloj.hoy()));

        Comprobante conMora = v1.registrarPago(2, "Boleta", "", "", Reloj.hoy());
        verificar("El pago atrasado cobra interes moratorio", conMora.getInteresMoratorio() > 0);
        v1.registrarPago(3, "Boleta", "", "", Reloj.hoy());
        verificar("Al ponerse al dia vuelve a Contrato Firmado", Venta.CONTRATO_FIRMADO.equals(v1.getEstado()));
        v1.registrarDesembolsoBanco("Boleta", "", "", Reloj.hoy());
        verificar("Se registra el desembolso del banco", v1.isDesembolsoRegistrado());
        debeFallar("No se elimina un cliente con ventas activas", () -> clientes.eliminarCliente("40112233"));

        System.out.println();
        System.out.println(new EstadoCuenta(v1, Reloj.hoy()).generarTexto());
        System.out.println("Historial del contrato " + v1.getNroContratoTexto() + ":");
        for (int i = 0; i < v1.getCantidadHistorial(); i++) {
            System.out.println("  " + v1.getHistorial(i));
        }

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

    // Adicional sencillo solo para la prueba (el real es parte de RF04)
    private static class AdicionalPrueba implements AdicionalVendible {

        private final String codigo;
        private final String nombre;
        private final double precio;
        private int cantidad;

        AdicionalPrueba(String codigo, String nombre, double precio, int cantidad) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.precio = precio;
            this.cantidad = cantidad;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getNombre() {
            return nombre;
        }

        public String getTipo() {
            return "Adicional";
        }

        public String getCodigoProyecto() {
            return "P001";
        }

        public double getPrecio() {
            return precio;
        }

        public int getCantidadDisponible() {
            return cantidad;
        }

        public void reservar() {
            cantidad--;
        }

        public void liberar() {
            cantidad++;
        }
    }
}
