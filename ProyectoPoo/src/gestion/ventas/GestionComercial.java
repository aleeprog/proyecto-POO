package gestion.ventas;

import gestion.clientes.GestionClientes;
import modelo.ventas.AdicionalVendible;
import modelo.ventas.ProveedorAdicionales;

// Guarda los datos del area comercial mientras el programa esta abierto.
// Se usa una sola instancia para que no se pierdan al cerrar y abrir ventanas.
public class GestionComercial {

    private static final GestionVentas GESTION_VENTAS = new GestionVentas();
    private static final GestionClientes GESTION_CLIENTES = new GestionClientes(GESTION_VENTAS);
    private static ProveedorAdicionales proveedorAdicionales;

    public static GestionClientes getGestionClientes() {
        return GESTION_CLIENTES;
    }

    public static GestionVentas getGestionVentas() {
        return GESTION_VENTAS;
    }

    // Lo configura el modulo de adicionales y paquetes (RF04)
    public static void setProveedorAdicionales(ProveedorAdicionales proveedor) {
        proveedorAdicionales = proveedor;
    }

    // Adicionales y paquetes disponibles en un proyecto
    public static AdicionalVendible[] listarAdicionales(String codigoProyecto) {
        if (proveedorAdicionales == null) {
            return new AdicionalVendible[0];
        }
        return proveedorAdicionales.listarAdicionales(codigoProyecto);
    }
}
