
package gestion.empleados;

import modelo.empleados.Empleado;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.IngenieroResidente;

public class GestionEmpleados {

    // Arreglo de empleados
    private Empleado[] empleados;
    private int cantidad;

    private static final int CAPACIDAD_MAXIMA = 100;

    // Constructor
    public GestionEmpleados() {
        empleados = new Empleado[CAPACIDAD_MAXIMA];
        cantidad = 0;
    }

    // Registrar empleado
    public String registrarEmpleado(Empleado empleado) {

        if (empleado == null) {
            return "El empleado no es valido.";
        }

        if (!datosObligatoriosCompletos(empleado)) {
            return "Todos los campos obligatorios deben completarse.";
        }

        if (cantidad >= empleados.length) {
            return "Se alcanzo el limite de empleados.";
        }

        if (existeDNI(empleado.getDni())) {
            return "Ya existe un empleado con ese DNI.";
        }

        if (existeUsuario(empleado.getUsuario())) {
            return "El nombre de usuario ya esta registrado.";
        }

        empleados[cantidad] = empleado;
        cantidad++;

        return "Empleado registrado correctamente.";
    }

    // Buscar empleado por DNI
    public Empleado buscarEmpleado(String dni) {

        if (!textoValido(dni)) {
            return null;
        }

        for (int i = 0; i < cantidad; i++) {

            if (empleados[i].getDni().trim().equals(dni.trim())) {
                return empleados[i];
            }
        }

        return null;
    }

    // Modificar datos generales de un empleado
    public String modificarEmpleado(
            String dniActual,
            String nuevoDni,
            String nuevosNombres,
            String nuevosApellidos,
            String nuevoUsuario,
            String nuevaContrasena) {

        Empleado empleado = buscarEmpleado(dniActual);

        if (empleado == null) {
            return "No se encontro el empleado.";
        }

        if (!textoValido(nuevoDni)
                || !textoValido(nuevosNombres)
                || !textoValido(nuevosApellidos)
                || !textoValido(nuevoUsuario)
                || !textoValido(nuevaContrasena)) {

            return "Todos los campos son obligatorios.";
        }

        if (!empleado.getDni().equals(nuevoDni.trim())
                && existeDNI(nuevoDni)) {

            return "El nuevo DNI ya esta registrado.";
        }

        if (!empleado.getUsuario().equalsIgnoreCase(nuevoUsuario.trim())
                && existeUsuario(nuevoUsuario)) {

            return "El nuevo usuario ya esta registrado.";
        }

        empleado.setDni(nuevoDni.trim());
        empleado.setNombres(nuevosNombres.trim());
        empleado.setApellidos(nuevosApellidos.trim());
        empleado.setUsuario(nuevoUsuario.trim());
        empleado.setContrasena(nuevaContrasena.trim());

        return "Empleado modificado correctamente.";
    }

    // Modificar rol del empleado
    public String modificarRolEmpleado(
            String dni,
            String nuevoRol,
            String nuevoNumeroCIP,
            String nuevoCodigoProyecto) {

        Empleado empleado = buscarEmpleado(dni);

        if (empleado == null) {
            return "No se encontro el empleado.";
        }

        if (!textoValido(nuevoRol)) {
            return "Debe seleccionar un rol valido.";
        }

        Empleado empleadoActualizado;

        if (nuevoRol.trim().equalsIgnoreCase("Administrador")) {

            empleadoActualizado = new Administrador(
                    empleado.getDni(),
                    empleado.getNombres(),
                    empleado.getApellidos(),
                    empleado.getUsuario(),
                    empleado.getContrasena());

        } else if (nuevoRol.trim().equalsIgnoreCase(
                "Asesor Inmobiliario")) {

            empleadoActualizado = new AsesorInmobiliario(
                    empleado.getDni(),
                    empleado.getNombres(),
                    empleado.getApellidos(),
                    empleado.getUsuario(),
                    empleado.getContrasena());

        } else if (nuevoRol.trim().equalsIgnoreCase(
                "Ingeniero Residente")) {

            if (!textoValido(nuevoNumeroCIP)
                    || !textoValido(nuevoCodigoProyecto)) {

                return "El CIP y el proyecto son obligatorios para el ingeniero residente.";
            }

            empleadoActualizado = new IngenieroResidente(
                    empleado.getDni(),
                    empleado.getNombres(),
                    empleado.getApellidos(),
                    empleado.getUsuario(),
                    empleado.getContrasena(),
                    nuevoNumeroCIP.trim(),
                    nuevoCodigoProyecto.trim());

        } else {
            return "El rol seleccionado no es valido.";
        }

        // Reemplazar el empleado conservando su posicion
        for (int i = 0; i < cantidad; i++) {

            if (empleados[i] == empleado) {
                empleados[i] = empleadoActualizado;
                return "Rol del empleado modificado correctamente.";
            }
        }

        return "No se pudo modificar el rol del empleado.";
    }

