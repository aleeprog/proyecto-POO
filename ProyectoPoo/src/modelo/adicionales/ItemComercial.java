package modelo.adicionales;

import modelo.ventas.AdicionalVendible;
import modelo.ventas.ValidacionException;
import util.Formato;

// Clase base de todo lo que se puede agregar a una venta (RF04).
// Abstracta: siempre es un Adicional o un PaquetePromocional.
// Implementa AdicionalVendible para conectarse con el modulo de ventas (RF05).
public abstract class ItemComercial implements AdicionalVendible {

    private String codigo;
    private String nombre;
    private String codigoProyecto;

    protected ItemComercial(String codigo, String nombre, String codigoProyecto) {
        this.codigo = codigo == null ? "" : codigo.trim();
        this.nombre = nombre == null ? "" : nombre.trim();
        this.codigoProyecto = codigoProyecto == null ? "" : codigoProyecto.trim();
    }

    // Cada subclase calcula su precio a su manera (polimorfismo):
    // el adicional usa su precio unitario y el paquete su precio promocional cerrado.
    @Override
    public abstract double getPrecio();

    // "Adicional" o "Paquete".
    @Override
    public abstract String getTipo();

    @Override
    public abstract int getCantidadDisponible();

    // Texto con el detalle del item para las tablas.
    public abstract String getDetalle();

    // Validaciones comunes; las subclases agregan las suyas.
    public void validar() throws ValidacionException {
        if (codigo.isEmpty()) {
            throw new ValidacionException("El codigo es obligatorio.");
        }
        if (codigo.length() > 10) {
            throw new ValidacionException("El codigo debe tener como maximo 10 caracteres.");
        }
        if (nombre.isEmpty()) {
            throw new ValidacionException("El nombre es obligatorio.");
        }
        if (codigoProyecto.isEmpty()) {
            throw new ValidacionException("Seleccione el proyecto.");
        }
        if (getPrecio() <= 0) {
            throw new ValidacionException("El precio debe ser mayor que cero.");
        }
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public String getCodigoProyecto() {
        return codigoProyecto;
    }

    protected void setNombre(String nombre) {
        this.nombre = nombre == null ? "" : nombre.trim();
    }

    @Override
    public String toString() {
        return "[" + getTipo() + "] " + codigo + " - " + nombre + " " + Formato.moneda(getPrecio());
    }
}
