package modelo.ventas;

// Excepcion que se lanza cuando no se cumple una regla del negocio
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
