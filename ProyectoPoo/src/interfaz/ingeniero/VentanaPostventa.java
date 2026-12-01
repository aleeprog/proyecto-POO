package interfaz.ingeniero;

import gestion.empleados.SesionEmpleado;
import gestion.obra.GestionObra;
import gestion.obra.GestionOperativa;
import gestion.ventas.GestionComercial;
import interfaz.asesor.Estilo;
import interfaz.asesor.Formulario;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.empleados.IngenieroResidente;
import modelo.obra.ObservacionGarantia;
import modelo.proyectos.Proyecto;
import modelo.ventas.Reloj;
import modelo.ventas.ValidacionException;
import modelo.ventas.Venta;
import util.Formato;

// RF06 - Postventa: el Ingeniero registra y cierra las observaciones de garantia
// de las unidades ya entregadas.
public class VentanaPostventa extends JFrame {

    private final GestionObra gestion = GestionOperativa.getGestionObra();
    private final IngenieroResidente ingeniero;
    private final Proyecto proyecto;

    private final JComboBox<Venta> cboVenta = Estilo.combo();
    private final JComboBox<String> cboCategoria = Estilo.combo();
    private final JTextArea txtDescripcion = areaEditable();
    private final JTextArea txtSolucion = areaEditable();
    private final JLabel lblEstado = Estilo.texto("Listo para registrar observaciones.");
    private final JLabel lblContador = Estilo.texto("");
    private final DefaultTableModel modelo = Estilo.modeloTabla(
            "N.", "Contrato", "Cliente", "Unidad", "Categoria", "Descripcion", "Registrada", "Estado", "Dias",
            "Solucion");
    private final JTable tabla = Estilo.tabla(modelo);
    private ObservacionGarantia[] filas = new ObservacionGarantia[0];

    public VentanaPostventa(SesionEmpleado sesion) {
        super("Postventa y garantias | Sistema inmobiliario");

        // Solo el Ingeniero Residente gestiona la postventa (RF09)
        if (sesion == null || !sesion.puedeRegistrarObservacionesPostventa()
                || !(sesion.getEmpleadoActual() instanceof IngenieroResidente)) {
            throw new IllegalStateException("Acceso denegado a la postventa.");
        }
        ingeniero = (IngenieroResidente) sesion.getEmpleadoActual();
        proyecto = sesion.buscarProyecto(ingeniero.getCodigoProyectoCargo());
        if (proyecto == null) {
            throw new IllegalStateException("El ingeniero no tiene un proyecto valido asignado.");
        }
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1340, 800);
        setLocationRelativeTo(null);

