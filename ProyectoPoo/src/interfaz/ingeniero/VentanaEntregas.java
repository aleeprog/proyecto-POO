package interfaz.ingeniero;

import gestion.empleados.SesionEmpleado;
import gestion.obra.GestionObra;
import gestion.obra.GestionOperativa;
import gestion.ventas.GestionComercial;
import gestion.ventas.GestionVentas;
import interfaz.asesor.Estilo;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.empleados.IngenieroResidente;
import modelo.proyectos.Proyecto;
import modelo.ventas.Reloj;
import modelo.ventas.ValidacionException;
import modelo.ventas.Venta;
import util.Formato;

// RF06 - Entrega de unidades: la unidad pasa a Entregada solo si su torre tiene
// 100% de avance y la venta no tiene saldo pendiente.
public class VentanaEntregas extends JFrame {

    private final GestionObra gestionObra = GestionOperativa.getGestionObra();
    private final GestionVentas gestionVentas = GestionComercial.getGestionVentas();
    private final IngenieroResidente ingeniero;
    private final Proyecto proyecto;

    private final DefaultTableModel modelo = Estilo.modeloTabla(
            "Contrato", "Cliente", "Unidad", "Torre", "Avance torre", "Saldo pendiente", "Estado venta",
            "Entrega");
    private final JTable tabla = Estilo.tabla(modelo);
    private final JTextArea txtDetalle = Estilo.areaTexto();
    private final JLabel lblContador = Estilo.texto("");
    private final JLabel lblFecha = Estilo.label("", Estilo.ETIQUETA, Estilo.ACENTO);
    private Venta[] filas = new Venta[0];

    public VentanaEntregas(SesionEmpleado sesion) {
        super("Entrega de unidades | Sistema inmobiliario");

        // Solo el Ingeniero Residente registra la entrega (RF09)
        if (sesion == null || !sesion.puedeRegistrarEntregaUnidades()
                || !(sesion.getEmpleadoActual() instanceof IngenieroResidente)) {
            throw new IllegalStateException("Acceso denegado a la entrega de unidades.");
        }
        ingeniero = (IngenieroResidente) sesion.getEmpleadoActual();
        proyecto = sesion.buscarProyecto(ingeniero.getCodigoProyectoCargo());
        if (proyecto == null) {
            throw new IllegalStateException("El ingeniero no tiene un proyecto valido asignado.");
        }
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1280, 760);
        setLocationRelativeTo(null);

