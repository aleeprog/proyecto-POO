
package gestion.empleados;

import gestion.proyectos.GestionProyectos;
import gestion.proyectos.IntegridadAsignacionIngenieros;
import modelo.empleados.Empleado;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.IngenieroResidente;
import modelo.proyectos.Proyecto;

public class GestionEmpleados implements IntegridadAsignacionIngenieros {

    private Empleado[] empleados;
    private int cantidad;

    private GestionProyectos gestionProyectos;

    private static final int CAPACIDAD_MAXIMA = 100;

    // Constructor sin gestor de proyectos
    public GestionEmpleados() {
        this(null);
    }

    // Constructor con gestor de proyectos
    public GestionEmpleados(GestionProyectos gestionProyectos) {
        empleados = new Empleado[CAPACIDAD_MAXIMA];
        cantidad = 0;
        this.gestionProyectos = gestionProyectos;

        if (gestionProyectos != null) {
            gestionProyectos.vincularIntegridadAsignacionIngenieros(this);
        }
    }

    // Vincular el gestor de proyectos compartido
    public void vincularGestionProyectos(
            GestionProyectos gestionProyectos) {

        if (gestionProyectos == null) {
            return;
        }

        if (this.gestionProyectos != null
                && this.gestionProyectos != gestionProyectos) {

            throw new IllegalArgumentException(
                    "La gestion de empleados ya esta vinculada a otro gestor de proyectos.");
        }

        this.gestionProyectos = gestionProyectos;
        gestionProyectos.vincularIntegridadAsignacionIngenieros(this);
    }

    // Obtener el gestor de proyectos vinculado
    public GestionProyectos getGestionProyectos() {
        return gestionProyectos;
    }

    // Registrar empleado
    public String registrarEmpleado(Empleado empleado) {

        if (empleado == null) {
            return "El empleado no es valido.";
        }

        if (!datosObligatoriosCompletos(empleado)) {
            return "Todos los campos obligatorios deben completarse.";
        }

        Proyecto proyectoIngeniero = null;

        if (empleado instanceof IngenieroResidente) {

            IngenieroResidente ingeniero =
                    (IngenieroResidente) empleado;

            proyectoIngeniero = buscarProyectoValido(
                    ingeniero.getCodigoProyectoCargo());

            if (proyectoIngeniero == null) {
                return mensajeErrorProyectoIngeniero();
            }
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

        if (empleado instanceof IngenieroResidente) {

            IngenieroResidente ingeniero =
                    (IngenieroResidente) empleado;

            ingeniero.setNumeroCIP(ingeniero.getNumeroCIP().trim());
            ingeniero.setCodigoProyectoCargo(
                    proyectoIngeniero.getCodigo());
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

        if (!empleado.getDni().trim().equals(nuevoDni.trim())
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

            Proyecto proyecto = buscarProyectoValido(
                    nuevoCodigoProyecto);

            if (proyecto == null) {
                return mensajeErrorProyectoIngeniero();
            }

            empleadoActualizado = new IngenieroResidente(
                    empleado.getDni(),
                    empleado.getNombres(),
                    empleado.getApellidos(),
                    empleado.getUsuario(),
                    empleado.getContrasena(),
                    nuevoNumeroCIP.trim(),
                    proyecto.getCodigo());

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

        Proyecto proyecto = buscarProyectoValido(nuevoCodigoProyecto);

        if (proyecto == null) {
            return mensajeErrorProyectoIngeniero();
        }

        IngenieroResidente ingeniero =
                (IngenieroResidente) empleado;

        ingeniero.setNumeroCIP(nuevoNumeroCIP.trim());
        ingeniero.setCodigoProyectoCargo(proyecto.getCodigo());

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

    // Buscar un proyecto existente para asignarlo a un ingeniero
    private Proyecto buscarProyectoValido(String codigoProyecto) {

        if (!textoValido(codigoProyecto)
                || gestionProyectos == null) {

            return null;
        }

        return gestionProyectos.buscarProyecto(codigoProyecto.trim());
    }

    // Obtener mensaje de error de validacion del proyecto
    private String mensajeErrorProyectoIngeniero() {

        if (gestionProyectos == null) {
            return "La gestion de proyectos no esta disponible.";
        }

        return "El proyecto asignado al ingeniero no existe.";
    }

    // Validar texto vacio
    private boolean textoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    // Verificar si hay ingenieros asignados a un proyecto
    @Override
    public boolean tieneIngenierosAsignados(String codigoProyecto) {

        if (!textoValido(codigoProyecto)) {
            return false;
        }

        for (int i = 0; i < cantidad; i++) {

            if (empleados[i] instanceof IngenieroResidente) {

                IngenieroResidente ingeniero =
                        (IngenieroResidente) empleados[i];

                String codigoAsignado =
                        ingeniero.getCodigoProyectoCargo();

                if (textoValido(codigoAsignado)
                        && codigoAsignado.trim().equalsIgnoreCase(
                                codigoProyecto.trim())) {

                    return true;
                }
            }
        }

        return false;
    }

    // Actualizar el codigo del proyecto en los ingenieros asignados
    @Override
    public void actualizarCodigoProyectoIngenieros(
            String codigoAnterior,
            String nuevoCodigo) {

        if (!textoValido(codigoAnterior)
                || !textoValido(nuevoCodigo)) {
            return;
        }

        for (int i = 0; i < cantidad; i++) {

            if (empleados[i] instanceof IngenieroResidente) {

                IngenieroResidente ingeniero =
                        (IngenieroResidente) empleados[i];

                String codigoAsignado =
                        ingeniero.getCodigoProyectoCargo();

                if (textoValido(codigoAsignado)
                        && codigoAsignado.trim().equalsIgnoreCase(
                                codigoAnterior.trim())) {

                    ingeniero.setCodigoProyectoCargo(
                            nuevoCodigo.trim());
                }
            }
        }
    }

    // Obtener cantidad de empleados registrados
    public int getCantidad() {
        return cantidad;
    }
}
