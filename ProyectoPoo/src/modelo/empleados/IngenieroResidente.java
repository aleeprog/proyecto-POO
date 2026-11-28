package modelo.empleados;

public class IngenieroResidente extends Empleado {

    // Atributos propios del ingeniero
    private String numeroCIP;
    private String codigoProyectoCargo;

    // Constructor
    public IngenieroResidente(String dni, String nombres, String apellidos,
                              String usuario, String contrasena,
                              String numeroCIP, String codigoProyectoCargo) {

        super(dni, nombres, apellidos, usuario, contrasena);

        this.numeroCIP = numeroCIP;
        this.codigoProyectoCargo = codigoProyectoCargo;
    }

    // Getters
    public String getNumeroCIP() {
        return numeroCIP;
    }

    public String getCodigoProyectoCargo() {
        return codigoProyectoCargo;
    }

    // Setters
    public void setNumeroCIP(String numeroCIP) {
        this.numeroCIP = numeroCIP;
    }

    public void setCodigoProyectoCargo(String codigoProyectoCargo) {
        this.codigoProyectoCargo = codigoProyectoCargo;
    }

    // Implementacion del metodo abstracto
    @Override
    public String getRol() {
        return "Ingeniero Residente";
    }
}
