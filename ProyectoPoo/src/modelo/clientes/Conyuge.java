package modelo.clientes;

public class Conyuge extends Persona {

    // Constructor
    public Conyuge(String dni, String nombres, String apellidos) {
        super(dni, nombres, apellidos);
    }

    @Override
    public String getDescripcion() {
        return "Conyuge: " + getNombreCompleto() + " (DNI " + dni + ")";
    }
}
