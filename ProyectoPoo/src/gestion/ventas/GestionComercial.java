package gestion.ventas;

import gestion.clientes.GestionClientes;

// Guarda los datos del area comercial mientras el programa esta abierto.
// Se usa una sola instancia para que no se pierdan al cerrar y abrir ventanas.
public class GestionComercial {

    private static final GestionClientes GESTION_CLIENTES = new GestionClientes();

    public static GestionClientes getGestionClientes() {
        return GESTION_CLIENTES;
    }
}
