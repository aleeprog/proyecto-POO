package modelo.ventas;

import modelo.clientes.Persona;

// Persona que compra la unidad junto con el cliente titular (RF05).
public class Copropietario extends Persona {

    public Copropietario(String dni, String nombres, String apellidos) {
        super(dni, nombres, apellidos);
    }

    public void validar() throws ValidacionException {
        if (!esDniValido(dni)) {
            throw new ValidacionException("El DNI del copropietario debe tener 8 digitos.");
        }
        if (estaVacio(nombres) || estaVacio(apellidos)) {
            throw new ValidacionException("Ingrese nombres y apellidos del copropietario.");
        }
    }

    @Override
    public String getDescripcion() {
        return "Copropietario: " + getNombreCompleto() + " (DNI " + dni + ")";
    }

    @Override
    public String toString() {
        return dni + " - " + getNombreCompleto();
    }
}
