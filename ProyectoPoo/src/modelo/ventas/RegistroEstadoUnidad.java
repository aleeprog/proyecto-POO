package modelo.ventas;

// Permite que la venta actualice el estado de la unidad guardada en el sistema
// (Disponible, Separada, Vendida o Entregada)
public interface RegistroEstadoUnidad {

    void cambiarEstado(String codigoProyecto, String codigoUnidad, String nuevoEstado);
}
