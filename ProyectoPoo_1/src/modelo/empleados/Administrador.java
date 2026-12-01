package modelo.empleados;

public class Administrador extends Empleado {

    // Constructor
    public Administrador(String dni, String nombres, String apellidos,
                         String usuario, String contrasena) {
        super(dni, nombres, apellidos, usuario, contrasena);
    }

    // Implementacion del metodo abstracto
    @Override
    public String getRol() {
        return "Administrador";
    }
}
