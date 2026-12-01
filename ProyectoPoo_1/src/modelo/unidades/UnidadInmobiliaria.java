
package modelo.unidades;

import modelo.proyectos.Proyecto;

public abstract class UnidadInmobiliaria
        implements CalculablePrecio {

    // Constantes para las vistas
    public static final String VISTA_EXTERIOR = "Exterior";
    public static final String VISTA_INTERIOR = "Interior";

    // Constantes para los estados
    public static final String DISPONIBLE = "Disponible";
    public static final String SEPARADA = "Separada";
    public static final String VENDIDA = "Vendida";
    public static final String ENTREGADA = "Entregada";

    // Atributos comunes
    private String codigo;
    private Proyecto proyecto;
    private int torre;
    private int piso;
    private double areaTechada;
    private double areaLibre;
    private int numeroDormitorios;
    private String vista;
    private double precioBasePorMetroCuadrado;
    private String estado;

    // Constructor vacio
    protected UnidadInmobiliaria() {
    }

    // Constructor completo
    protected UnidadInmobiliaria(
            String codigo,
            Proyecto proyecto,
            int torre,
            int piso,
            double areaTechada,
            double areaLibre,
            int numeroDormitorios,
            String vista,
            double precioBasePorMetroCuadrado,
            String estado) {

        this.codigo = codigo;
        this.proyecto = proyecto;
        this.torre = torre;
        this.piso = piso;
        this.areaTechada = areaTechada;
        this.areaLibre = areaLibre;
        this.numeroDormitorios = numeroDormitorios;
        this.vista = vista;
        this.precioBasePorMetroCuadrado =
                precioBasePorMetroCuadrado;
        this.estado = estado;
    }

    // Obtener codigo
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    // Obtener proyecto
    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    // Obtener torre
    public int getTorre() {
        return torre;
    }

    public void setTorre(int torre) {
        this.torre = torre;
    }

    // Obtener piso
    public int getPiso() {
        return piso;
    }

    public void setPiso(int piso) {
        this.piso = piso;
    }

    // Obtener area techada
    public double getAreaTechada() {
        return areaTechada;
    }

    public void setAreaTechada(double areaTechada) {
        this.areaTechada = areaTechada;
    }

    // Obtener area libre
    public double getAreaLibre() {
        return areaLibre;
    }

    public void setAreaLibre(double areaLibre) {
        this.areaLibre = areaLibre;
    }

    // Obtener numero de dormitorios
    public int getNumeroDormitorios() {
        return numeroDormitorios;
    }

    public void setNumeroDormitorios(int numeroDormitorios) {
        this.numeroDormitorios = numeroDormitorios;
    }

    // Obtener vista
    public String getVista() {
        return vista;
    }

    public void setVista(String vista) {
        this.vista = vista;
    }

    // Obtener precio base por metro cuadrado
    public double getPrecioBasePorMetroCuadrado() {
        return precioBasePorMetroCuadrado;
    }

    public void setPrecioBasePorMetroCuadrado(
            double precioBasePorMetroCuadrado) {

        this.precioBasePorMetroCuadrado =
                precioBasePorMetroCuadrado;
    }

    // Obtener estado
    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Calcular valor del area techada
    protected double calcularValorAreaTechada() {
        return areaTechada * precioBasePorMetroCuadrado;
    }

    // Calcular valor del area libre con un porcentaje
    protected double calcularValorAreaLibre(double porcentaje) {
        return areaLibre * precioBasePorMetroCuadrado * porcentaje;
    }

    // Implementar contrato de calculo de precio
    @Override
    public abstract double calcularPrecio();

    // Obtener tipo de unidad
    public abstract String getTipo();

    // Mostrar informacion de la unidad
    @Override
    public String toString() {

        return "Codigo: " + codigo
                + " | Tipo: " + getTipo()
                + " | Proyecto: "
                + (proyecto != null
                    ? proyecto.getCodigo() : "Sin proyecto")
                + " | Torre: " + torre
                + " | Piso: " + piso
                + " | Estado: " + estado;
    }
}
