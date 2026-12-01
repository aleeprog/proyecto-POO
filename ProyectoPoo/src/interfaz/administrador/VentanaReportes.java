package interfaz.administrador;

import gestion.empleados.SesionEmpleado;
import gestion.obra.GestionObra;
import gestion.obra.GestionOperativa;
import gestion.ventas.GestionComercial;
import gestion.ventas.GestionVentas;
import interfaz.asesor.Estilo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.comprobantes.Comprobante;
import modelo.proyectos.Proyecto;
import modelo.reportes.Reporte;
import modelo.reportes.ReporteCarteraMorosa;
import modelo.reportes.ReporteIngresos;
import modelo.reportes.ReporteInventario;
import modelo.reportes.ReporteProductividadAsesores;
import modelo.reportes.ReporteProductividadIngenieros;
import modelo.unidades.UnidadInmobiliaria;
import modelo.ventas.Reloj;
import util.Formato;

// RF08 - Reportes gerenciales en tablas con totales, generados a partir de los
// arreglos de objetos. Incluye la vista por torre y piso con colores (RF10).
public class VentanaReportes extends JFrame {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String TODOS = "Todos los proyectos";

    private static final Color COLOR_DISPONIBLE = new Color(22, 128, 90);
    private static final Color COLOR_SEPARADA = new Color(180, 120, 20);
    private static final Color COLOR_VENDIDA = new Color(44, 90, 160);
    private static final Color COLOR_ENTREGADA = new Color(100, 70, 150);

    private final SesionEmpleado sesion;
    private final GestionVentas gestionVentas = GestionComercial.getGestionVentas();
    private final GestionObra gestionObra = GestionOperativa.getGestionObra();

    private final JComboBox<String> cboProyectoInv = Estilo.combo();
    private final JComboBox<String> cboProyectoMapa = Estilo.combo();
    private final JTextField txtDesde = Estilo.campo();
    private final JTextField txtHasta = Estilo.campo();
    private final JLabel lblFecha = Estilo.label("", Estilo.ETIQUETA, Estilo.ACENTO);

    private final JTable tablaInventario = Estilo.tabla(Estilo.modeloTabla());
    private final JTable tablaAsesores = Estilo.tabla(Estilo.modeloTabla());
    private final JTable tablaIngenieros = Estilo.tabla(Estilo.modeloTabla());
    private final JTable tablaMorosa = Estilo.tabla(Estilo.modeloTabla());
    private final JTable tablaIngresos = Estilo.tabla(Estilo.modeloTabla());
    private final JPanel panelMapa = new JPanel();

    // Ultimo reporte mostrado en cada tabla (para exportarlo como texto).
    private Reporte repInventario;
    private Reporte repAsesores;
    private Reporte repIngenieros;
    private Reporte repMorosa;
    private Reporte repIngresos;

    public VentanaReportes(SesionEmpleado sesion) {
        super("Reportes gerenciales | Sistema inmobiliario");

        // Los reportes gerenciales son para el Administrador (gerencia)
        if (sesion == null || !sesion.puedeGestionarEmpleados()) {
            throw new IllegalStateException("Acceso denegado a los reportes gerenciales.");
        }
        this.sesion = sesion;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1360, 820);
        setLocationRelativeTo(null);

        JPanel raiz = Estilo.raiz();
        JPanel encabezado = Estilo.encabezado("Reportes gerenciales",
                "Inventario, productividad del personal, cartera morosa e ingresos.", "RF08");
        raiz.add(encabezado, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.ETIQUETA);
        pestanas.setBackground(Estilo.PANEL);
        pestanas.setForeground(Estilo.TEXTO);
        pestanas.addTab("Inventario", crearPestanaInventario());
        pestanas.addTab("Vista por torre y piso", crearPestanaMapa());
        pestanas.addTab("Productividad del personal", crearPestanaProductividad());
        pestanas.addTab("Cartera morosa", crearPestanaMorosa());
        pestanas.addTab("Ingresos", crearPestanaIngresos());
        pestanas.addChangeListener(e -> actualizarTodo());
        raiz.add(pestanas, BorderLayout.CENTER);
        setContentPane(raiz);

