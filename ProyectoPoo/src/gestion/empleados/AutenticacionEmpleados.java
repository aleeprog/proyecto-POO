package gestion.empleados;

import modelo.empleados.Empleado;

public class AutenticacionEmpleados {

    private final GestionEmpleados gestionEmpleados;

    public AutenticacionEmpleados(GestionEmpleados gestionEmpleados) {
        this.gestionEmpleados = gestionEmpleados;
    }

    // Verifica las credenciales dentro del gestor y recibe una copia sin contraseña.
    public Empleado autenticar(String usuario, String contrasena) {

        if (!textoValido(usuario) || !textoValido(contrasena)
                || gestionEmpleados == null) {
            return null;
        }

        return gestionEmpleados.autenticarEmpleado(usuario, contrasena);
    }

    public boolean validarCredenciales(String usuario, String contrasena) {
        return autenticar(usuario, contrasena) != null;
    }

    private boolean textoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }
}
