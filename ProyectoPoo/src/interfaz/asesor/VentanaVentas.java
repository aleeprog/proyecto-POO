package interfaz.asesor;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import gestion.empleados.SesionEmpleado;
import gestion.ventas.GestionComercial;
import gestion.ventas.GestionVentas;
import modelo.ventas.AdicionalVendible;
import modelo.unidades.UnidadInmobiliaria;
import modelo.clientes.Cliente;
import modelo.ventas.Copropietario;
import modelo.ventas.CotizacionVenta;
import modelo.ventas.RegistroEstadoUnidad;
import modelo.ventas.Reloj;
import modelo.ventas.ValidacionException;
import modelo.ventas.Venta;
import util.Formato;

// RF05 - Separacion y venta de unidades, con simulacion previa y validaciones.
public class VentanaVentas extends JFrame {

    private final GestionVentas registro = GestionComercial.getGestionVentas();
    private final SesionEmpleado sesion;

    private final JComboBox<Cliente> cboCliente = Estilo.combo();
    private final JComboBox<UnidadInmobiliaria> cboUnidad = Estilo.combo();
    private final JTextField txtCopDni = Estilo.campo();
    private final JTextField txtCopNombres = Estilo.campo();
    private final JTextField txtCopApellidos = Estilo.campo();
    private final DefaultListModel<Copropietario> modeloCop = new DefaultListModel<Copropietario>();
    private final JList<Copropietario> lstCop = new JList<Copropietario>(modeloCop);
    private final DefaultListModel<AdicionalVendible> modeloAdic = new DefaultListModel<AdicionalVendible>();
    private final JList<AdicionalVendible> lstAdic = new JList<AdicionalVendible>(modeloAdic);
    private final JTextField txtInicial = Estilo.campo();
    private final JSpinner spnCuotas = new JSpinner(new SpinnerNumberModel(12, Venta.MIN_CUOTAS, Venta.MAX_CUOTAS, 1));
    private final JTextArea txtResumen = Estilo.areaTexto();
    private final JTextArea txtHistorial = Estilo.areaTexto();
    private final JTextField txtBuscar = Estilo.campo();
    private final JLabel lblContador = Estilo.texto("");
    private final DefaultTableModel modelo = Estilo.modeloTabla(
            "Contrato", "Separacion", "Cliente", "Unidad", "Modalidad", "Precio venta", "Estado", "Saldo");
    private final JTable tabla = Estilo.tabla(modelo);
    private Venta[] filasMostradas = new Venta[0];

    public VentanaVentas(SesionEmpleado sesion) {
        super("Separacion y venta | Sistema inmobiliario");

        // Solo el Asesor Inmobiliario registra ventas (RF09)
        if (sesion == null || !sesion.puedeGestionarVentas()) {
            throw new IllegalStateException("Acceso denegado a la gestion de ventas.");
        }
        this.sesion = sesion;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1360, 840);
        setLocationRelativeTo(null);

        JPanel raiz = Estilo.raiz();
        raiz.add(Estilo.encabezado("Separacion y venta de unidades",
                "Registra la venta, valida las condiciones y genera el cronograma de pagos.", "RF05 | RF06"),
                BorderLayout.NORTH);
        raiz.add(crearFormulario(), BorderLayout.WEST);
        raiz.add(crearListado(), BorderLayout.CENTER);
        setContentPane(raiz);

