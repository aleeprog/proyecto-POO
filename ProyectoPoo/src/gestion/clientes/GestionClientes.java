package gestion.clientes;

import modelo.clientes.Cliente;
import modelo.ventas.ValidacionException;

public class GestionClientes {

    private static final int CAPACIDAD_MAXIMA = 200;

    private Cliente[] clientes;
    private int cantidad;

    public GestionClientes() {
        clientes = new Cliente[CAPACIDAD_MAXIMA];
        cantidad = 0;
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

        clientes[indice] = nuevo;
    }

    // Eliminar cliente y recorrer el arreglo
    public void eliminarCliente(String dni) throws ValidacionException {

        int indice = buscarIndice(dni);

        if (indice < 0) {
            throw new ValidacionException(
                    "Seleccione un cliente de la tabla para eliminar.");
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