        JPanel raiz = Estilo.raiz();
        raiz.add(Estilo.encabezado("Postventa - " + proyecto.getNombreCondominio(),
                "Observaciones de garantia de las unidades entregadas del proyecto " + proyecto.getCodigo() + ".",
                "RF06"), BorderLayout.NORTH);
        raiz.add(crearFormulario(), BorderLayout.WEST);
        raiz.add(crearTabla(), BorderLayout.CENTER);
        setContentPane(raiz);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                recargarVentas();
                refrescarTabla();
            }
        });
        recargarVentas();
        refrescarTabla();
    }

    private JScrollPane crearFormulario() {
        for (String c : ObservacionGarantia.CATEGORIAS) {
            cboCategoria.addItem(c);
        }
        cboVenta.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean sel, boolean foco) {
                super.getListCellRendererComponent(list, value, index, sel, foco);
                if (value == null) {
                    setText("(no hay unidades entregadas)");
                } else {
                    Venta v = (Venta) value;
                    setText(v.getNroContratoTexto() + " | T" + v.getUnidad().getTorre() + " "
                            + v.getUnidad().getCodigo() + " | " + v.getCliente().getNombreCompleto());
                }
                return this;
            }
        });

        Formulario f = new Formulario();
        f.agregarTitulo("Nueva observacion", "Reportada por el cliente despues de la entrega.");
        f.agregarCampo("Unidad entregada", cboVenta);
        f.agregarCampo("Categoria", cboCategoria);
        JScrollPane spDesc = Estilo.scroll(txtDescripcion);
        spDesc.setPreferredSize(new Dimension(100, 90));
        f.agregarCampo("Descripcion de la observacion", spDesc);
        JButton btnRegistrar = Estilo.boton("Registrar observacion", Estilo.PRIMARIO);
        f.agregar(btnRegistrar, 22);

        f.agregarTitulo("Cerrar observacion", "Seleccione una observacion abierta en la tabla.");
        JScrollPane spSol = Estilo.scroll(txtSolucion);
        spSol.setPreferredSize(new Dimension(100, 90));
        f.agregarCampo("Solucion aplicada", spSol);
        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 8));
        botones.setOpaque(false);
        JButton btnCerrar = Estilo.boton("Cerrar observacion", Estilo.EXITO);
        JButton btnVer = Estilo.boton("Ver detalle", Estilo.NEUTRO);
        botones.add(btnCerrar);
        botones.add(btnVer);
        f.agregar(botones, 10);
        f.agregar(lblEstado, 0);
        f.cerrar();

        btnRegistrar.addActionListener(e -> registrar());
        btnCerrar.addActionListener(e -> cerrar());
        btnVer.addActionListener(e -> verDetalle());

        JScrollPane sp = Estilo.scroll(f);
        sp.getViewport().setBackground(Estilo.PANEL);
        sp.setPreferredSize(new Dimension(400, 600));
        return sp;
    }

    private JPanel crearTabla() {
        JPanel card = Estilo.tarjeta();
        JPanel titulos = new JPanel(new GridLayout(2, 1));
        titulos.setOpaque(false);
        titulos.add(Estilo.subtitulo("Observaciones de garantia"));
        titulos.add(lblContador);
        card.add(titulos, BorderLayout.NORTH);
        tabla.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                    boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(table, value, sel, foco, fila, col);
                if (!sel) {
                    setForeground(ObservacionGarantia.ABIERTA.equals(value) ? Estilo.AMBAR_TEXTO
                            : Estilo.VERDE_TEXTO);
                }
                return this;
            }
        });
        card.add(Estilo.scroll(tabla), BorderLayout.CENTER);
        return card;
    }

    private void registrar() {
        try {
            ObservacionGarantia obs = gestion.registrarObservacion(ingeniero, (Venta) cboVenta.getSelectedItem(),
                    (String) cboCategoria.getSelectedItem(), txtDescripcion.getText(), Reloj.hoy());
            exito("Observacion " + obs.getNumeroTexto() + " registrada para la unidad "
                    + obs.getVenta().getUnidad().getCodigo() + ".");
            txtDescripcion.setText("");
            refrescarTabla();
        } catch (ValidacionException ex) {
            error(ex.getMessage());
        }
    }

    private void cerrar() {
        ObservacionGarantia obs = seleccionada();
        if (obs == null) {
            error("Seleccione una observacion de la tabla.");
            return;
        }
        try {
            gestion.cerrarObservacion(ingeniero, obs.getNumero(), txtSolucion.getText(), Reloj.hoy());
            exito("Observacion " + obs.getNumeroTexto() + " cerrada.");
            txtSolucion.setText("");
            refrescarTabla();
        } catch (ValidacionException ex) {
            error(ex.getMessage());
        }
    }

    private void verDetalle() {
        ObservacionGarantia obs = seleccionada();
        if (obs == null) {
            error("Seleccione una observacion de la tabla.");
            return;
        }
        JTextArea area = Estilo.areaTexto();
        area.setText(obs.generarTexto());
        JScrollPane sp = Estilo.scroll(area);
        sp.setPreferredSize(new Dimension(520, 320));
        JOptionPane.showMessageDialog(this, sp, "Observacion " + obs.getNumeroTexto(), JOptionPane.PLAIN_MESSAGE);
    }

    private void recargarVentas() {
        Venta actual = (Venta) cboVenta.getSelectedItem();
        cboVenta.removeAllItems();
        for (Venta v : GestionComercial.getGestionVentas().listar()) {
            if (Venta.ENTREGADA.equals(v.getEstado())
                    && proyecto.getCodigo().equalsIgnoreCase(Formato.codigoProyecto(v.getUnidad()))) {
                cboVenta.addItem(v);
            }
        }
        if (actual != null) {
            cboVenta.setSelectedItem(actual);
        }
    }

    private void refrescarTabla() {
        filas = gestion.listarObservaciones(proyecto.getCodigo());
        modelo.setRowCount(0);
        int abiertas = 0;
        for (ObservacionGarantia o : filas) {
            if (o.estaAbierta()) {
                abiertas++;
            }
            Venta v = o.getVenta();
            modelo.addRow(new Object[]{o.getNumeroTexto(), v.getNroContratoTexto(), v.getCliente().getNombreCompleto(),
                "T" + v.getUnidad().getTorre() + " " + v.getUnidad().getCodigo(), o.getCategoria(),
                o.getDescripcion(), Formato.fecha(o.getFechaRegistro()), o.getEstado(), o.diasAbierta(Reloj.hoy()),
                o.getSolucion() == null ? "" : o.getSolucion()});
        }
        lblContador.setText(filas.length + " observaciones | " + abiertas + " abiertas");
    }

    private ObservacionGarantia seleccionada() {
        int fila = tabla.getSelectedRow();
        return fila < 0 || fila >= filas.length ? null : filas[fila];
    }

    private static JTextArea areaEditable() {
        JTextArea a = Estilo.areaTexto();
        a.setEditable(true);
        a.setCaretColor(Estilo.TEXTO);
        a.setFont(Estilo.NORMAL);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return a;
    }

    private void exito(String msg) {
        lblEstado.setForeground(Estilo.VERDE_TEXTO);
        lblEstado.setText(msg);
        JOptionPane.showMessageDialog(this, msg, "Operacion exitosa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        lblEstado.setForeground(Estilo.ROJO_TEXTO);
        lblEstado.setText("Revise los datos.");
        JOptionPane.showMessageDialog(this, msg, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }
}
