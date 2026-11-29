package gestion.empleados;

import modelo.empleados.Empleado;

public class AutenticacionEmpleados {

    private GestionEmpleados gestionEmpleados;

    // Constructor
    public AutenticacionEmpleados(
            GestionEmpleados gestionEmpleados) {

        this.gestionEmpleados = gestionEmpleados;
    }

    // Autenticar empleado
    public Empleado autenticar(
            String usuario, String contrasena) {

        if (!textoValido(usuario)
                || !textoValido(contrasena)
                || gestionEmpleados == null) {

            return null;
        }

        Empleado[] empleados =
                gestionEmpleados.listarEmpleados();

        for (Empleado empleado : empleados) {

            if (empleado != null
                    && empleado.getUsuario() != null
                    && empleado.getContrasena() != null
                    && empleado.getUsuario().trim()
                            .equalsIgnoreCase(usuario.trim())
                    && empleado.getContrasena()
                            .equals(contrasena)) {

                return empleado;
            }
        }

        return null;
    }

    // Validar credenciales
    public boolean validarCredenciales(
            String usuario, String contrasena) {

        return autenticar(usuario, contrasena) != null;
    }

    // Validar texto
    private boolean textoValido(String texto) {

        return texto != null && !texto.trim().isEmpty();
    }
}
