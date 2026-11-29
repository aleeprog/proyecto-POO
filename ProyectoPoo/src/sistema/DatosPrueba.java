
package sistema;

import gestion.proyectos.GestionProyectos;
import modelo.proyectos.Proyecto;
import java.time.LocalDate;

public class DatosPrueba {

    // Crear proyectos para las pruebas del sistema
    public static GestionProyectos crearProyectos(String... codigos) {

        GestionProyectos gestion = new GestionProyectos();

        for (String codigo : codigos) {

            gestion.registrarProyecto(new Proyecto(
                    codigo,
                    "Proyecto " + codigo,
                    "Av. Central 100",
                    "Surco",
                    3,
                    15,
                    LocalDate.of(2028, 12, 31)
            ));
        }

        return gestion;
    }
}
