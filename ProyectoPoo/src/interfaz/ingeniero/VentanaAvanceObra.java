package interfaz.ingeniero;

import gestion.empleados.SesionEmpleado;
import gestion.obra.GestionObra;
import gestion.obra.GestionOperativa;
import interfaz.asesor.Estilo;
import interfaz.asesor.Formulario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.empleados.IngenieroResidente;
import modelo.obra.AvanceTorre;
import modelo.obra.Partida;
import modelo.obra.RegistroAvance;
import modelo.proyectos.Proyecto;
import modelo.ventas.Reloj;
import modelo.ventas.ValidacionException;
import util.Formato;

// RF06 - El Ingeniero Residente registra el % de avance de cada partida de las
// torres de su proyecto y el sistema calcula el avance ponderado de cada torre.
public class VentanaAvanceObra extends JFrame {

    private final GestionObra gestion = GestionOperativa.getGestionObra();
    private final IngenieroResidente ingeniero;
    private final Proyecto proyecto;

    private final JComboBox<Integer> cboTorre = Estilo.combo();
    private final JComboBox<String> cboPartida = Estilo.combo();
    private final JTextField txtPorcentaje = Estilo.campo();
    private final JLabel lblActual = Estilo.label("", Estilo.ETIQUETA, Estilo.ACENTO);
    private final JLabel lblEstado = Estilo.texto("Seleccione torre y partida.");
    private final JProgressBar barraTorre = new JProgressBar(0, 100);
    private final JLabel lblAvanceProyecto = Estilo.label("", Estilo.SUBTITULO, Estilo.TEXTO);

    private final DefaultTableModel modeloPartidas = Estilo.modeloTabla("Partida", "Peso", "Avance", "Aporte");
    private final JTable tablaPartidas = Estilo.tabla(modeloPartidas);
    private final DefaultTableModel modeloTorres = Estilo.modeloTabla(
            "Torre", "Estructuras", "Albanileria", "Instalaciones", "Acabados", "Avance ponderado", "Estado");
    private final JTable tablaTorres = Estilo.tabla(modeloTorres);
    private final DefaultTableModel modeloHistorial = Estilo.modeloTabla(
            "Fecha", "Torre", "Partida", "Antes", "Ahora", "Ingeniero");
    private final JTable tablaHistorial = Estilo.tabla(modeloHistorial);

    public VentanaAvanceObra(SesionEmpleado sesion) {
        super("Avance de obra | Sistema inmobiliario");

        // Solo el Ingeniero Residente registra avance de obra (RF09)
        if (sesion == null || !sesion.puedeRegistrarAvanceObra()
                || !(sesion.getEmpleadoActual() instanceof IngenieroResidente)) {
            throw new IllegalStateException("Acceso denegado al registro de avance de obra.");
        }
        ingeniero = (IngenieroResidente) sesion.getEmpleadoActual();
        proyecto = sesion.buscarProyecto(ingeniero.getCodigoProyectoCargo());
        if (proyecto == null) {
            throw new IllegalStateException("El ingeniero no tiene un proyecto valido asignado.");
        }
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1320, 800);
        setLocationRelativeTo(null);

        JPanel raiz = Estilo.raiz();
        raiz.add(Estilo.encabezado("Avance de obra - " + proyecto.getNombreCondominio(),
                "Proyecto " + proyecto.getCodigo() + " | " + proyecto.getCantidadTorres() + " torres | Ingeniero "
                + ingeniero.getNombreCompleto() + " | CIP: " + ingeniero.getNumeroCIP(), "RF06"),
                BorderLayout.NORTH);
        raiz.add(crearFormulario(), BorderLayout.WEST);
        raiz.add(crearTablas(), BorderLayout.CENTER);
        setContentPane(raiz);

