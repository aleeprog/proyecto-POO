
package modelo.empleados;

public abstract class Empleado {

    // Atributos
    private String dni;
    private String nombres;
    private String apellidos;
    private String usuario;
    private String contrasena;

    // Constructor
    public Empleado(String dni, String nombres, String apellidos,
                    String usuario, String contrasena) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    // Métodos getters
    public String getDni() {
        return dni;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    // Métodos setters
    public void setDni(String dni) {
        this.dni = dni;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    // Método abstracto
    public abstract String getRol();

    // Método para obtener el nombre completo
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }
}
