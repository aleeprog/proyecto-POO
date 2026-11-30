package interfaz.asesor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import gestion.empleados.SesionEmpleado;
import gestion.ventas.GestionComercial;
import modelo.comprobantes.Imprimible;
import modelo.comprobantes.Boleta;
import modelo.comprobantes.Comprobante;
import modelo.ventas.Cuota;
import modelo.comprobantes.EstadoCuenta;
import modelo.comprobantes.Factura;
import modelo.ventas.Reloj;
import modelo.ventas.ValidacionException;
import modelo.ventas.Venta;
import util.Formato;

// RF06 + RF07 - Cronograma, pagos, desembolso, comprobantes y estado de cuenta.
public class VentanaPagos extends JFrame {

    private final JComboBox<Venta> cboVenta = Estilo.combo();
    private final JLabel lblFecha = Estilo.label("", Estilo.ETIQUETA, Estilo.ACENTO);
    private final DefaultTableModel modeloCrono = Estilo.modeloTabla(
            "N.", "Concepto", "Vencimiento", "Monto", "Estado", "Dias atraso", "Interes mora", "Comprobante");
    private final JTable tablaCrono = Estilo.tabla(modeloCrono);
    private final DefaultTableModel modeloComp = Estilo.modeloTabla(
            "Numero", "Tipo", "Fecha", "Concepto", "Monto", "IGV", "Interes", "Total");
    private final JTable tablaComp = Estilo.tabla(modeloComp);
    private final JTextArea txtHistorial = Estilo.areaTexto();

    private final JLabel lblEstado = valor();
    private final JLabel lblPrecio = valor();
    private final JLabel lblIgv = valor();
    private final JLabel lblPagado = valor();
    private final JLabel lblIntereses = valor();
    private final JLabel lblVencidas = valor();
    private final JLabel lblMontoVencido = valor();
    private final JLabel lblInteresPend = valor();
    private final JLabel lblBanco = valor();
    private final JLabel lblSaldo = valor();

    private final JRadioButton rbBoleta = new JRadioButton(Boleta.TIPO, true);
    private final JRadioButton rbFactura = new JRadioButton(Factura.TIPO);
    private final JTextField txtRuc = Estilo.campo();
    private final JTextField txtRazon = Estilo.campo();

    public VentanaPagos(SesionEmpleado sesion, Venta inicial) {
        super("Pagos y facturacion | Sistema inmobiliario");

        // Solo el Asesor Inmobiliario registra pagos (RF09)
        if (sesion == null || !sesion.puedeGestionarPagos()) {
            throw new IllegalStateException("Acceso denegado a la gestion de pagos.");
        }
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1380, 820);
        setLocationRelativeTo(null);

        JPanel raiz = Estilo.raiz();
        JPanel norte = new JPanel(new BorderLayout(0, 12));
        norte.setOpaque(false);
        norte.add(Estilo.encabezado("Cronograma, pagos y estado de cuenta",
                "Registra pagos, emite boletas o facturas y consulta el saldo de cada venta.", "RF06 | RF07"),
                BorderLayout.NORTH);
        JPanel selector = new JPanel(new BorderLayout(10, 0));
        selector.setOpaque(false);
        selector.add(Estilo.etiqueta("Venta / contrato:"), BorderLayout.WEST);
        selector.add(cboVenta, BorderLayout.CENTER);
        selector.add(crearSimuladorFecha(), BorderLayout.EAST);
        norte.add(selector, BorderLayout.SOUTH);
        raiz.add(norte, BorderLayout.NORTH);
        raiz.add(crearPestanas(), BorderLayout.CENTER);
        raiz.add(crearPanelDerecho(), BorderLayout.EAST);
        setContentPane(raiz);