        cboTorre.addActionListener(e -> mostrarTorre());
        cboPartida.addActionListener(e -> mostrarActual());
        tablaTorres.getSelectionModel().addListSelectionListener(e -> {
            int fila = tablaTorres.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                cboTorre.setSelectedIndex(fila);
            }
        });
        refrescar();
    }

    private JScrollPane crearFormulario() {
        for (int t = 1; t <= proyecto.getCantidadTorres(); t++) {
            cboTorre.addItem(t);
        }
        for (String p : AvanceTorre.PARTIDAS) {
            cboPartida.addItem(p);
        }
        barraTorre.setStringPainted(true);
        barraTorre.setPreferredSize(new Dimension(100, 30));
        barraTorre.setBackground(Estilo.CAMPO);
        barraTorre.setForeground(Estilo.EXITO);
        barraTorre.setFont(Estilo.ETIQUETA);
        barraTorre.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));

        Formulario f = new Formulario();
        f.agregarTitulo("Registrar avance", "Porcentaje acumulado de la partida (0 a 100).");
        f.agregarCampo("Torre", cboTorre);
        f.agregarCampo("Partida", cboPartida);
        f.agregar(lblActual, 10);
        f.agregarCampo("Nuevo porcentaje de avance (%)", txtPorcentaje);

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 8));
        botones.setOpaque(false);
        JButton btnRegistrar = Estilo.boton("Registrar avance", Estilo.PRIMARIO);
        JButton btnCompletar = Estilo.boton("Marcar 100%", Estilo.EXITO);
        botones.add(btnRegistrar);
        botones.add(btnCompletar);
        f.agregar(botones, 10);
        f.agregar(lblEstado, 18);

        f.agregar(Estilo.subtitulo("Avance ponderado de la torre"), 8);
        f.agregar(barraTorre, 10);
        JScrollPane spPartidas = Estilo.scroll(tablaPartidas);
        spPartidas.setPreferredSize(new Dimension(100, 160));
        f.agregar(spPartidas, 10);
        f.agregar(Estilo.texto("Pesos: Estructuras 40%, Albanileria 25%,"), 0);
        f.agregar(Estilo.texto("Instalaciones 20%, Acabados 15%."), 0);
        f.cerrar();

        btnRegistrar.addActionListener(e -> registrar(txtPorcentaje.getText()));
        btnCompletar.addActionListener(e -> registrar("100"));
        txtPorcentaje.addActionListener(e -> registrar(txtPorcentaje.getText()));

        JScrollPane sp = Estilo.scroll(f);
        sp.getViewport().setBackground(Estilo.PANEL);
        sp.setPreferredSize(new Dimension(400, 600));
        return sp;
    }

    private JPanel crearTablas() {
        JPanel card = Estilo.tarjeta();
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(Estilo.subtitulo("Avance por torre"), BorderLayout.WEST);
        arriba.add(lblAvanceProyecto, BorderLayout.EAST);
        card.add(arriba, BorderLayout.NORTH);

        tablaTorres.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                    boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(table, value, sel, foco, fila, col);
                if (!sel) {
                    setForeground(colorEstado(String.valueOf(value)));
                }
                return this;
            }
        });

        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 14));
        centro.setOpaque(false);
        centro.add(Estilo.scroll(tablaTorres));
        JPanel historial = new JPanel(new BorderLayout(0, 8));
        historial.setOpaque(false);
        historial.add(Estilo.subtitulo("Historial de registros del proyecto"), BorderLayout.NORTH);
        historial.add(Estilo.scroll(tablaHistorial), BorderLayout.CENTER);
        centro.add(historial);
        card.add(centro, BorderLayout.CENTER);
        return card;
    }

    private void registrar(String texto) {
        try {
            double porcentaje = Formato.leerMonto(texto, "Porcentaje de avance");
            int torre = (Integer) cboTorre.getSelectedItem();
            String partida = (String) cboPartida.getSelectedItem();
            RegistroAvance r = gestion.registrarAvance(ingeniero, proyecto, torre, partida, porcentaje, Reloj.hoy());
            double avance = gestion.getAvancePonderado(proyecto.getCodigo(), torre);
            String msg = partida + " de la torre " + torre + ": " + r.getPorcentajeAnterior() + "% -> "
                    + r.getPorcentajeNuevo() + "%. Avance ponderado de la torre: " + avance + "%.";
            if (gestion.torreAl100(proyecto.getCodigo(), torre)) {
                msg += "\nLa torre " + torre + " esta terminada: sus unidades ya pueden entregarse.";
            }
            lblEstado.setForeground(Estilo.VERDE_TEXTO);
            lblEstado.setText("Avance registrado.");
            JOptionPane.showMessageDialog(this, msg, "Avance registrado", JOptionPane.INFORMATION_MESSAGE);
            txtPorcentaje.setText("");
            refrescar();
        } catch (ValidacionException ex) {
            lblEstado.setForeground(Estilo.ROJO_TEXTO);
            lblEstado.setText("Revise los datos.");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescar() {
        modeloTorres.setRowCount(0);
        for (int t = 1; t <= proyecto.getCantidadTorres(); t++) {
            AvanceTorre a = gestion.buscarAvanceTorre(proyecto.getCodigo(), t);
            Object[] fila = new Object[7];
            fila[0] = "Torre " + t;
            for (int i = 0; i < a.getCantidadPartidas(); i++) {
                fila[i + 1] = a.getPartida(i).getPorcentajeAvance() + "%";
            }
            fila[5] = a.calcularAvancePonderado() + "%";
            fila[6] = a.getEstadoObra();
            modeloTorres.addRow(fila);
        }
        modeloHistorial.setRowCount(0);
        for (RegistroAvance r : gestion.listarRegistros(proyecto.getCodigo())) {
            modeloHistorial.addRow(new Object[]{Formato.fecha(r.getFecha()), "Torre " + r.getTorre(), r.getPartida(),
                r.getPorcentajeAnterior() + "%", r.getPorcentajeNuevo() + "%", r.getNombreIngeniero()});
        }
        lblAvanceProyecto.setText("Avance del proyecto: " + gestion.getAvanceProyecto(proyecto) + "%");
        mostrarTorre();
    }

    private void mostrarTorre() {
        Integer torre = (Integer) cboTorre.getSelectedItem();
        if (torre == null) {
            return;
        }
        AvanceTorre a = gestion.buscarAvanceTorre(proyecto.getCodigo(), torre);
        modeloPartidas.setRowCount(0);
        for (int i = 0; i < a.getCantidadPartidas(); i++) {
            Partida p = a.getPartida(i);
            modeloPartidas.addRow(new Object[]{p.getNombre(), Formato.porcentaje(p.getPeso()),
                p.getPorcentajeAvance() + "%", Formato.redondear(p.getAporte()) + "%"});
        }
        double avance = a.calcularAvancePonderado();
        barraTorre.setValue((int) Math.floor(avance));
        barraTorre.setString("Torre " + torre + ": " + avance + "% - " + a.getEstadoObra());
        mostrarActual();
    }

    private void mostrarActual() {
        Integer torre = (Integer) cboTorre.getSelectedItem();
        String partida = (String) cboPartida.getSelectedItem();
        if (torre == null || partida == null) {
            return;
        }
        Partida p = gestion.buscarAvanceTorre(proyecto.getCodigo(), torre).buscarPartida(partida);
        lblActual.setText("Avance actual de " + partida + ": " + p.getPorcentajeAvance() + "%");
    }

    private Color colorEstado(String estado) {
        if ("Terminada".equals(estado)) {
            return Estilo.VERDE_TEXTO;
        }
        return "En construccion".equals(estado) ? Estilo.AMBAR_TEXTO : Estilo.TEXTO_SUAVE;
    }
}
