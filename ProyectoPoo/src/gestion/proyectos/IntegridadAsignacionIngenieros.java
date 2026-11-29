package gestion.proyectos;

// Define las operaciones necesarias para mantener las asignaciones de ingenieros
public interface IntegridadAsignacionIngenieros {

    boolean tieneIngenierosAsignados(String codigoProyecto);

    void actualizarCodigoProyectoIngenieros(
            String codigoAnterior,
            String nuevoCodigo);
}
