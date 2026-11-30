package modelo.clientes;

public abstract class Persona {

    // Atributos comunes
    protected String dni;
    protected String nombres;
    protected String apellidos;

    // Constructor
    public Persona(String dni, String nombres, String apellidos) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    // Obtener nombre completo
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    // Cada tipo de persona se describe diferente
    public abstract String getDescripcion();

    // Validar que el DNI tenga 8 digitos
    protected static boolean esDniValido(String dni) {
        return dni != null && dni.matches("\\d{8}");
    }

    // Validar que un texto no este vacio
    protected static boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
