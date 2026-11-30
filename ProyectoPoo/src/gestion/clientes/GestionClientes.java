package gestion.clientes;

import gestion.ventas.GestionVentas;
import modelo.clientes.Cliente;
import modelo.ventas.ValidacionException;

public class GestionClientes {

    private static final int CAPACIDAD_MAXIMA = 200;

    private Cliente[] clientes;
    private int cantidad;
    private GestionVentas gestionVentas;

    public GestionClientes() {
        this(null);
    }

    // Se vincula con las ventas para no borrar clientes que ya compraron
    public GestionClientes(GestionVentas gestionVentas) {
        clientes = new Cliente[CAPACIDAD_MAXIMA];
        cantidad = 0;
        this.gestionVentas = gestionVentas;
    }

    // Registrar cliente validando DNI unico
    public void registrarCliente(Cliente cliente) throws ValidacionException {

        cliente.validar();

        if (buscarIndice(cliente.getDni()) >= 0) {
            throw new ValidacionException(
                    "Ya existe un cliente con DNI " + cliente.getDni() + ".");
        }

        if (cantidad >= CAPACIDAD_MAXIMA) {
            throw new ValidacionException(
                    "Se alcanzo el maximo de " + CAPACIDAD_MAXIMA + " clientes.");
        }

        clientes[cantidad] = cliente;
        cantidad++;
    }

    // Modificar cliente (puede cambiar de modalidad)
    public void modificarCliente(String dniOriginal, Cliente nuevo)
            throws ValidacionException {

        int indice = buscarIndice(dniOriginal);

        if (indice < 0) {
            throw new ValidacionException(
                    "Seleccione un cliente de la tabla para modificar.");
        }

        nuevo.validar();

        if (!dniOriginal.equals(nuevo.getDni())
                && buscarIndice(nuevo.getDni()) >= 0) {
            throw new ValidacionException(
                    "Ya existe otro cliente con DNI " + nuevo.getDni() + ".");
        }

        Cliente actual = clientes[indice];
        boolean cambiaDni = !dniOriginal.equals(nuevo.getDni());
        boolean cambiaModalidad = actual.getClass() != nuevo.getClass();

        // Si ya tiene ventas, se actualiza el mismo objeto que usan sus ventas
        if (gestionVentas != null && gestionVentas.tieneVentas(dniOriginal)) {
            if (cambiaDni || cambiaModalidad) {
                throw new ValidacionException(
                        "El cliente ya tiene ventas registradas: no se puede "
                        + "cambiar su DNI ni su modalidad de compra.");
            }
            actual.actualizarDatos(nuevo);
            return;
        }

        clientes[indice] = nuevo;
    }

    // Eliminar cliente y recorrer el arreglo
    public void eliminarCliente(String dni) throws ValidacionException {

        int indice = buscarIndice(dni);

        if (indice < 0) {
            throw new ValidacionException(
                    "Seleccione un cliente de la tabla para eliminar.");
        }

        if (gestionVentas != null && gestionVentas.tieneVentasActivas(dni)) {
            throw new ValidacionException(
                    "No se puede eliminar: el cliente tiene ventas activas.");
        }

        for (int i = indice; i < cantidad - 1; i++) {
            clientes[i] = clientes[i + 1];
        }

        clientes[cantidad - 1] = null;
        cantidad--;
    }

    // Buscar cliente por DNI
    public Cliente buscarCliente(String dni) {
        int indice = buscarIndice(dni);
        if (indice < 0) {
            return null;
        }
        return clientes[indice];
    }

    // Buscar posicion del cliente en el arreglo
    private int buscarIndice(String dni) {
        for (int i = 0; i < cantidad; i++) {
            if (clientes[i].getDni().equals(dni)) {
                return i;
            }
        }
        return -1;
    }

    // Buscar por DNI, nombre o modalidad (texto vacio = todos)
    public Cliente[] buscarClientes(String texto) {

        String filtro = "";
        if (texto != null) {
            filtro = texto.trim().toLowerCase();
        }

        Cliente[] temporal = new Cliente[cantidad];
        int encontrados = 0;

        for (int i = 0; i < cantidad; i++) {
            Cliente c = clientes[i];
            String datos = (c.getDni() + " " + c.getNombreCompleto()
                    + " " + c.getModalidad()).toLowerCase();

            if (filtro.isEmpty() || datos.contains(filtro)) {
                temporal[encontrados] = c;
                encontrados++;
            }
        }

        Cliente[] resultado = new Cliente[encontrados];
        for (int i = 0; i < encontrados; i++) {
            resultado[i] = temporal[i];
        }
        return resultado;
    }

    // Listar todos los clientes
    public Cliente[] listarClientes() {
        return buscarClientes("");
    }

    public int getCantidad() {
        return cantidad;
    }
}
