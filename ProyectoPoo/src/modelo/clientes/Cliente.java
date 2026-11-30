package modelo.clientes;


import modelo.ventas.ValidacionException;
import util.Formato;

// Cliente de la inmobiliaria (RF03). Es abstracta: no existe un cliente "generico",
// siempre es Contado, Credito Hipotecario o Credito Mivivienda. Cada subclase
// implementa las condiciones de compra de CondicionCompra a su manera.
public abstract class Cliente extends Persona implements CondicionCompra {

    public static final String[] ESTADOS_CIVILES = {"Soltero", "Casado", "Conviviente", "Divorciado", "Viudo"};
    public static final String[] MODALIDADES = {
        ClienteContado.MODALIDAD, ClienteCreditoHipotecario.MODALIDAD, ClienteMivivienda.MODALIDAD
    };

    private String estadoCivil;
    private Conyuge conyuge;
    private String telefono;
    private String correo;
    private double ingresoMensualFamiliar;

    public Cliente(String dni, String nombres, String apellidos, String estadoCivil, Conyuge conyuge,
            String telefono, String correo, double ingresoMensualFamiliar) {
        super(dni, nombres, apellidos);
        this.estadoCivil = estadoCivil;
        this.conyuge = conyuge;
        this.telefono = telefono;
        this.correo = correo;
        this.ingresoMensualFamiliar = ingresoMensualFamiliar;
    }

    // Contado, Credito Hipotecario o Credito Mivivienda.
    public abstract String getModalidad();

    // Cuota inicial minima en soles; usa el porcentaje propio de cada modalidad.
    public double cuotaInicialMinima(double precioVenta) {
        return Formato.redondear(precioVenta * getPorcentajeInicialMinimo());
    }

    public double getBeneficio(double precioUnidad) {
        return Formato.redondear(precioUnidad - aplicarBeneficio(precioUnidad));
    }

    public boolean requiereConyuge() {
        return "Casado".equals(estadoCivil) || "Conviviente".equals(estadoCivil);
    }

    // Valida campos obligatorios. Las subclases pueden agregar sus propias reglas.
    public void validar() throws ValidacionException {
        if (!esDniValido(dni)) {
            throw new ValidacionException("El DNI debe tener exactamente 8 digitos.");
        }
        if (estaVacio(nombres)) {
            throw new ValidacionException("Los nombres son obligatorios.");
        }
        if (estaVacio(apellidos)) {
            throw new ValidacionException("Los apellidos son obligatorios.");
        }
        if (estaVacio(estadoCivil)) {
            throw new ValidacionException("Seleccione el estado civil.");
        }
        if (requiereConyuge()) {
            if (conyuge == null || !esDniValido(conyuge.getDni())) {
                throw new ValidacionException("Para estado civil " + estadoCivil
                        + " ingrese el DNI del conyuge (8 digitos).");
            }
            if (estaVacio(conyuge.getNombres()) || estaVacio(conyuge.getApellidos())) {
                throw new ValidacionException("Ingrese nombres y apellidos del conyuge.");
            }
            if (conyuge.getDni().equals(dni)) {
                throw new ValidacionException("El DNI del conyuge no puede ser igual al del cliente.");
            }
        }
        if (telefono == null || !telefono.matches("\\d{9}")) {
            throw new ValidacionException("El telefono debe tener 9 digitos.");
        }
        if (correo == null || !correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new ValidacionException("El correo electronico no es valido.");
        }
        if (ingresoMensualFamiliar <= 0) {
            throw new ValidacionException("El ingreso mensual familiar debe ser mayor a cero.");
        }
    }

    // Copia los datos editables de otro cliente del mismo tipo (usado al modificar).
    public void actualizarDatos(Cliente otro) {
        this.nombres = otro.nombres;
        this.apellidos = otro.apellidos;
        this.estadoCivil = otro.estadoCivil;
        this.conyuge = otro.conyuge;
        this.telefono = otro.telefono;
        this.correo = otro.correo;
        this.ingresoMensualFamiliar = otro.ingresoMensualFamiliar;
    }

    @Override
    public String getDescripcion() {
        return "Cliente " + getModalidad() + ": " + getNombreCompleto();
    }

    public String getEstadoCivil() {
        return estadoCivil;
    }

    public Conyuge getConyuge() {
        return requiereConyuge() ? conyuge : null;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public double getIngresoMensualFamiliar() {
        return ingresoMensualFamiliar;
    }

    @Override
    public String toString() {
        return dni + " - " + getNombreCompleto() + " (" + getModalidad() + ")";
    }
}
