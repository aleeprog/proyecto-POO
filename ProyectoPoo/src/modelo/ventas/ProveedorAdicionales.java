package modelo.ventas;

// Quien guarda los adicionales y paquetes entrega los de un proyecto
public interface ProveedorAdicionales {

    AdicionalVendible[] listarAdicionales(String codigoProyecto);
}