        cboUnidad.addActionListener(e -> cargarAdicionales());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarHistorial();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                if (cboCliente.getItemCount() != GestionComercial.getGestionClientes().getCantidad()) {
                    recargarClientes();
                }
                refrescarTabla();
            }
        });
        recargarCombos();
        refrescarTabla();
    }

    private JScrollPane crearFormulario() {
        cboUnidad.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean sel, boolean foco) {
                super.getListCellRendererComponent(list, value, index, sel, foco);
                setText(value == null ? "(no hay unidades disponibles)" : Formato.describirUnidad((UnidadInmobiliaria) value));
                return this;
            }
        });
        lstAdic.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean sel, boolean foco) {
                super.getListCellRendererComponent(list, value, index, sel, foco);
                AdicionalVendible a = (AdicionalVendible) value;
                setText("[" + a.getTipo() + "] " + a.getNombre() + "  " + Formato.moneda(a.getPrecio())
                        + "  (stock " + a.getCantidadDisponible() + ")");
                return this;
            }
        });
        estilizarLista(lstAdic);
        estilizarLista(lstCop);
        lstAdic.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        Estilo.estilizarCampo(((JSpinner.DefaultEditor) spnCuotas.getEditor()).getTextField());
        spnCuotas.setBorder(null);
        txtResumen.setRows(12);

        Formulario f = new Formulario();
        f.agregarTitulo("Nueva venta", "Fecha del sistema: " + Formato.fecha(Reloj.hoy()));
        f.agregarCampo("Cliente titular", cboCliente);
        f.agregarCampo("Unidad inmobiliaria (solo disponibles)", cboUnidad);

        f.agregar(Estilo.etiqueta("Copropietarios (opcional, max. 3)"), 5);
        JPanel cop = new JPanel(new GridLayout(1, 3, 6, 0));
        cop.setOpaque(false);
        txtCopDni.setToolTipText("DNI");
        txtCopNombres.setToolTipText("Nombres");
        txtCopApellidos.setToolTipText("Apellidos");
        cop.add(conTexto(txtCopDni, "DNI"));
        cop.add(conTexto(txtCopNombres, "Nombres"));
        cop.add(conTexto(txtCopApellidos, "Apellidos"));
        f.agregar(cop, 6);
        JPanel copBotones = new JPanel(new GridLayout(1, 2, 6, 0));
        copBotones.setOpaque(false);
        JButton btnAgregarCop = Estilo.boton("Agregar copropietario", Estilo.SECUNDARIO);
        JButton btnQuitarCop = Estilo.boton("Quitar seleccionado", Estilo.NEUTRO);
        copBotones.add(btnAgregarCop);
        copBotones.add(btnQuitarCop);
        f.agregar(copBotones, 6);
        JScrollPane spCop = Estilo.scroll(lstCop);
        spCop.setPreferredSize(new Dimension(200, 60));
        f.agregar(spCop, 11);

        JScrollPane spAdic = Estilo.scroll(lstAdic);
        spAdic.setPreferredSize(new Dimension(200, 100));
        f.agregarCampo("Adicionales y paquetes (Ctrl + clic para varios)", spAdic);
        f.agregarCampo("Cuota inicial total (S/) - incluye separacion de " + Formato.moneda(Venta.MONTO_SEPARACION), txtInicial);
        f.agregarCampo("Numero de cuotas directas (1 a 24)", spnCuotas);

        JPanel botones = new JPanel(new GridLayout(1, 3, 8, 0));
        botones.setOpaque(false);
        JButton btnSimular = Estilo.boton("Simular", Estilo.NEUTRO);
        JButton btnRegistrar = Estilo.boton("Registrar venta", Estilo.PRIMARIO);
        JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.NEUTRO);
        botones.add(btnSimular);
        botones.add(btnRegistrar);
        botones.add(btnLimpiar);
        f.agregar(botones, 10);
        f.agregarCampo("Detalle del calculo", Estilo.scroll(txtResumen));
        f.cerrar();

        btnAgregarCop.addActionListener(e -> agregarCopropietario());
        btnQuitarCop.addActionListener(e -> {
            int i = lstCop.getSelectedIndex();
            if (i >= 0) {
                modeloCop.remove(i);
            }
        });
        btnSimular.addActionListener(e -> simular());
        btnRegistrar.addActionListener(e -> registrar());
        btnLimpiar.addActionListener(e -> limpiar());

        JScrollPane sp = Estilo.scroll(f);
        sp.getViewport().setBackground(Estilo.PANEL);
        sp.setPreferredSize(new Dimension(500, 600));
        return sp;
    }

    private JPanel conTexto(JTextField campo, String pista) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.add(Estilo.texto(pista), BorderLayout.NORTH);
        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    private void estilizarLista(JList<?> l) {
        l.setBackground(Estilo.CAMPO);
        l.setForeground(Estilo.TEXTO);
        l.setFont(Estilo.PEQUENA);
        l.setSelectionBackground(Estilo.SECUNDARIO);
        l.setSelectionForeground(java.awt.Color.WHITE);
    }

    private JSplitPane crearListado() {
        JPanel card = Estilo.tarjeta();
        JPanel arriba = new JPanel(new BorderLayout(8, 8));
        arriba.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(2, 1));
        titulos.setOpaque(false);
        titulos.add(Estilo.subtitulo("Ventas registradas"));
        titulos.add(lblContador);
        arriba.add(titulos, BorderLayout.NORTH);
        JPanel busqueda = new JPanel(new BorderLayout(8, 0));
        busqueda.setOpaque(false);
        JButton btnBuscar = Estilo.boton("Buscar", Estilo.PRIMARIO);
        JButton btnPagos = Estilo.boton("Cronograma y pagos", Estilo.EXITO);
        btnBuscar.setPreferredSize(new Dimension(90, 36));
        btnPagos.setPreferredSize(new Dimension(170, 36));
        JPanel bs = new JPanel(new BorderLayout(8, 0));
        bs.setOpaque(false);
        bs.add(btnBuscar, BorderLayout.WEST);
        bs.add(btnPagos, BorderLayout.EAST);
        busqueda.add(txtBuscar, BorderLayout.CENTER);
        busqueda.add(bs, BorderLayout.EAST);
        arriba.add(busqueda, BorderLayout.SOUTH);
        card.add(arriba, BorderLayout.NORTH);
        card.add(Estilo.scroll(tabla), BorderLayout.CENTER);

        JPanel hist = Estilo.tarjeta();
        hist.add(Estilo.subtitulo("Historial de la venta seleccionada"), BorderLayout.NORTH);
        txtHistorial.setLineWrap(true);
        txtHistorial.setWrapStyleWord(true);
        hist.add(Estilo.scroll(txtHistorial), BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> refrescarTabla());
        txtBuscar.addActionListener(e -> refrescarTabla());
        btnPagos.addActionListener(e -> abrirPagos());

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, card, hist);
        split.setResizeWeight(0.65);
        split.setBorder(null);
        split.setBackground(Estilo.FONDO);
        split.setDividerSize(8);
        return split;
    }

    // ------------------------------------------------------------------ acciones

    // Recarga clientes conservando la seleccion (por si se registraron en la otra ventana).
    private void recargarClientes() {
        Object clienteSel = cboCliente.getSelectedItem();
        cboCliente.removeAllItems();
        for (Cliente c : GestionComercial.getGestionClientes().listarClientes()) {
            cboCliente.addItem(c);
        }
        if (clienteSel != null) {
            cboCliente.setSelectedItem(clienteSel);
        }
    }

    private void recargarCombos() {
        recargarClientes();
        cboUnidad.removeAllItems();
        for (UnidadInmobiliaria u : sesion.listarUnidades()) {
            if ("Disponible".equalsIgnoreCase(u.getEstado())) {
                cboUnidad.addItem(u);
            }
        }
        cargarAdicionales();
    }

    private void cargarAdicionales() {
        modeloAdic.clear();
        UnidadInmobiliaria u = (UnidadInmobiliaria) cboUnidad.getSelectedItem();
        if (u == null) {
            return;
        }
        for (AdicionalVendible a : GestionComercial.listarAdicionales(Formato.codigoProyecto(u))) {
            modeloAdic.addElement(a);
        }
    }

    private void agregarCopropietario() {
        if (modeloCop.size() >= Venta.MAX_COPROPIETARIOS) {
            error("Maximo " + Venta.MAX_COPROPIETARIOS + " copropietarios.");
            return;
        }
        Copropietario c = new Copropietario(txtCopDni.getText().trim(), txtCopNombres.getText().trim(),
                txtCopApellidos.getText().trim());
        try {
            c.validar();
            modeloCop.addElement(c);
            txtCopDni.setText("");
            txtCopNombres.setText("");
            txtCopApellidos.setText("");
        } catch (ValidacionException ex) {
            error(ex.getMessage());
        }
    }

    private AdicionalVendible[] adicionalesElegidos() {
        List<AdicionalVendible> sel = lstAdic.getSelectedValuesList();
        AdicionalVendible[] arr = new AdicionalVendible[sel.size()];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = sel.get(i);
        }
        return arr;
    }

    private Copropietario[] copropietarios() {
        Copropietario[] arr = new Copropietario[modeloCop.size()];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = modeloCop.get(i);
        }
        return arr;
    }

    private void simular() {
        Cliente c = (Cliente) cboCliente.getSelectedItem();
        UnidadInmobiliaria u = (UnidadInmobiliaria) cboUnidad.getSelectedItem();
        if (c == null || u == null) {
            error("Seleccione un cliente y una unidad.");
            return;
        }
        double inicial;
        try {
            inicial = txtInicial.getText().trim().isEmpty() ? 0 : Formato.leerMonto(txtInicial.getText(), "Cuota inicial");
        } catch (ValidacionException ex) {
            error(ex.getMessage());
            return;
        }
        AdicionalVendible[] ad = adicionalesElegidos();
        CotizacionVenta cot = new CotizacionVenta(c, u, ad, ad.length, inicial, (Integer) spnCuotas.getValue());
        if (inicial == 0) {
            txtInicial.setText(String.valueOf(cot.getInicialMinima()));
            cot = new CotizacionVenta(c, u, ad, ad.length, cot.getInicialMinima(), (Integer) spnCuotas.getValue());
        }
        String aviso = c.validarElegibilidad(u.calcularPrecio());
        txtResumen.setText(cot.generarTexto() + (aviso == null ? "" : "\n\nATENCION: " + aviso)
                + (cot.getCuotaMensual() > cot.getLimiteCuota() ? "\n\nATENCION: la cuota supera el 30% del ingreso." : ""));
        txtResumen.setCaretPosition(0);
    }

    private void registrar() {
        try {
            double inicial = Formato.leerMonto(txtInicial.getText(), "Cuota inicial");
            AdicionalVendible[] ad = adicionalesElegidos();
            Copropietario[] cop = copropietarios();
            Venta v = registro.registrarVenta((Cliente) cboCliente.getSelectedItem(),
                    (UnidadInmobiliaria) cboUnidad.getSelectedItem(), sesion.getEmpleadoActual().getUsuario(),
                    cop, cop.length, ad, ad.length, inicial, (Integer) spnCuotas.getValue(), Reloj.hoy(),
                    crearRegistroEstado());
            txtResumen.setText(v.getCotizacion().generarTexto());
            JOptionPane.showMessageDialog(this, "Venta registrada con contrato N. " + v.getNroContratoTexto()
                    + "\nEstado: " + v.getEstado() + "\nLa separacion vence el " + Formato.fecha(v.getFechaLimiteFirma())
                    + "\nSe genero un cronograma de " + v.getCantidadCuotas() + " pagos.",
                    "Venta registrada", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            refrescarTabla();
        } catch (ValidacionException ex) {
            error("Venta rechazada:\n" + ex.getMessage());
        }
    }

    // La venta usa la sesion para cambiar el estado real de la unidad
    private RegistroEstadoUnidad crearRegistroEstado() {
        return new RegistroEstadoUnidad() {
            @Override
            public void cambiarEstado(String proyecto, String unidad, String estado) {
                sesion.cambiarEstadoUnidadPorVenta(proyecto, unidad, estado);
            }
        };
    }

    private void limpiar() {
        modeloCop.clear();
        txtInicial.setText("");
        spnCuotas.setValue(12);
        txtResumen.setText("");
        recargarCombos();
    }

    private void refrescarTabla() {
        registro.actualizarEstados(Reloj.hoy());
        filasMostradas = registro.buscar(txtBuscar.getText());
        modelo.setRowCount(0);
        for (Venta v : filasMostradas) {
            modelo.addRow(new Object[]{v.getNroContratoTexto(), Formato.fecha(v.getFechaSeparacion()),
                v.getCliente().getNombreCompleto(), Formato.codigoProyecto(v.getUnidad()) + " T" + v.getUnidad().getTorre()
                + " " + v.getUnidad().getCodigo(), v.getCliente().getModalidad(), Formato.moneda(v.getPrecioVenta()),
                v.getEstado(), Formato.moneda(v.getSaldoPendiente())});
        }
        lblContador.setText(filasMostradas.length + " ventas | fecha del sistema " + Formato.fecha(Reloj.hoy()));
    }

    private Venta ventaSeleccionada() {
        int fila = tabla.getSelectedRow();
        return (fila >= 0 && fila < filasMostradas.length) ? filasMostradas[fila] : null;
    }

    private void mostrarHistorial() {
        Venta v = ventaSeleccionada();
        if (v == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < v.getCantidadHistorial(); i++) {
            sb.append(v.getHistorial(i)).append('\n');
        }
        txtHistorial.setText(sb.toString());
        txtHistorial.setCaretPosition(0);
    }

    private void abrirPagos() {
        Venta v = ventaSeleccionada();
        if (v == null && filasMostradas.length == 0) {
            error("Aun no hay ventas registradas.");
            return;
        }
        new VentanaPagos(sesion, v).setVisible(true);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atencion", JOptionPane.ERROR_MESSAGE);
    }
}
