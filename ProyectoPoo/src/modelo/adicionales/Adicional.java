package modelo.adicionales;

import modelo.ventas.ValidacionException;

// Adicional que se vende junto con la unidad (RF04):
// estacionamiento, deposito, cocina equipada, closets, mejora de pisos, etc.
public class Adicional extends ItemComercial {

    public static final String TIPO = "Adicional";

    public static final String[] CATEGORIAS = {
        "Estacionamiento", "Deposito", "Cocina equipada", "Closets",
        "Mejora de pisos (porcelanato)", "Otro"
    };

    private String categoria;
    private double precio;
    private int cantidadDisponible;
    private int cantidadVendida;

    public Adicional(String codigo, String nombre, String codigoProyecto, String categoria,
            double precio, int cantidadDisponible) {
        super(codigo, nombre, codigoProyecto);
        this.categoria = categoria;
        this.precio = precio;
        this.cantidadDisponible = cantidadDisponible;
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new ValidacionException("Seleccione la categoria del adicional.");
        }
        if (cantidadDisponible < 0) {
            throw new ValidacionException("La cantidad disponible no puede ser negativa.");
        }
    }

    @Override
    public double getPrecio() {
        return precio;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    // Se llama al incluirlo en una venta (directamente o dentro de un paquete).
    @Override
    public void reservar() {
        reservar(1);
    }

    @Override
    public void liberar() {
        liberar(1);
    }

    // Descuenta varias unidades (un paquete puede traer 2 estacionamientos).
    public void reservar(int cantidad) {
        int real = Math.min(cantidad, cantidadDisponible);
        cantidadDisponible -= real;
        cantidadVendida += real;
    }

    // Devuelve unidades al stock (por ejemplo, si la venta se desiste).
    public void liberar(int cantidad) {
        int real = Math.min(cantidad, cantidadVendida);
        cantidadDisponible += real;
        cantidadVendida -= real;
    }

    // Cambia los datos editables (el codigo y el proyecto no cambian).
    public void actualizar(String nombre, String categoria, double precio, int cantidadDisponible) {
        setNombre(nombre);
        this.categoria = categoria;
        this.precio = precio;
        this.cantidadDisponible = cantidadDisponible;
    }

    @Override
    public String getDetalle() {
        return categoria;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getCantidadVendida() {
        return cantidadVendida;
    }
}