    // Modificar datos particulares del ingeniero residente
    public String modificarDatosIngeniero(
            String dni,
            String nuevoNumeroCIP,
            String nuevoCodigoProyecto) {

        Empleado empleado = buscarEmpleado(dni);

        if (empleado == null) {
            return "No se encontro el empleado.";
        }

        if (!(empleado instanceof IngenieroResidente)) {
            return "El empleado no es un ingeniero residente.";
        }

        if (!textoValido(nuevoNumeroCIP)
                || !textoValido(nuevoCodigoProyecto)) {

            return "Todos los campos son obligatorios.";
        }

        IngenieroResidente ingeniero =
                (IngenieroResidente) empleado;

        ingeniero.setNumeroCIP(nuevoNumeroCIP.trim());
        ingeniero.setCodigoProyectoCargo(nuevoCodigoProyecto.trim());

        return "Datos del ingeniero modificados correctamente.";
    }

    // Eliminar empleado por DNI
    public String eliminarEmpleado(String dni) {

        if (!textoValido(dni)) {
            return "Debe ingresar un DNI valido.";
        }

        int posicion = -1;

        for (int i = 0; i < cantidad; i++) {

            if (empleados[i].getDni().trim().equals(dni.trim())) {
                posicion = i;
                break;
            }
        }

        if (posicion == -1) {
            return "No se encontro el empleado.";
        }

        for (int i = posicion; i < cantidad - 1; i++) {
            empleados[i] = empleados[i + 1];
        }

        empleados[cantidad - 1] = null;
        cantidad--;

        return "Empleado eliminado correctamente.";
    }

    // Listar todos los empleados registrados
    public Empleado[] listarEmpleados() {

        Empleado[] lista = new Empleado[cantidad];

        for (int i = 0; i < cantidad; i++) {
            lista[i] = empleados[i];
        }

        return lista;
    }

    // Validar DNI duplicado
    public boolean existeDNI(String dni) {

        if (!textoValido(dni)) {
            return false;
        }

        for (int i = 0; i < cantidad; i++) {

            if (empleados[i].getDni().trim().equals(dni.trim())) {
                return true;
            }
        }

        return false;
    }

    // Validar usuario duplicado
    public boolean existeUsuario(String usuario) {

        if (!textoValido(usuario)) {
            return false;
        }

        for (int i = 0; i < cantidad; i++) {

            if (empleados[i].getUsuario().trim()
                    .equalsIgnoreCase(usuario.trim())) {

                return true;
            }
        }

        return false;
    }

    // Validar campos obligatorios
    private boolean datosObligatoriosCompletos(Empleado empleado) {

        boolean datosBase = textoValido(empleado.getDni())
                && textoValido(empleado.getNombres())
                && textoValido(empleado.getApellidos())
                && textoValido(empleado.getUsuario())
                && textoValido(empleado.getContrasena());

        if (!datosBase) {
            return false;
        }

        if (empleado instanceof IngenieroResidente) {

            IngenieroResidente ingeniero =
                    (IngenieroResidente) empleado;

            return textoValido(ingeniero.getNumeroCIP())
                    && textoValido(
                            ingeniero.getCodigoProyectoCargo());
        }

        return true;
    }

    // Validar texto vacio
    private boolean textoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    // Obtener cantidad de empleados registrados
    public int getCantidad() {
        return cantidad;
    }
}