        JPanel raiz = Estilo.raiz();
        raiz.add(Estilo.encabezado("Entrega de unidades - " + proyecto.getNombreCondominio(),
                "Solo se entrega si la torre esta al 100% y la venta no tiene saldo pendiente.", "RF06"),
                BorderLayout.NORTH);
        raiz.add(crearTabla(), BorderLayout.CENTER);
        raiz.add(crearDetalle(), BorderLayout.EAST);
        setContentPane(raiz);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalle();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                refrescar();
            }
        });
        refrescar();
    }

    private JPanel crearTabla() {
        JPanel card = Estilo.tarjeta();
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(2, 1));
        titulos.setOpaque(false);
        titulos.add(Estilo.subtitulo("Ventas del proyecto " + proyecto.getCodigo()));
        titulos.add(lblContador);
        arriba.add(titulos, BorderLayout.WEST);
        arriba.add(lblFecha, BorderLayout.EAST);
        card.add(arriba, BorderLayout.NORTH);
        tabla.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                    boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(table, value, sel, foco, fila, col);
                if (!sel) {
                    String v = String.valueOf(value);
                    setForeground(v.startsWith("Lista") ? Estilo.VERDE_TEXTO
                            : v.startsWith("Entregada") ? Estilo.ACENTO : Estilo.AMBAR_TEXTO);
                }
                return this;
            }
        });
        int[] anchos = {60, 130, 60, 60, 80, 110, 110, 230};
        for (int c = 0; c < anchos.length; c++) {
            tabla.getColumnModel().getColumn(c).setPreferredWidth(anchos[c]);
        }
        card.add(Estilo.scroll(tabla), BorderLayout.CENTER);
        return card;
    }

    private JPanel crearDetalle() {
        JPanel card = Estilo.tarjeta();
        card.setPreferredSize(new Dimension(340, 500));
        card.add(Estilo.subtitulo("Detalle de la venta"), BorderLayout.NORTH);
        txtDetalle.setLineWrap(true);
        txtDetalle.setWrapStyleWord(true);
        card.add(Estilo.scroll(txtDetalle), BorderLayout.CENTER);
        JButton btnEntregar = Estilo.boton("Registrar entrega", Estilo.EXITO);
        btnEntregar.addActionListener(e -> entregar());
        card.add(btnEntregar, BorderLayout.SOUTH);
        return card;
    }

    private void entregar() {
        Venta v = ventaSeleccionada();
        if (v == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una venta de la tabla.", "No se pudo completar",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Registrar la entrega de la unidad " + v.getUnidad().getCodigo()
                + " a " + v.getCliente().getNombreCompleto() + "?\nLa venta ya no podra modificarse.",
                "Confirmar entrega", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gestionObra.entregarUnidad(ingeniero, v, Reloj.hoy());
            JOptionPane.showMessageDialog(this, "Unidad " + v.getUnidad().getCodigo() + " entregada el "
                    + Formato.fecha(Reloj.hoy()) + ".\nYa puede registrar sus observaciones de postventa.",
                    "Entrega registrada", JOptionPane.INFORMATION_MESSAGE);
            refrescar();
        } catch (ValidacionException ex) {
            JOptionPane.showMessageDialog(this, "Entrega rechazada:\n" + ex.getMessage(), "No se pudo completar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescar() {
        gestionVentas.actualizarEstados(Reloj.hoy());
        Venta[] todas = gestionVentas.listar();
        Venta[] temporal = new Venta[todas.length];
        int n = 0;
        for (Venta v : todas) {
            if (v.estaActiva() && proyecto.getCodigo().equalsIgnoreCase(Formato.codigoProyecto(v.getUnidad()))) {
                temporal[n++] = v;
            }
        }
        filas = new Venta[n];
        for (int i = 0; i < n; i++) {
            filas[i] = temporal[i];
        }
        modelo.setRowCount(0);
        int listas = 0;
        for (Venta v : filas) {
            String motivo = gestionObra.motivoNoEntrega(v);
            String entrega;
            if (Venta.ENTREGADA.equals(v.getEstado())) {
                entrega = "Entregada " + Formato.fecha(v.getFechaEntrega());
            } else if (motivo == null) {
                entrega = "Lista para entregar";
                listas++;
            } else {
                entrega = "Pendiente: " + motivo;
            }
            modelo.addRow(new Object[]{v.getNroContratoTexto(), v.getCliente().getNombreCompleto(),
                v.getUnidad().getCodigo(), "Torre " + v.getUnidad().getTorre(),
                gestionObra.getAvancePonderado(proyecto.getCodigo(), v.getUnidad().getTorre()) + "%",
                Formato.moneda(v.getSaldoPendiente()), v.getEstado(), entrega});
        }
        lblContador.setText(filas.length + " ventas activas | " + listas + " listas para entregar");
        lblFecha.setText("Fecha del sistema: " + Formato.fecha(Reloj.hoy()));
        txtDetalle.setText("Seleccione una venta para ver el detalle.");
    }

    private void mostrarDetalle() {
        Venta v = ventaSeleccionada();
        if (v == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Contrato: ").append(v.getNroContratoTexto()).append('\n');
        sb.append("Cliente:  ").append(v.getCliente().getNombreCompleto()).append('\n');
        sb.append("Telefono: ").append(v.getCliente().getTelefono()).append('\n');
        sb.append("Unidad:   ").append(Formato.describirUnidad(v.getUnidad())).append("\n\n");
        sb.append("Avance de la torre: ")
                .append(gestionObra.getAvancePonderado(proyecto.getCodigo(), v.getUnidad().getTorre())).append("%\n");
        sb.append("Saldo pendiente:    ").append(Formato.moneda(v.getSaldoPendiente())).append('\n');
        sb.append("Estado de la venta: ").append(v.getEstado()).append("\n\n");
        String motivo = gestionObra.motivoNoEntrega(v);
        sb.append(motivo == null ? "La unidad cumple las condiciones de entrega." : "No se puede entregar: " + motivo);
        sb.append("\n\nHistorial:\n");
        for (int i = 0; i < v.getCantidadHistorial(); i++) {
            sb.append("- ").append(v.getHistorial(i)).append('\n');
        }
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }

    private Venta ventaSeleccionada() {
        int fila = tabla.getSelectedRow();
        return fila < 0 || fila >= filas.length ? null : filas[fila];
    }
}
