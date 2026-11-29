package modelo.proyectos;

import java.time.LocalDate;

public class Proyecto {

    private String codigo;
    private String nombreCondominio;
    private String direccion;
    private String distrito;
    private int cantidadTorres;
    private int cantidadPisos;
    private LocalDate fechaEstimadaEntrega;

    // Constructor vacio
    public Proyecto() {
    }

    // Constructor completo
    public Proyecto(String codigo, String nombreCondominio,
                    String direccion, String distrito,
                    int cantidadTorres, int cantidadPisos,
                    LocalDate fechaEstimadaEntrega) {

        this.codigo = codigo;
        this.nombreCondominio = nombreCondominio;
        this.direccion = direccion;
        this.distrito = distrito;
        this.cantidadTorres = cantidadTorres;
        this.cantidadPisos = cantidadPisos;
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombreCondominio() {
        return nombreCondominio;
    }

    public void setNombreCondominio(String nombreCondominio) {
        this.nombreCondominio = nombreCondominio;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getDistrito() {
        return distrito;
    }

    public void setDistrito(String distrito) {
        this.distrito = distrito;
    }

    public int getCantidadTorres() {
        return cantidadTorres;
    }

    public void setCantidadTorres(int cantidadTorres) {
        this.cantidadTorres = cantidadTorres;
    }

    public int getCantidadPisos() {
        return cantidadPisos;
    }

    public void setCantidadPisos(int cantidadPisos) {
        this.cantidadPisos = cantidadPisos;
    }

    public LocalDate getFechaEstimadaEntrega() {
        return fechaEstimadaEntrega;
    }

    public void setFechaEstimadaEntrega(LocalDate fechaEstimadaEntrega) {
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombreCondominio
                + " - " + distrito;
    }
}
