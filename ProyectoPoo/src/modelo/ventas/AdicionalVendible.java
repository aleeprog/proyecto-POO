package modelo.ventas;

// Lo que debe tener un adicional o paquete (RF04) para poder agregarse a una venta
// para poder agregarse a una venta.
public interface AdicionalVendible {

    String getCodigo();

    String getNombre();

    // "Adicional" o "Paquete".
    String getTipo();

    String getCodigoProyecto();

    // En un paquete es el precio promocional cerrado.
    double getPrecio();

    int getCantidadDisponible();

    // Descuenta una unidad del stock al incluirse en una venta.
    void reservar();

    // Devuelve una unidad al stock (por ejemplo, si la venta se desiste).
    void liberar();
}
