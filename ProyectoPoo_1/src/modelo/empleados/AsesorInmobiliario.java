package modelo.empleados;

public class AsesorInmobiliario extends Empleado {

    // Constructor
    public AsesorInmobiliario(String dni, String nombres, String apellidos,
                              String usuario, String contrasena) {
        super(dni, nombres, apellidos, usuario, contrasena);
    }

    // Implementacion del metodo abstracto
    @Override
    public String getRol() {
        return "Asesor Inmobiliario";
    }
}
