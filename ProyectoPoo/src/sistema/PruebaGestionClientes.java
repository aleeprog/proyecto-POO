package sistema;

import gestion.clientes.GestionClientes;
import modelo.clientes.Cliente;
import modelo.clientes.ClienteContado;
import modelo.clientes.ClienteCreditoHipotecario;
import modelo.clientes.ClienteMivivienda;
import modelo.clientes.Conyuge;
import modelo.ventas.ValidacionException;

public class PruebaGestionClientes {

    public static void main(String[] args) {

        GestionClientes gestion = new GestionClientes();

        System.out.println("=== PRUEBA RF03: GESTION DE CLIENTES ===");

        // Registro de las tres modalidades
        registrar(gestion, new ClienteContado("45871236", "Lucia", "Ramirez Soto",
                "Soltero", null, "987654321", "lucia@correo.com", 25000));
        registrar(gestion, new ClienteCreditoHipotecario("40112233", "Jorge", "Quispe Flores",
                "Casado", new Conyuge("40998877", "Ana", "Torres Vega"),
                "912345678", "jorge@correo.com", 12000, "BCP"));
        registrar(gestion, new ClienteMivivienda("72345678", "Carlos", "Mendoza Rios",
                "Soltero", null, "923456789", "carlos@correo.com", 4500, "Interbank"));

        // Validaciones
        registrar(gestion, new ClienteContado("45871236", "Repetido", "DNI",
                "Soltero", null, "999999999", "x@correo.com", 1000));
        registrar(gestion, new ClienteContado("11111111", "Sin", "Conyuge",
                "Casado", null, "999999999", "x@correo.com", 1000));
        registrar(gestion, new ClienteContado("22222222", "Correo", "Malo",
                "Soltero", null, "999999999", "correo-malo", 1000));

        // Polimorfismo: cada modalidad aplica su beneficio
        System.out.println();
        System.out.println("Precio de una unidad de S/ 400,000 segun modalidad:");
        for (Cliente c : gestion.listarClientes()) {
            System.out.println("- " + c.getModalidad() + ": S/ "
                    + c.aplicarBeneficio(400000) + " | " + c.describirCondicion());
        }

        System.out.println();
        System.out.println("Clientes registrados: " + gestion.getCantidad());
    }

    private static void registrar(GestionClientes gestion, Cliente cliente) {
        try {
            gestion.registrarCliente(cliente);
            System.out.println("[OK] Registrado: " + cliente);
        } catch (ValidacionException e) {
            System.out.println("[RECHAZADO] " + e.getMessage());
        }
    }
}
