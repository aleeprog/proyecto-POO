package gestion.obra;

import gestion.adicionales.GestionAdicionales;
import gestion.ventas.GestionComercial;

// Guarda los datos de adicionales, obra y postventa mientras el programa esta
// abierto (igual que GestionComercial). Una sola instancia para todo el sistema.
public class GestionOperativa {

    private static final GestionAdicionales GESTION_ADICIONALES =
            new GestionAdicionales(GestionComercial.getGestionVentas());
    private static final GestionObra GESTION_OBRA = new GestionObra();

    // Conecta los adicionales y paquetes (RF04) con la ventana de ventas (RF05).
    static {
        GestionComercial.setProveedorAdicionales(GESTION_ADICIONALES);
    }

    private GestionOperativa() {
    }

    // Se llama al abrir el Dashboard para asegurar que la conexion este hecha.
    public static void inicializar() {
        // El bloque static ya hizo el trabajo al cargar la clase.
    }

    public static GestionAdicionales getGestionAdicionales() {
        return GESTION_ADICIONALES;
    }

    public static GestionObra getGestionObra() {
        return GESTION_OBRA;
    }
}
