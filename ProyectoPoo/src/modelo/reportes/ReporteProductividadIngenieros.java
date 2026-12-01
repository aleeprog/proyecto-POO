package modelo.reportes;

import modelo.empleados.Empleado;
import modelo.empleados.IngenieroResidente;
import modelo.obra.RegistroAvance;
import modelo.proyectos.Proyecto;
import gestion.obra.GestionObra;
import util.Formato;

// Productividad de los ingenieros: avance de obra registrado por cada ingeniero
// en cada proyecto (cantidad de registros y puntos porcentuales avanzados).
public class ReporteProductividadIngenieros extends Reporte {

    private final Empleado[] empleados;
    private final Proyecto[] proyectos;
    private final GestionObra gestionObra;

    public ReporteProductividadIngenieros(Empleado[] empleados, Proyecto[] proyectos, GestionObra gestionObra) {
        super("Productividad de ingenieros",
                "Avance de obra registrado por cada ingeniero residente en cada proyecto.");
        this.empleados = empleados;
        this.proyectos = proyectos;
        this.gestionObra = gestionObra;
    }

    @Override
    public String[] getColumnas() {
        return new String[]{"Ingeniero", "CIP", "Proyecto", "Registros de avance", "Puntos avanzados",
            "Ultimo registro", "Avance del proyecto"};
    }

    @Override
    public Object[][] generarFilas() {
        RegistroAvance[] registros = gestionObra.listarRegistros("");
        // Pares (usuario, proyecto): los ingenieros registrados con su proyecto
        // y cualquier par que aparezca en el historial de avance.
        String[] usuarios = new String[empleados.length + registros.length];
        String[] codigos = new String[empleados.length + registros.length];
        int n = 0;
        for (Empleado e : empleados) {
            if (e instanceof IngenieroResidente) {
                usuarios[n] = e.getUsuario();
                codigos[n] = ((IngenieroResidente) e).getCodigoProyectoCargo();
                n++;
            }
        }
        for (RegistroAvance r : registros) {
            if (buscarPar(usuarios, codigos, n, r.getUsuarioIngeniero(), r.getCodigoProyecto()) < 0) {
                usuarios[n] = r.getUsuarioIngeniero();
                codigos[n] = r.getCodigoProyecto();
                n++;
            }
        }
        Object[][] filas = new Object[n][];
        for (int i = 0; i < n; i++) {
            int cantidad = 0;
            double puntos = 0;
            RegistroAvance ultimo = null;
            String nombre = null;
            for (RegistroAvance r : registros) {
                if (r.getUsuarioIngeniero().equalsIgnoreCase(usuarios[i])
                        && r.getCodigoProyecto().equalsIgnoreCase(codigos[i])) {
                    cantidad++;
                    puntos += r.getIncremento();
                    if (ultimo == null) {
                        ultimo = r; // la lista viene del mas reciente al mas antiguo
                    }
                    nombre = r.getNombreIngeniero();
                }
            }
            IngenieroResidente ing = buscarIngeniero(usuarios[i]);
            if (ing != null) {
                nombre = ing.getNombreCompleto();
            }
            Proyecto p = buscarProyecto(codigos[i]);
            filas[i] = new Object[]{nombre == null ? usuarios[i] : nombre, ing == null ? "--" : ing.getNumeroCIP(),
                codigos[i], cantidad, Formato.redondear(puntos) + " pts",
                ultimo == null ? "--" : Formato.fecha(ultimo.getFecha()),
                p == null ? "--" : gestionObra.getAvanceProyecto(p) + "%"};
        }
        return filas;
    }

    @Override
    public Object[] getFilaTotales() {
        RegistroAvance[] registros = gestionObra.listarRegistros("");
        double puntos = 0;
        for (RegistroAvance r : registros) {
            puntos += r.getIncremento();
        }
        return new Object[]{"TOTAL", "", "", registros.length, Formato.redondear(puntos) + " pts", "", ""};
    }

    private int buscarPar(String[] usuarios, String[] codigos, int n, String usuario, String codigo) {
        for (int i = 0; i < n; i++) {
            if (usuarios[i].equalsIgnoreCase(usuario) && String.valueOf(codigos[i]).equalsIgnoreCase(codigo)) {
                return i;
            }
        }
        return -1;
    }

    private IngenieroResidente buscarIngeniero(String usuario) {
        for (Empleado e : empleados) {
            if (e instanceof IngenieroResidente && e.getUsuario().equalsIgnoreCase(usuario)) {
                return (IngenieroResidente) e;
            }
        }
        return null;
    }

    private Proyecto buscarProyecto(String codigo) {
        for (Proyecto p : proyectos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }
}
