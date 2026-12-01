package modelo.adicionales;

import modelo.ventas.ValidacionException;
import util.Formato;

// Paquete promocional (RF04): se compone de adicionales existentes del mismo
// proyecto y tiene un precio promocional cerrado. Su precio NO se recalcula a
// partir de los adicionales incluidos.
// Ej.: "Pack Familia" = 2 estacionamientos + 1 deposito.
public class PaquetePromocional extends ItemComercial {

    public static final String TIPO = "Paquete";
    public static final int MAX_ITEMS = 10;

    private final Adicional[] incluidos = new Adicional[MAX_ITEMS];
    private final int[] cantidades = new int[MAX_ITEMS];
    private int cantidadItems;
    private double precioPromocional;
    private int cantidadVendida;

    public PaquetePromocional(String codigo, String nombre, String codigoProyecto, double precioPromocional) {
        super(codigo, nombre, codigoProyecto);
        this.precioPromocional = precioPromocional;
    }

    // Agrega un adicional al paquete; si ya estaba, suma la cantidad.
    public void agregarAdicional(Adicional adicional, int cantidad) throws ValidacionException {
        if (adicional == null) {
            throw new ValidacionException("Seleccione un adicional para el paquete.");
        }
        if (cantidad <= 0) {
            throw new ValidacionException("La cantidad del adicional debe ser mayor que cero.");
        }
        if (!adicional.getCodigoProyecto().equalsIgnoreCase(getCodigoProyecto())) {
            throw new ValidacionException("El adicional '" + adicional.getNombre()
                    + "' no pertenece al proyecto " + getCodigoProyecto() + ".");
        }
        for (int i = 0; i < cantidadItems; i++) {
            if (incluidos[i] == adicional) {
                cantidades[i] += cantidad;
                return;
            }
        }
        if (cantidadItems >= MAX_ITEMS) {
            throw new ValidacionException("Un paquete puede tener como maximo " + MAX_ITEMS + " adicionales.");
        }
        incluidos[cantidadItems] = adicional;
        cantidades[cantidadItems] = cantidad;
        cantidadItems++;
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        int totalUnidades = 0;
        for (int i = 0; i < cantidadItems; i++) {
            totalUnidades += cantidades[i];
        }
        if (totalUnidades < 2) {
            throw new ValidacionException("Un paquete debe incluir al menos dos adicionales.");
        }
    }

    // Precio promocional cerrado (no se suma el de los adicionales).
    @Override
    public double getPrecio() {
        return precioPromocional;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    // Se pueden vender tantos paquetes como alcance el stock de sus adicionales.
    @Override
    public int getCantidadDisponible() {
        if (cantidadItems == 0) {
            return 0;
        }
        int minimo = Integer.MAX_VALUE;
        for (int i = 0; i < cantidadItems; i++) {
            minimo = Math.min(minimo, incluidos[i].getCantidadDisponible() / cantidades[i]);
        }
        return minimo;
    }

    // Al venderse el paquete se descuenta el stock de cada adicional incluido.
    @Override
    public void reservar() {
        for (int i = 0; i < cantidadItems; i++) {
            incluidos[i].reservar(cantidades[i]);
        }
        cantidadVendida++;
    }

    @Override
    public void liberar() {
        for (int i = 0; i < cantidadItems; i++) {
            incluidos[i].liberar(cantidades[i]);
        }
        if (cantidadVendida > 0) {
            cantidadVendida--;
        }
    }

    // Suma de los adicionales por separado (solo informativo, para mostrar el ahorro).
    public double getPrecioRegular() {
        double total = 0;
        for (int i = 0; i < cantidadItems; i++) {
            total += incluidos[i].getPrecio() * cantidades[i];
        }
        return Formato.redondear(total);
    }

    public double getAhorro() {
        return Formato.redondear(getPrecioRegular() - precioPromocional);
    }

    public boolean incluye(Adicional adicional) {
        for (int i = 0; i < cantidadItems; i++) {
            if (incluidos[i] == adicional) {
                return true;
            }
        }
        return false;
    }

    // Verifica si otro paquete tiene exactamente el mismo contenido.
    public boolean mismoContenido(PaquetePromocional otro) {
        if (otro.cantidadItems != cantidadItems) {
            return false;
        }
        for (int i = 0; i < cantidadItems; i++) {
            boolean encontrado = false;
            for (int j = 0; j < otro.cantidadItems; j++) {
                if (otro.incluidos[j] == incluidos[i] && otro.cantidades[j] == cantidades[i]) {
                    encontrado = true;
                }
            }
            if (!encontrado) {
                return false;
            }
        }
        return true;
    }

    // Copia el nombre, el precio y el contenido de otro paquete (al modificar).
    public void actualizarDesde(PaquetePromocional otro) {
        setNombre(otro.getNombre());
        this.precioPromocional = otro.precioPromocional;
        this.cantidadItems = otro.cantidadItems;
        for (int i = 0; i < MAX_ITEMS; i++) {
            incluidos[i] = otro.incluidos[i];
            cantidades[i] = otro.cantidades[i];
        }
    }

    @Override
    public String getDetalle() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cantidadItems; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(cantidades[i]).append(" x ").append(incluidos[i].getNombre());
        }
        return sb.toString();
    }

    public int getCantidadItems() {
        return cantidadItems;
    }

    public Adicional getAdicional(int i) {
        return incluidos[i];
    }

    public int getCantidad(int i) {
        return cantidades[i];
    }

    public int getCantidadVendida() {
        return cantidadVendida;
    }
}
