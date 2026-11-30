package modelo.clientes;

// Condiciones que cambian segun la modalidad de compra del cliente
public interface CondicionCompra {

    // Precio de la unidad despues del descuento o bono
    double aplicarBeneficio(double precioUnidad);

    // Porcentaje minimo de cuota inicial (0.10 = 10%)
    double getPorcentajeInicialMinimo();

    // Monto que paga el banco (0 si es al contado)
    double montoFinanciadoBanco(double precioVenta);

    // Devuelve null si puede comprar, o el motivo si no puede
    String validarElegibilidad(double precioUnidad);

    // Texto corto con las condiciones
    String describirCondicion();
}