        cargarProyectos();
        // Por defecto: desde el primer comprobante emitido hasta hoy.
        LocalDate hoy = Reloj.hoy();
        LocalDate desde = hoy.withDayOfMonth(1);
        for (Comprobante c : gestionVentas.listarComprobantes()) {
            if (c.getFecha().isBefore(desde)) {
                desde = c.getFecha();
            }
        }
        txtDesde.setText(desde.format(FECHA));
        txtHasta.setText(hoy.format(FECHA));
        actualizarTodo();
    }

    // ================================================================== pestanas

    private JPanel crearPestanaInventario() {
        JPanel filtros = filaFiltros();
        filtros.add(Estilo.etiqueta("Proyecto:"));
        cboProyectoInv.setPreferredSize(new Dimension(260, 34));
        filtros.add(cboProyectoInv);
        cboProyectoInv.addActionListener(e -> mostrarInventario());
        return pestana(filtros, tablaInventario, () -> repInventario);
    }

    private JPanel crearPestanaProductividad() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 14));
        panel.setBackground(Estilo.FONDO);
        panel.add(pestana(tituloFiltro("Asesores inmobiliarios: ventas cerradas y monto vendido"),
                tablaAsesores, () -> repAsesores));
        panel.add(pestana(tituloFiltro("Ingenieros residentes: avance de obra registrado por proyecto"),
                tablaIngenieros, () -> repIngenieros));
        return panel;
    }

    private JPanel crearPestanaMorosa() {
        JPanel filtros = filaFiltros();
        filtros.add(lblFecha);
        return pestana(filtros, tablaMorosa, () -> repMorosa);
    }

    private JPanel crearPestanaIngresos() {
        JPanel filtros = filaFiltros();
        txtDesde.setPreferredSize(new Dimension(120, 34));
        txtHasta.setPreferredSize(new Dimension(120, 34));
        filtros.add(Estilo.etiqueta("Desde (dd/mm/aaaa):"));
        filtros.add(txtDesde);
        filtros.add(Estilo.etiqueta("Hasta:"));
        filtros.add(txtHasta);
        JButton btnGenerar = Estilo.boton("Generar", Estilo.PRIMARIO);
        btnGenerar.setPreferredSize(new Dimension(110, 34));
        btnGenerar.addActionListener(e -> mostrarIngresos(true));
        filtros.add(btnGenerar);
        JPanel panel = pestana(filtros, tablaIngresos, () -> repIngresos);
        panel.add(Estilo.texto("Cada pago se reparte entre unidad, adicionales y paquetes en la misma proporcion"
                + " que tienen en el precio de venta. Los intereses moratorios se muestran aparte."),
                BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPestanaMapa() {
        JPanel card = Estilo.tarjeta();
        JPanel filtros = filaFiltros();
        filtros.add(Estilo.etiqueta("Proyecto:"));
        cboProyectoMapa.setPreferredSize(new Dimension(260, 34));
        filtros.add(cboProyectoMapa);
        filtros.add(leyenda("Disponible", COLOR_DISPONIBLE));
        filtros.add(leyenda("Separada", COLOR_SEPARADA));
        filtros.add(leyenda("Vendida", COLOR_VENDIDA));
        filtros.add(leyenda("Entregada", COLOR_ENTREGADA));
        cboProyectoMapa.addActionListener(e -> mostrarMapa());
        card.add(filtros, BorderLayout.NORTH);
        panelMapa.setBackground(Estilo.CAMPO);
        JScrollPane sp = Estilo.scroll(panelMapa);
        sp.getHorizontalScrollBar().setUnitIncrement(16);
        card.add(sp, BorderLayout.CENTER);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Estilo.FONDO);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // Tarjeta con filtros arriba, la tabla del reporte y un boton para verlo en texto.
    private JPanel pestana(JPanel filtros, JTable tabla, ProveedorReporte proveedor) {
        JPanel card = Estilo.tarjeta();
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(filtros, BorderLayout.CENTER);
        JButton btnTexto = Estilo.boton("Ver como texto", Estilo.NEUTRO);
        btnTexto.addActionListener(e -> verComoTexto(proveedor.obtener()));
        arriba.add(btnTexto, BorderLayout.EAST);
        card.add(arriba, BorderLayout.NORTH);
        card.add(Estilo.scroll(tabla), BorderLayout.CENTER);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Estilo.FONDO);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // ================================================================== datos

    private void actualizarTodo() {
        gestionVentas.actualizarEstados(Reloj.hoy());
        lblFecha.setText("Fecha de corte: " + Formato.fecha(Reloj.hoy()));
        mostrarInventario();
        mostrarMapa();
        repAsesores = new ReporteProductividadAsesores(sesion.listarEmpleados(), gestionVentas.listar());
        mostrar(tablaAsesores, repAsesores);
        repIngenieros = new ReporteProductividadIngenieros(sesion.listarEmpleados(), sesion.listarProyectos(),
                gestionObra);
        mostrar(tablaIngenieros, repIngenieros);
        repMorosa = new ReporteCarteraMorosa(gestionVentas.listar(), Reloj.hoy());
        mostrar(tablaMorosa, repMorosa);
        mostrarIngresos(false);
    }

    private void mostrarInventario() {
        String seleccion = (String) cboProyectoInv.getSelectedItem();
        repInventario = new ReporteInventario(sesion.listarUnidades(), codigoDe(seleccion));
        mostrar(tablaInventario, repInventario);
    }

    private void mostrarIngresos(boolean avisarError) {
        try {
            LocalDate desde = LocalDate.parse(txtDesde.getText().trim(), FECHA);
            LocalDate hasta = LocalDate.parse(txtHasta.getText().trim(), FECHA);
            if (hasta.isBefore(desde)) {
                if (avisarError) {
                    JOptionPane.showMessageDialog(this, "La fecha final no puede ser anterior a la inicial.",
                            "Rango no valido", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }
            repIngresos = new ReporteIngresos(gestionVentas.listarComprobantes(), gestionVentas.listar(), desde,
                    hasta);
            mostrar(tablaIngresos, repIngresos);
        } catch (DateTimeParseException ex) {
            if (avisarError) {
                JOptionPane.showMessageDialog(this, "Ingrese las fechas con el formato dd/mm/aaaa.",
                        "Fecha no valida", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Polimorfismo: cualquier Reporte se muestra con este mismo metodo.
    private void mostrar(JTable tabla, Reporte reporte) {
        DefaultTableModel modelo = Estilo.modeloTabla(reporte.getColumnas());
        for (Object[] fila : reporte.generarFilas()) {
            modelo.addRow(fila);
        }
        modelo.addRow(reporte.getFilaTotales());
        tabla.setModel(modelo);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean foco,
                    int fila, int col) {
                super.getTableCellRendererComponent(t, value, sel, foco, fila, col);
                boolean total = fila == t.getRowCount() - 1;
                setFont(total ? Estilo.ETIQUETA : Estilo.PEQUENA);
                if (!sel) {
                    setBackground(total ? Estilo.PANEL : Estilo.CAMPO);
                    setForeground(total ? Estilo.ACENTO : Estilo.TEXTO);
                }
                setHorizontalAlignment(col == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                return this;
            }
        };
        for (int c = 0; c < tabla.getColumnCount(); c++) {
            tabla.getColumnModel().getColumn(c).setCellRenderer(renderer);
        }
    }

    // Dibuja cada torre con sus pisos (de arriba hacia abajo) y sus unidades en colores.
    private void mostrarMapa() {
        panelMapa.removeAll();
        String codigo = codigoDe((String) cboProyectoMapa.getSelectedItem());
        Proyecto proyecto = codigo.isEmpty() ? null : sesion.buscarProyecto(codigo);
        if (proyecto == null) {
            panelMapa.setLayout(new FlowLayout(FlowLayout.LEFT));
            panelMapa.add(Estilo.texto("Seleccione un proyecto."));
            panelMapa.revalidate();
            panelMapa.repaint();
            return;
        }
        UnidadInmobiliaria[] unidades = sesion.listarUnidadesPorProyecto(codigo);
        panelMapa.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 16));
        for (int t = 1; t <= proyecto.getCantidadTorres(); t++) {
            panelMapa.add(crearTorre(proyecto, t, unidades));
        }
        panelMapa.revalidate();
        panelMapa.repaint();
    }

    private JPanel crearTorre(Proyecto proyecto, int torre, UnidadInmobiliaria[] unidades) {
        JPanel columna = new JPanel();
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        columna.setBackground(Estilo.PANEL);
        columna.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        columna.add(Estilo.label("Torre " + torre, Estilo.SUBTITULO, Estilo.TEXTO));
        columna.add(Estilo.label("Avance de obra: " + gestionObra.getAvancePonderado(proyecto.getCodigo(), torre)
                + "%", Estilo.PEQUENA, Estilo.ACENTO));
        int maxPiso = proyecto.getCantidadPisos();
        for (UnidadInmobiliaria u : unidades) {
            if (u.getTorre() == torre) {
                maxPiso = Math.max(maxPiso, u.getPiso());
            }
        }
        for (int piso = maxPiso; piso >= 1; piso--) {
            JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
            fila.setOpaque(false);
            JLabel lblPiso = Estilo.label(String.format("P%02d", piso), Estilo.PEQUENA, Estilo.TEXTO_SUAVE);
            lblPiso.setPreferredSize(new Dimension(32, 24));
            fila.add(lblPiso);
            int enPiso = 0;
            for (UnidadInmobiliaria u : unidades) {
                if (u.getTorre() == torre && u.getPiso() == piso) {
                    fila.add(celdaUnidad(u));
                    enPiso++;
                }
            }
            if (enPiso == 0) {
                fila.add(Estilo.label("-", Estilo.PEQUENA, Estilo.BORDE));
            }
            fila.setAlignmentX(Component.LEFT_ALIGNMENT);
            columna.add(fila);
        }
        return columna;
    }

    private JLabel celdaUnidad(UnidadInmobiliaria u) {
        JLabel celda = new JLabel(u.getCodigo(), SwingConstants.CENTER);
        celda.setOpaque(true);
        celda.setBackground(colorDe(u.getEstado()));
        celda.setForeground(Color.WHITE);
        celda.setFont(new Font("Segoe UI", Font.BOLD, 11));
        celda.setPreferredSize(new Dimension(58, 24));
        celda.setToolTipText(u.getTipo() + " | " + u.getEstado() + " | " + u.getNumeroDormitorios() + " dorm. | "
                + u.getAreaTechada() + " m2 | " + Formato.moneda(u.calcularPrecio()));
        return celda;
    }

    private Color colorDe(String estado) {
        if (UnidadInmobiliaria.SEPARADA.equalsIgnoreCase(estado)) {
            return COLOR_SEPARADA;
        }
        if (UnidadInmobiliaria.VENDIDA.equalsIgnoreCase(estado)) {
            return COLOR_VENDIDA;
        }
        if (UnidadInmobiliaria.ENTREGADA.equalsIgnoreCase(estado)) {
            return COLOR_ENTREGADA;
        }
        return COLOR_DISPONIBLE;
    }

    // ================================================================== apoyo

    private void cargarProyectos() {
        cboProyectoInv.addItem(TODOS);
        for (Proyecto p : sesion.listarProyectos()) {
            cboProyectoInv.addItem(p.toString());
            cboProyectoMapa.addItem(p.toString());
        }
    }

    // El combo muestra "P001 - Nombre - Distrito"; el codigo es lo que va antes del primer " - ".
    private String codigoDe(String seleccion) {
        if (seleccion == null || TODOS.equals(seleccion)) {
            return "";
        }
        int pos = seleccion.indexOf(" - ");
        return pos < 0 ? seleccion : seleccion.substring(0, pos);
    }

    private void verComoTexto(Reporte reporte) {
        if (reporte == null) {
            return;
        }
        JTextArea area = Estilo.areaTexto();
        area.setText(reporte.generarTexto());
        area.setCaretPosition(0);
        JScrollPane sp = Estilo.scroll(area);
        sp.setPreferredSize(new Dimension(900, 420));
        JOptionPane.showMessageDialog(this, sp, reporte.getTitulo(), JOptionPane.PLAIN_MESSAGE);
    }

    private JPanel filaFiltros() {
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtros.setOpaque(false);
        return filtros;
    }

    private JPanel tituloFiltro(String titulo) {
        JPanel filtros = filaFiltros();
        filtros.add(Estilo.subtitulo(titulo));
        return filtros;
    }

    private JLabel leyenda(String texto, Color color) {
        JLabel l = new JLabel(" " + texto + " ");
        l.setOpaque(true);
        l.setBackground(color);
        l.setForeground(Color.WHITE);
        l.setFont(Estilo.ETIQUETA);
        return l;
    }

    // Permite que el boton "Ver como texto" use el reporte vigente de cada pestana.
    private interface ProveedorReporte {
        Reporte obtener();
    }
}