        for (Venta v : GestionComercial.getGestionVentas().listar()) {
            cboVenta.addItem(v);
        }
        if (inicial != null) {
            cboVenta.setSelectedItem(inicial);
        }
        cboVenta.addActionListener(e -> mostrar());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                Venta[] todas = GestionComercial.getGestionVentas().listar();
                if (todas.length != cboVenta.getItemCount()) {
                    for (int i = cboVenta.getItemCount(); i < todas.length; i++) {
                        cboVenta.addItem(todas[i]);
                    }
                }
                mostrar();
            }
        });
        mostrar();
    }

    // Fecha del sistema con botones para adelantarla y probar vencimientos
    private JPanel crearSimuladorFecha() {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 0));
        panel.setOpaque(false);
        JButton btnDia = Estilo.boton("+1 dia", Estilo.NEUTRO);
        JButton btnMes = Estilo.boton("+1 mes", Estilo.NEUTRO);
        JButton btnHoy = Estilo.boton("Hoy", Estilo.SECUNDARIO);
        for (JButton b : new JButton[]{btnDia, btnMes, btnHoy}) {
            b.setPreferredSize(new Dimension(78, 34));
        }
        btnDia.addActionListener(e -> cambiarFecha(1));
        btnMes.addActionListener(e -> cambiarFecha(30));
        btnHoy.addActionListener(e -> cambiarFecha(0));
        panel.add(lblFecha);
        panel.add(btnDia);
        panel.add(btnMes);
        panel.add(btnHoy);
        return panel;
    }

    private void cambiarFecha(int dias) {
        if (dias == 0) {
            Reloj.reiniciar();
        } else {
            Reloj.avanzarDias(dias);
        }
        GestionComercial.getGestionVentas().actualizarEstados(Reloj.hoy());
        mostrar();
    }

    private static JLabel valor() {
        JLabel l = Estilo.label("--", Estilo.ETIQUETA, Estilo.TEXTO);
        l.setHorizontalAlignment(JLabel.RIGHT);
        return l;
    }

    private JTabbedPane crearPestanas() {
        tablaCrono.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                super.getTableCellRendererComponent(t, v, sel, foco, f, c);
                String estado = String.valueOf(t.getValueAt(f, 4));
                Color color = Estilo.TEXTO;
                if ("Pagada".equals(estado)) {
                    color = Estilo.VERDE_TEXTO;
                } else if ("Vencida".equals(estado)) {
                    color = Estilo.ROJO_TEXTO;
                }
                setForeground(sel ? Color.WHITE : color);
                return this;
            }
        });
        // Color de la pestana seleccionada (solo se usa en esta ventana)
        javax.swing.UIManager.put("TabbedPane.selected", Estilo.SECUNDARIO);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Estilo.PANEL);
        tabs.setForeground(Estilo.TEXTO);
        tabs.setFont(Estilo.ETIQUETA);
        tabs.addTab("Cronograma de pagos", Estilo.scroll(tablaCrono));
        tabs.addTab("Comprobantes emitidos", Estilo.scroll(tablaComp));
        txtHistorial.setLineWrap(true);
        tabs.addTab("Historial de estados", Estilo.scroll(txtHistorial));
        return tabs;
    }

    private JScrollPane crearPanelDerecho() {
        Formulario f = new Formulario();
        f.agregarTitulo("Estado de cuenta", "Se actualiza con la fecha del sistema.");
        JPanel datos = new JPanel(new GridLayout(0, 2, 6, 6));
        datos.setOpaque(false);
        fila(datos, "Estado de la venta", lblEstado);
        fila(datos, "Precio total", lblPrecio);
        fila(datos, "IGV incluido", lblIgv);
        fila(datos, "Pagado (capital)", lblPagado);
        fila(datos, "Intereses pagados", lblIntereses);
        fila(datos, "Cuotas vencidas", lblVencidas);
        fila(datos, "Monto vencido", lblMontoVencido);
        fila(datos, "Interes pendiente", lblInteresPend);
        fila(datos, "Desembolso banco", lblBanco);
        fila(datos, "SALDO PENDIENTE", lblSaldo);
        f.agregar(datos, 16);

        f.agregar(Estilo.subtitulo("Comprobante"), 8);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbBoleta);
        grupo.add(rbFactura);
        JPanel tipos = new JPanel(new GridLayout(1, 2));
        tipos.setOpaque(false);
        for (JRadioButton rb : new JRadioButton[]{rbBoleta, rbFactura}) {
            rb.setOpaque(false);
            rb.setForeground(Estilo.TEXTO);
            rb.setFont(Estilo.NORMAL);
            rb.addActionListener(e -> actualizarCamposFactura());
            tipos.add(rb);
        }
        f.agregar(tipos, 8);
        f.agregarCampo("RUC (solo factura)", txtRuc);
        f.agregarCampo("Razon social (solo factura)", txtRazon);

        JButton btnPagar = Estilo.boton("Registrar pago de la cuota seleccionada", Estilo.PRIMARIO);
        JButton btnBanco = Estilo.boton("Registrar desembolso del banco", Estilo.SECUNDARIO);
        JButton btnVerComp = Estilo.boton("Ver comprobante seleccionado", Estilo.NEUTRO);
        JButton btnEstado = Estilo.boton("Imprimir estado de cuenta", Estilo.EXITO);
        f.agregar(btnPagar, 8);
        f.agregar(btnBanco, 8);
        f.agregar(btnVerComp, 8);
        f.agregar(btnEstado, 8);
        f.cerrar();

        btnPagar.addActionListener(e -> pagar());
        btnBanco.addActionListener(e -> desembolso());
        btnVerComp.addActionListener(e -> verComprobante());
        btnEstado.addActionListener(e -> {
            Venta v = venta();
            if (v != null) {
                mostrarDocumento("Estado de cuenta", new EstadoCuenta(v, Reloj.hoy()));
            }
        });
        actualizarCamposFactura();

        JScrollPane sp = Estilo.scroll(f);
        sp.getViewport().setBackground(Estilo.PANEL);
        sp.setPreferredSize(new Dimension(390, 600));
        return sp;
    }

    private void fila(JPanel p, String etiqueta, JLabel valor) {
        p.add(Estilo.texto(etiqueta));
        p.add(valor);
    }

    private void actualizarCamposFactura() {
        txtRuc.setEnabled(rbFactura.isSelected());
        txtRazon.setEnabled(rbFactura.isSelected());
    }

    private Venta venta() {
        return (Venta) cboVenta.getSelectedItem();
    }

    private String tipoComprobante() {
        return rbFactura.isSelected() ? Factura.TIPO : Boleta.TIPO;
    }

    private void mostrar() {
        lblFecha.setText("Fecha del sistema: " + Formato.fecha(Reloj.hoy()));
        modeloCrono.setRowCount(0);
        modeloComp.setRowCount(0);
        Venta v = venta();
        if (v == null) {
            txtHistorial.setText("No hay ventas registradas.");
            return;
        }
        v.actualizarEstado(Reloj.hoy());
        for (int i = 0; i < v.getCantidadCuotas(); i++) {
            Cuota c = v.getCuota(i);
            double interes = c.isPagada() ? c.getInteresPagado() : c.calcularInteres(Reloj.hoy());
            modeloCrono.addRow(new Object[]{c.getNumero(), c.getConcepto(), Formato.fecha(c.getVencimiento()),
                Formato.moneda(c.getMonto()), c.getEstado(Reloj.hoy()), c.diasAtraso(Reloj.hoy()),
                Formato.moneda(interes), c.getNumeroComprobante() == null ? "" : c.getNumeroComprobante()});
        }
        for (int i = 0; i < v.getCantidadComprobantes(); i++) {
            Comprobante c = v.getComprobante(i);
            modeloComp.addRow(new Object[]{c.getNumero(), c.getTipo(), Formato.fecha(c.getFecha()), c.getConcepto(),
                Formato.moneda(c.getMontoCapital()), Formato.moneda(c.getIgv()),
                Formato.moneda(c.getInteresMoratorio()), Formato.moneda(c.getTotal())});
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < v.getCantidadHistorial(); i++) {
            sb.append(v.getHistorial(i)).append('\n');
        }
        txtHistorial.setText(sb.toString());

        EstadoCuenta ec = new EstadoCuenta(v, Reloj.hoy());
        lblEstado.setText(v.getEstado());
        lblEstado.setForeground(colorEstado(v.getEstado()));
        lblPrecio.setText(Formato.moneda(ec.getPrecioTotal()));
        lblIgv.setText(Formato.moneda(ec.getIgvTotal()));
        lblPagado.setText(Formato.moneda(ec.getPagado()));
        lblIntereses.setText(Formato.moneda(ec.getInteresesPagados()));
        lblVencidas.setText(String.valueOf(ec.getCuotasVencidas()));
        lblVencidas.setForeground(ec.getCuotasVencidas() > 0 ? Estilo.ROJO_TEXTO : Estilo.TEXTO);
        lblMontoVencido.setText(Formato.moneda(ec.getMontoVencido()));
        lblInteresPend.setText(Formato.moneda(ec.getInteresesPendientes()));
        lblBanco.setText(v.getMontoBanco() <= 0 ? "No aplica"
                : (v.isDesembolsoRegistrado() ? "Recibido " : "Pendiente ") + Formato.moneda(v.getMontoBanco()));
        lblSaldo.setText(Formato.moneda(ec.getSaldoPendiente()));
    }

    private Color colorEstado(String estado) {
        if (Venta.EN_MOROSIDAD.equals(estado) || Venta.DESISTIDA.equals(estado)) {
            return Estilo.ROJO_TEXTO;
        }
        if (Venta.SEPARADA.equals(estado)) {
            return Estilo.AMBAR_TEXTO;
        }
        return Estilo.VERDE_TEXTO;
    }

    private void pagar() {
        Venta v = venta();
        int fila = tablaCrono.getSelectedRow();
        if (v == null || fila < 0) {
            error("Seleccione una cuota del cronograma.");
            return;
        }
        Cuota c = v.getCuota(fila);
        double interes = c.calcularInteres(Reloj.hoy());
        String detalle = "Registrar pago de '" + c.getConcepto() + "'\nMonto: " + Formato.moneda(c.getMonto())
                + (interes > 0 ? "\nInteres moratorio: " + Formato.moneda(interes) : "")
                + "\nTotal: " + Formato.moneda(c.getMonto() + interes) + "\nComprobante: " + tipoComprobante();
        if (JOptionPane.showConfirmDialog(this, detalle, "Confirmar pago", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Comprobante comp = v.registrarPago(fila, tipoComprobante(), txtRuc.getText(), txtRazon.getText(), Reloj.hoy());
            mostrar();
            mostrarDocumento("Comprobante " + comp.getNumero(), comp);
        } catch (ValidacionException ex) {
            error(ex.getMessage());
            mostrar();
        }
    }

    private void desembolso() {
        Venta v = venta();
        if (v == null) {
            return;
        }
        try {
            Comprobante comp = v.registrarDesembolsoBanco(tipoComprobante(), txtRuc.getText(), txtRazon.getText(), Reloj.hoy());
            mostrar();
            mostrarDocumento("Comprobante " + comp.getNumero(), comp);
        } catch (ValidacionException ex) {
            error(ex.getMessage());
        }
    }

    private void verComprobante() {
        Venta v = venta();
        int fila = tablaComp.getSelectedRow();
        if (v == null || fila < 0) {
            error("Vaya a la pestana 'Comprobantes emitidos' y seleccione uno.");
            return;
        }
        Comprobante c = v.getComprobante(fila);
        mostrarDocumento("Comprobante " + c.getNumero(), c);
    }

    // Muestra cualquier Imprimible (comprobante o estado de cuenta): polimorfismo por interfaz.
    private void mostrarDocumento(String titulo, Imprimible doc) {
        JTextArea area = Estilo.areaTexto();
        area.setText(doc.generarTexto());
        area.setCaretPosition(0);
        JScrollPane sp = Estilo.scroll(area);
        sp.setPreferredSize(new Dimension(560, 480));
        JOptionPane.showMessageDialog(this, sp, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atencion", JOptionPane.ERROR_MESSAGE);
    }
}
