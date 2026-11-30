package modelo.comprobantes;

// Objetos que se pueden mostrar como documento de texto (comprobantes, estado de cuenta).
public interface Imprimible {

    String generarTexto();
}
