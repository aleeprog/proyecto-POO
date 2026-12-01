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

    public GestionEmpleados() {
        this(null);
    }

    public GestionEmpleados(GestionProyectos gestionProyectos) {
        empleados = new Empleado[CAPACIDAD_MAXIMA];
        cantidad = 0;
        this.gestionProyectos = gestionProyectos;

        if (gestionProyectos != null) {
            gestionProyectos.vincularIntegridadAsignacionIngenieros(this);
        }
    }

    // Vincula una sola instancia compartida del gestor de proyectos.
    public void vincularGestionProyectos(GestionProyectos gestionProyectos) {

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

    // Se conserva para compatibilidad con la construccion de SesionEmpleado
    // y con las pruebas de integracion entre ambos gestores.
    public GestionProyectos getGestionProyectos() {
        return gestionProyectos;
    }

    // Registra una copia independiente del empleado recibido.
    public String registrarEmpleado(Empleado empleado) {

        if (empleado == null || !tipoEmpleadoValido(empleado)) {
            return "El empleado no es valido.";
        }

        if (!datosObligatoriosCompletos(empleado)) {
            return "Todos los campos obligatorios deben completarse.";
        }

        Proyecto proyectoIngeniero = null;

        if (empleado instanceof IngenieroResidente) {
            IngenieroResidente ingenieroEntrada =
                    (IngenieroResidente) empleado;
            proyectoIngeniero = buscarProyectoValido(
                    ingenieroEntrada.getCodigoProyectoCargo());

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

        Empleado copia = copiarEmpleado(empleado, true);
        if (copia == null) {
            return "El empleado no es valido.";
        }

        normalizarEmpleado(copia);

        if (copia instanceof IngenieroResidente) {
            IngenieroResidente ingeniero = (IngenieroResidente) copia;
            ingeniero.setCodigoProyectoCargo(proyectoIngeniero.getCodigo());
        }

        empleados[cantidad] = copia;
        cantidad++;

        return "Empleado registrado correctamente.";
    }

    // Devuelve una copia sin contraseña para consultas externas.
    public Empleado buscarEmpleado(String dni) {
        return copiarEmpleado(buscarEmpleadoInterno(dni), false);
    }

    // Busca la referencia interna; se mantiene privada para impedir su exposición.
    private Empleado buscarEmpleadoInterno(String dni) {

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

    // Autenticación interna: compara credenciales y devuelve una copia sin contraseña.
    Empleado autenticarEmpleado(String usuario, String contrasena) {

        if (!textoValido(usuario) || !textoValido(contrasena)) {
            return null;
        }

        for (int i = 0; i < cantidad; i++) {
            Empleado empleado = empleados[i];

            if (empleado.getUsuario() != null
                    && empleado.getContrasena() != null
                    && empleado.getUsuario().trim().equalsIgnoreCase(
                            usuario.trim())
                    && empleado.getContrasena().equals(contrasena)) {
                return copiarEmpleado(empleado, false);
            }
        }

        return null;
    }

    // Modifica los datos generales del registro interno.
    public String modificarEmpleado(
            String dniActual,
            String nuevoDni,
            String nuevosNombres,
            String nuevosApellidos,
            String nuevoUsuario,
            String nuevaContrasena) {

        Empleado empleado = buscarEmpleadoInterno(dniActual);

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

    // Cambia el tipo concreto del empleado sin exponer ni reemplazar referencias externas.
    public String modificarRolEmpleado(
            String dni,
            String nuevoRol,
            String nuevoNumeroCIP,
            String nuevoCodigoProyecto) {

        Empleado empleado = buscarEmpleadoInterno(dni);

        if (empleado == null) {
            return "No se encontro el empleado.";
        }

        if (!textoValido(nuevoRol)) {
            return "Debe seleccionar un rol valido.";
        }

        Empleado empleadoActualizado;
        String rol = nuevoRol.trim();

        if (rol.equalsIgnoreCase("Administrador")) {
            empleadoActualizado = new Administrador(
                    empleado.getDni(), empleado.getNombres(),
                    empleado.getApellidos(), empleado.getUsuario(),
                    empleado.getContrasena());

        } else if (rol.equalsIgnoreCase("Asesor Inmobiliario")) {
            empleadoActualizado = new AsesorInmobiliario(
                    empleado.getDni(), empleado.getNombres(),
                    empleado.getApellidos(), empleado.getUsuario(),
                    empleado.getContrasena());

        } else if (rol.equalsIgnoreCase("Ingeniero Residente")) {

            if (!textoValido(nuevoNumeroCIP)
                    || !textoValido(nuevoCodigoProyecto)) {
                return "El CIP y el proyecto son obligatorios para el ingeniero residente.";
            }

            Proyecto proyecto = buscarProyectoValido(nuevoCodigoProyecto);
            if (proyecto == null) {
                return mensajeErrorProyectoIngeniero();
            }

            empleadoActualizado = new IngenieroResidente(
                    empleado.getDni(), empleado.getNombres(),
                    empleado.getApellidos(), empleado.getUsuario(),
                    empleado.getContrasena(), nuevoNumeroCIP.trim(),
                    proyecto.getCodigo());

        } else {
            return "El rol seleccionado no es valido.";
        }

        int posicion = buscarPosicionEmpleado(empleado);
        if (posicion == -1) {
            return "No se pudo modificar el rol del empleado.";
        }

        empleados[posicion] = empleadoActualizado;
        return "Rol del empleado modificado correctamente.";
    }

    // Modifica los datos particulares de un ingeniero residente.
    public String modificarDatosIngeniero(
            String dni,
            String nuevoNumeroCIP,
            String nuevoCodigoProyecto) {

        Empleado empleado = buscarEmpleadoInterno(dni);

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

        IngenieroResidente ingeniero = (IngenieroResidente) empleado;
        ingeniero.setNumeroCIP(nuevoNumeroCIP.trim());
        ingeniero.setCodigoProyectoCargo(proyecto.getCodigo());

        return "Datos del ingeniero modificados correctamente.";
    }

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

    // Devuelve copias independientes sin contraseñas.
    public Empleado[] listarEmpleados() {

        Empleado[] lista = new Empleado[cantidad];
        for (int i = 0; i < cantidad; i++) {
            lista[i] = copiarEmpleado(empleados[i], false);
        }
        return lista;
    }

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

    public boolean existeUsuario(String usuario) {

        if (!textoValido(usuario)) {
            return false;
        }

        for (int i = 0; i < cantidad; i++) {
            if (empleados[i].getUsuario().trim().equalsIgnoreCase(
                    usuario.trim())) {
                return true;
            }
        }
        return false;
    }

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
            IngenieroResidente ingeniero = (IngenieroResidente) empleado;
            return textoValido(ingeniero.getNumeroCIP())
                    && textoValido(ingeniero.getCodigoProyectoCargo());
        }

        return true;
    }

    private boolean tipoEmpleadoValido(Empleado empleado) {
        return empleado instanceof Administrador
                || empleado instanceof AsesorInmobiliario
                || empleado instanceof IngenieroResidente;
    }

    private Empleado copiarEmpleado(
            Empleado original, boolean incluirContrasena) {

        if (original == null) {
            return null;
        }

        String contrasena = incluirContrasena
                ? original.getContrasena() : null;

        if (original instanceof Administrador) {
            return new Administrador(
                    original.getDni(), original.getNombres(),
                    original.getApellidos(), original.getUsuario(),
                    contrasena);
        }

        if (original instanceof AsesorInmobiliario) {
            return new AsesorInmobiliario(
                    original.getDni(), original.getNombres(),
                    original.getApellidos(), original.getUsuario(),
                    contrasena);
        }

        if (original instanceof IngenieroResidente) {
            IngenieroResidente ingeniero = (IngenieroResidente) original;
            return new IngenieroResidente(
                    original.getDni(), original.getNombres(),
                    original.getApellidos(), original.getUsuario(),
                    contrasena, ingeniero.getNumeroCIP(),
                    ingeniero.getCodigoProyectoCargo());
        }

        return null;
    }

    private void normalizarEmpleado(Empleado empleado) {
        empleado.setDni(empleado.getDni().trim());
        empleado.setNombres(empleado.getNombres().trim());
        empleado.setApellidos(empleado.getApellidos().trim());
        empleado.setUsuario(empleado.getUsuario().trim());
        empleado.setContrasena(empleado.getContrasena().trim());

        if (empleado instanceof IngenieroResidente) {
            IngenieroResidente ingeniero = (IngenieroResidente) empleado;
            ingeniero.setNumeroCIP(ingeniero.getNumeroCIP().trim());
            ingeniero.setCodigoProyectoCargo(
                    ingeniero.getCodigoProyectoCargo().trim());
        }
    }

    private int buscarPosicionEmpleado(Empleado empleado) {
        for (int i = 0; i < cantidad; i++) {
            if (empleados[i] == empleado) {
                return i;
            }
        }
        return -1;
    }

    private Proyecto buscarProyectoValido(String codigoProyecto) {
        if (!textoValido(codigoProyecto) || gestionProyectos == null) {
            return null;
        }
        return gestionProyectos.buscarProyecto(codigoProyecto.trim());
    }

    private String mensajeErrorProyectoIngeniero() {
        if (gestionProyectos == null) {
            return "La gestion de proyectos no esta disponible.";
        }
        return "El proyecto asignado al ingeniero no existe.";
    }

    private boolean textoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    @Override
    public boolean tieneIngenierosAsignados(String codigoProyecto) {

        if (!textoValido(codigoProyecto)) {
            return false;
        }

        for (int i = 0; i < cantidad; i++) {
            if (empleados[i] instanceof IngenieroResidente) {
                IngenieroResidente ingeniero =
                        (IngenieroResidente) empleados[i];

                if (textoValido(ingeniero.getCodigoProyectoCargo())
                        && ingeniero.getCodigoProyectoCargo().trim()
                                .equalsIgnoreCase(codigoProyecto.trim())) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void actualizarCodigoProyectoIngenieros(
            String codigoAnterior, String nuevoCodigo) {

        if (!textoValido(codigoAnterior) || !textoValido(nuevoCodigo)) {
            return;
        }

        for (int i = 0; i < cantidad; i++) {
            if (empleados[i] instanceof IngenieroResidente) {
                IngenieroResidente ingeniero =
                        (IngenieroResidente) empleados[i];

                if (textoValido(ingeniero.getCodigoProyectoCargo())
                        && ingeniero.getCodigoProyectoCargo().trim()
                                .equalsIgnoreCase(codigoAnterior.trim())) {
                    ingeniero.setCodigoProyectoCargo(nuevoCodigo.trim());
                }
            }
        }
    }

    public int getCantidad() {
        return cantidad;
    }
}
