package interfaz.administrador;

import gestion.empleados.SesionEmpleado;
import modelo.proyectos.Proyecto;
import modelo.unidades.Duplex;
import modelo.unidades.Flat;
import modelo.unidades.Penthouse;
import modelo.unidades.UnidadInmobiliaria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.Locale;
import java.util.regex.Pattern;

public class VentanaPrecios extends JFrame {

    private static final Color FONDO = new Color(14, 20, 31);
    private static final Color TARJETA = new Color(25, 34, 49);
    private static final Color CAMPO = new Color(17, 26, 40);
    private static final Color TEXTO = new Color(238, 243, 250);
    private static final Color SECUNDARIO = new Color(155, 169, 188);
    private static final Color AZUL = new Color(48, 125, 246);
    private static final Color BORDE = new Color(48, 63, 83);
    private static final Color ROJO = new Color(166, 61, 78);

    private final SesionEmpleado sesion;

    private JComboBox<Proyecto> comboProyecto;
    private JTextField campoBuscar;
    private JTextField campoPrecioBase;
    private JTextField campoRecargoFlat;
    private JTextField campoRecargoVista;
    private JTextField campoRecargoAzotea;

    private JLabel etiquetaUnidad;
    private JLabel etiquetaTipo;
    private JLabel etiquetaPrecioCalculado;
    private JLabel etiquetaCantidad;
    private JLabel etiquetaNotaTipo;

    private JPanel filaRecargoFlat;
    private JPanel filaRecargoVista;
    private JPanel filaRecargoAzotea;

    private JTable tablaUnidades;
    private DefaultTableModel modeloTabla;
    private TableRowSorter<DefaultTableModel> ordenadorTabla;

    private UnidadInmobiliaria unidadSeleccionada;
    private boolean cargandoProyectos;
    private boolean cargandoTabla;

    public VentanaPrecios(SesionEmpleado sesion) {

        if (sesion == null || !sesion.estaAutenticado()) {
            throw new IllegalArgumentException(
                    "Se necesita una sesion autenticada para abrir esta ventana.");
        }

        if (!sesion.puedeModificarUnidades()
                || !sesion.puedeModificarPrecios()) {
            throw new IllegalArgumentException(
                    "El usuario no tiene permisos para modificar precios.");
        }

        this.sesion = sesion;

        setTitle("Precios y recargos | Sistema inmobiliario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        setContentPane(crearContenido());
        cargarProyectos();
    }

    // Crear el contenido principal
    private JPanel crearContenido() {

        JPanel principal = new JPanel(new BorderLayout(0, 18));
        principal.setBackground(FONDO);
        principal.setBorder(new EmptyBorder(25, 28, 25, 28));

        principal.add(crearEncabezado(), BorderLayout.NORTH);

        JSplitPane division = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                crearPanelEdicion(),
                crearPanelListado());

        division.setBorder(null);
        division.setDividerSize(8);
        division.setResizeWeight(0.36);
        division.setDividerLocation(410);
        division.setBackground(FONDO);

        principal.add(division, BorderLayout.CENTER);

        return principal;
    }

    // Crear encabezado
    private JPanel crearEncabezado() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel titulo = etiqueta("Precios y recargos", TEXTO, 25, true);
        JLabel subtitulo = etiqueta(
                "Actualiza los valores economicos de las unidades inmobiliarias.",
                SECUNDARIO, 12, false);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(subtitulo);

        JLabel referencia = etiqueta(
                "RF02", new Color(125, 180, 255), 12, true);

        panel.add(textos, BorderLayout.WEST);
        panel.add(referencia, BorderLayout.EAST);

        return panel;
    }

    // Crear panel de edicion de precios
    private JPanel crearPanelEdicion() {

        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(TARJETA);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel formulario = new JPanel();
        formulario.setOpaque(false);
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));

        formulario.add(etiqueta(
                "Editar precios de unidad", TEXTO, 17, true));
        formulario.add(Box.createVerticalStrut(5));
        formulario.add(etiqueta(
                "Selecciona una unidad de la tabla para modificar sus valores.",
                SECUNDARIO, 11, false));
        formulario.add(Box.createVerticalStrut(18));

        comboProyecto = new JComboBox<>();
        estilizarCombo(comboProyecto);
        comboProyecto.addActionListener(e -> {
            if (!cargandoProyectos) {
                cargarUnidades();
            }
        });
        formulario.add(crearCampo("Proyecto", comboProyecto));

        etiquetaUnidad = etiqueta(
                "Ninguna unidad seleccionada", TEXTO, 13, true);
        etiquetaTipo = etiqueta(
                "Tipo: --", SECUNDARIO, 11, false);

        JPanel informacionUnidad = new JPanel();
        informacionUnidad.setOpaque(false);
        informacionUnidad.setLayout(new BoxLayout(
                informacionUnidad, BoxLayout.Y_AXIS));
        informacionUnidad.setBorder(new EmptyBorder(12, 0, 12, 0));
        informacionUnidad.add(etiquetaUnidad);
        informacionUnidad.add(Box.createVerticalStrut(4));
        informacionUnidad.add(etiquetaTipo);

        formulario.add(informacionUnidad);

        campoPrecioBase = crearCampoTexto();
        formulario.add(crearCampo(
                "Precio base por m2 (S/)", campoPrecioBase));

        campoRecargoFlat = crearCampoTexto();
        filaRecargoFlat = crearCampo(
                "Recargo por piso desde el quinto (S/)",
                campoRecargoFlat);
        formulario.add(filaRecargoFlat);

        campoRecargoVista = crearCampoTexto();
        filaRecargoVista = crearCampo(
                "Recargo premium por vista (S/)",
                campoRecargoVista);
        formulario.add(filaRecargoVista);

        campoRecargoAzotea = crearCampoTexto();
        filaRecargoAzotea = crearCampo(
                "Recargo por azotea privada (S/)",
                campoRecargoAzotea);
        formulario.add(filaRecargoAzotea);

        etiquetaNotaTipo = etiqueta(
                "Los Duplex valorizan el area libre al 50%.",
                SECUNDARIO, 11, false);
        etiquetaNotaTipo.setBorder(new EmptyBorder(8, 0, 8, 0));
        formulario.add(etiquetaNotaTipo);

        JPanel panelPrecio = new JPanel(new BorderLayout());
        panelPrecio.setBackground(CAMPO);
        panelPrecio.setBorder(new EmptyBorder(12, 12, 12, 12));

        panelPrecio.add(
                etiqueta("Precio calculado", SECUNDARIO, 11, false),
                BorderLayout.WEST);

        etiquetaPrecioCalculado = etiqueta(
                "S/ --", new Color(125, 180, 255), 17, true);
        panelPrecio.add(etiquetaPrecioCalculado, BorderLayout.EAST);
        panelPrecio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        formulario.add(Box.createVerticalStrut(10));
        formulario.add(panelPrecio);
        formulario.add(Box.createVerticalStrut(15));

        JButton botonGuardar = crearBoton(
                "Guardar cambios", AZUL, this::guardarPrecios);
        JButton botonLimpiar = crearBoton(
                "Limpiar", new Color(62, 77, 98), this::limpiarFormulario);

        JPanel botones = new JPanel(new GridLayout(1, 2, 10, 0));
        botones.setOpaque(false);
        botones.add(botonGuardar);
        botones.add(botonLimpiar);
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        formulario.add(botones);

        JScrollPane scroll = new JScrollPane(formulario);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(TARJETA);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        panel.add(scroll, BorderLayout.CENTER);

        agregarEscuchasPrecio();

        actualizarCamposTipo(null);

        return panel;
    }

    // Crear panel con el listado de unidades
    private JPanel crearPanelListado() {

        JPanel panel = new JPanel(new BorderLayout(0, 13));
        panel.setBackground(TARJETA);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        encabezado.add(etiqueta(
                "Unidades y precios registrados", TEXTO, 17, true));

        etiquetaCantidad = etiqueta(
                "Selecciona un proyecto para consultar sus unidades.",
                SECUNDARIO, 11, false);
        encabezado.add(Box.createVerticalStrut(5));
        encabezado.add(etiquetaCantidad);

        JPanel barraBusqueda = new JPanel(new BorderLayout(10, 0));
        barraBusqueda.setOpaque(false);

        campoBuscar = crearCampoTexto();
        campoBuscar.setToolTipText("Buscar por codigo o tipo de unidad");

        JButton botonActualizar = crearBoton(
                "Actualizar", new Color(62, 77, 98), this::cargarUnidades);

        barraBusqueda.add(campoBuscar, BorderLayout.CENTER);
        barraBusqueda.add(botonActualizar, BorderLayout.EAST);

        JPanel zonaSuperior = new JPanel(new BorderLayout(0, 12));
        zonaSuperior.setOpaque(false);
        zonaSuperior.add(encabezado, BorderLayout.NORTH);
        zonaSuperior.add(barraBusqueda, BorderLayout.SOUTH);

        String[] columnas = {
            "Proyecto", "Codigo", "Tipo",
            "Precio base/m2", "Recargos", "Precio calculado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaUnidades = new JTable(modeloTabla);
        tablaUnidades.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        tablaUnidades.setRowHeight(31);
        tablaUnidades.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tablaUnidades.setBackground(CAMPO);
        tablaUnidades.setForeground(TEXTO);
        tablaUnidades.setSelectionBackground(AZUL);
        tablaUnidades.setSelectionForeground(Color.WHITE);
        tablaUnidades.setGridColor(BORDE);
        tablaUnidades.setFillsViewportHeight(true);
        tablaUnidades.setAutoCreateRowSorter(false);

        tablaUnidades.getTableHeader().setBackground(
                new Color(31, 45, 64));
        tablaUnidades.getTableHeader().setForeground(TEXTO);
        tablaUnidades.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 11));
        tablaUnidades.getTableHeader().setReorderingAllowed(false);

        ordenadorTabla = new TableRowSorter<>(modeloTabla);
        tablaUnidades.setRowSorter(ordenadorTabla);

        tablaUnidades.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !cargandoTabla) {
                cargarUnidadSeleccionada();
            }
        });

        campoBuscar.getDocument().addDocumentListener(
                new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarTabla();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarTabla();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarTabla();
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaUnidades);
        scrollTabla.setBorder(new LineBorder(BORDE));
        scrollTabla.getViewport().setBackground(CAMPO);

        panel.add(zonaSuperior, BorderLayout.NORTH);
        panel.add(scrollTabla, BorderLayout.CENTER);

        return panel;
    }

    // Cargar los proyectos disponibles
    private void cargarProyectos() {

        cargandoProyectos = true;
        comboProyecto.removeAllItems();

        Proyecto[] proyectos = sesion.listarProyectos();

        for (Proyecto proyecto : proyectos) {
            comboProyecto.addItem(proyecto);
        }

        if (proyectos.length > 0) {
            comboProyecto.setSelectedIndex(0);
        }

        cargandoProyectos = false;

        if (proyectos.length > 0) {
            cargarUnidades();
        } else {
            modeloTabla.setRowCount(0);
            etiquetaCantidad.setText("No hay proyectos registrados.");
            limpiarFormulario();
        }
    }

    // Cargar las unidades del proyecto seleccionado
    private void cargarUnidades() {

        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        cargandoTabla = true;
        modeloTabla.setRowCount(0);
        tablaUnidades.clearSelection();
        cargandoTabla = false;

        limpiarFormulario();

        if (proyecto == null) {
            etiquetaCantidad.setText("No hay proyectos disponibles.");
            return;
        }

        UnidadInmobiliaria[] unidades =
                sesion.listarUnidadesPorProyecto(proyecto.getCodigo());

        for (UnidadInmobiliaria unidad : unidades) {
            modeloTabla.addRow(new Object[]{
                proyecto.getCodigo(),
                unidad.getCodigo(),
                unidad.getTipo(),
                formatoPrecio(unidad.getPrecioBasePorMetroCuadrado()),
                obtenerResumenRecargos(unidad),
                formatoPrecio(unidad.calcularPrecio())
            });
        }

        etiquetaCantidad.setText(
                unidades.length + (unidades.length == 1
                        ? " unidad encontrada"
                        : " unidades encontradas"));
    }

    // Obtener el resumen de recargos de una unidad
    private String obtenerResumenRecargos(UnidadInmobiliaria unidad) {

        if (unidad instanceof Flat) {
            Flat flat = (Flat) unidad;
            return "Piso: " + formatoPrecio(flat.getRecargoPorPiso());
        }

        if (unidad instanceof Penthouse) {
            Penthouse penthouse = (Penthouse) unidad;
            return "Vista: " + formatoPrecio(penthouse.getRecargoPorVista())
                    + " | Azotea: "
                    + formatoPrecio(penthouse.getRecargoPorAzoteaPrivada());
        }

        return "Sin recargos adicionales";
    }

    // Cargar la unidad seleccionada en la tabla
    private void cargarUnidadSeleccionada() {

        int filaVista = tablaUnidades.getSelectedRow();

        if (filaVista < 0) {
            return;
        }

        int filaModelo = tablaUnidades.convertRowIndexToModel(filaVista);
        String codigoUnidad = String.valueOf(
                modeloTabla.getValueAt(filaModelo, 1));

        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        if (proyecto == null) {
            return;
        }

        UnidadInmobiliaria unidad = sesion.buscarUnidad(
                proyecto.getCodigo(), codigoUnidad);

        if (unidad == null) {
            mostrarMensaje(
                    "No se pudo recuperar la unidad seleccionada.",
                    "Unidad no encontrada",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        cargarUnidad(unidad);
    }

    // Mostrar los precios actuales de la unidad
    private void cargarUnidad(UnidadInmobiliaria unidad) {

        unidadSeleccionada = unidad;

        etiquetaUnidad.setText(
                "Unidad: " + unidad.getCodigo());
        etiquetaTipo.setText(
                "Tipo: " + unidad.getTipo());

        campoPrecioBase.setText(
                formatoDecimal(unidad.getPrecioBasePorMetroCuadrado()));

        campoRecargoFlat.setText("");
        campoRecargoVista.setText("");
        campoRecargoAzotea.setText("");

        if (unidad instanceof Flat) {
            Flat flat = (Flat) unidad;
            campoRecargoFlat.setText(
                    formatoDecimal(flat.getRecargoPorPiso()));
        }

        if (unidad instanceof Penthouse) {
            Penthouse penthouse = (Penthouse) unidad;
            campoRecargoVista.setText(
                    formatoDecimal(penthouse.getRecargoPorVista()));
            campoRecargoAzotea.setText(
                    formatoDecimal(penthouse.getRecargoPorAzoteaPrivada()));
        }

        actualizarCamposTipo(unidad);
        actualizarPrecioCalculado();
    }

    // Mostrar los campos de recargos segun el tipo de unidad
    private void actualizarCamposTipo(UnidadInmobiliaria unidad) {

        boolean esFlat = unidad instanceof Flat;
        boolean esPenthouse = unidad instanceof Penthouse;

        filaRecargoFlat.setVisible(esFlat);
        filaRecargoVista.setVisible(esPenthouse);
        filaRecargoAzotea.setVisible(esPenthouse);

        if (unidad == null) {
            etiquetaNotaTipo.setText(
                    "Selecciona una unidad para editar sus precios.");
        } else if (unidad instanceof Duplex) {
            etiquetaNotaTipo.setText(
                    "Duplex: el area libre se valoriza al 50% del precio base.");
        } else if (unidad instanceof Flat) {
            etiquetaNotaTipo.setText(
                    "Flat: aplica recargo por cada piso desde el quinto.");
        } else {
            etiquetaNotaTipo.setText(
                    "Penthouse: aplica recargos por vista y azotea privada.");
        }

        filaRecargoFlat.getParent().revalidate();
        filaRecargoFlat.getParent().repaint();
    }

    // Guardar los precios y recargos de la unidad seleccionada
    private void guardarPrecios() {

        if (unidadSeleccionada == null) {
            mostrarMensaje(
                    "Selecciona una unidad de la tabla antes de guardar.",
                    "Unidad no seleccionada",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double precioBase = convertirDecimal(campoPrecioBase.getText());

            double recargoFlat = unidadSeleccionada instanceof Flat
                    ? leerRecargo(campoRecargoFlat) : 0;

            double recargoVista = unidadSeleccionada instanceof Penthouse
                    ? leerRecargo(campoRecargoVista) : 0;

            double recargoAzotea = unidadSeleccionada instanceof Penthouse
                    ? leerRecargo(campoRecargoAzotea) : 0;

            if (!Double.isFinite(precioBase) || precioBase <= 0) {
                throw new IllegalArgumentException(
                        "El precio base debe ser un numero mayor que cero.");
            }

            if (!Double.isFinite(recargoFlat)
                    || !Double.isFinite(recargoVista)
                    || !Double.isFinite(recargoAzotea)
                    || recargoFlat < 0
                    || recargoVista < 0
                    || recargoAzotea < 0) {
                throw new IllegalArgumentException(
                        "Los recargos deben ser numeros validos y no negativos.");
            }

            Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

            if (proyecto == null) {
                throw new IllegalArgumentException(
                        "Selecciona un proyecto.");
            }

            String resultado = sesion.modificarPreciosUnidad(
                    proyecto.getCodigo(),
                    unidadSeleccionada.getCodigo(),
                    precioBase,
                    recargoFlat,
                    recargoVista,
                    recargoAzotea);

            if (!resultado.startsWith(
                    "Precios y recargos actualizados correctamente")) {
                mostrarMensaje(
                        resultado,
                        "No se pudieron actualizar los precios",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String codigoActualizado = unidadSeleccionada.getCodigo();

            mostrarMensaje(
                    resultado,
                    "Actualizacion correcta",
                    JOptionPane.INFORMATION_MESSAGE);

            cargarUnidades();
            seleccionarUnidad(codigoActualizado);

        } catch (NumberFormatException ex) {
            mostrarMensaje(
                    "Ingresa valores numericos validos. Puedes utilizar punto o coma decimal.",
                    "Datos no validos",
                    JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(
                    ex.getMessage(),
                    "Datos no validos",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // Seleccionar una unidad despues de actualizar la tabla
    private void seleccionarUnidad(String codigoUnidad) {

        for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
            String codigo = String.valueOf(
                    modeloTabla.getValueAt(fila, 1));

            if (codigo.equalsIgnoreCase(codigoUnidad)) {
                int filaVista = tablaUnidades.convertRowIndexToView(fila);

                if (filaVista >= 0) {
                    tablaUnidades.setRowSelectionInterval(
                            filaVista, filaVista);
                    tablaUnidades.scrollRectToVisible(
                            tablaUnidades.getCellRect(filaVista, 0, true));
                }
                return;
            }
        }
    }

    // Calcular el precio estimado mediante el metodo polimorfico
    private void actualizarPrecioCalculado() {

        if (unidadSeleccionada == null) {
            etiquetaPrecioCalculado.setText("S/ --");
            return;
        }

        try {
            double precioBase = convertirDecimal(campoPrecioBase.getText());

            double recargoFlat = unidadSeleccionada instanceof Flat
                    ? leerRecargo(campoRecargoFlat) : 0;

            double recargoVista = unidadSeleccionada instanceof Penthouse
                    ? leerRecargo(campoRecargoVista) : 0;

            double recargoAzotea = unidadSeleccionada instanceof Penthouse
                    ? leerRecargo(campoRecargoAzotea) : 0;

            UnidadInmobiliaria temporal = crearUnidadTemporal(
                    unidadSeleccionada,
                    precioBase,
                    recargoFlat,
                    recargoVista,
                    recargoAzotea);

            etiquetaPrecioCalculado.setText(
                    formatoPrecio(temporal.calcularPrecio()));

        } catch (RuntimeException ex) {
            etiquetaPrecioCalculado.setText("S/ --");
        }
    }

    // Crear una copia temporal para utilizar el calculo polimorfico existente
    private UnidadInmobiliaria crearUnidadTemporal(
            UnidadInmobiliaria original,
            double precioBase,
            double recargoFlat,
            double recargoVista,
            double recargoAzotea) {

        Proyecto proyecto = original.getProyecto();

        if (original instanceof Flat) {
            return new Flat(
                    original.getCodigo(),
                    proyecto,
                    original.getTorre(),
                    original.getPiso(),
                    original.getAreaTechada(),
                    original.getAreaLibre(),
                    original.getNumeroDormitorios(),
                    original.getVista(),
                    precioBase,
                    original.getEstado(),
                    recargoFlat);
        }

        if (original instanceof Duplex) {
            return new Duplex(
                    original.getCodigo(),
                    proyecto,
                    original.getTorre(),
                    original.getPiso(),
                    original.getAreaTechada(),
                    original.getAreaLibre(),
                    original.getNumeroDormitorios(),
                    original.getVista(),
                    precioBase,
                    original.getEstado());
        }

        Penthouse penthouse = (Penthouse) original;

        return new Penthouse(
                original.getCodigo(),
                proyecto,
                original.getTorre(),
                original.getPiso(),
                original.getAreaTechada(),
                original.getAreaLibre(),
                original.getNumeroDormitorios(),
                original.getVista(),
                precioBase,
                original.getEstado(),
                recargoVista,
                recargoAzotea);
    }

    // Limpiar el formulario
    private void limpiarFormulario() {

        unidadSeleccionada = null;

        etiquetaUnidad.setText("Ninguna unidad seleccionada");
        etiquetaTipo.setText("Tipo: --");

        campoPrecioBase.setText("");
        campoRecargoFlat.setText("");
        campoRecargoVista.setText("");
        campoRecargoAzotea.setText("");

        actualizarCamposTipo(null);
        etiquetaPrecioCalculado.setText("S/ --");
    }

    // Filtrar unidades por codigo o tipo
    private void filtrarTabla() {

        if (ordenadorTabla == null) {
            return;
        }

        String texto = campoBuscar.getText().trim();

        if (texto.isEmpty()) {
            ordenadorTabla.setRowFilter(null);
        } else {
            ordenadorTabla.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(texto), 1, 2));
        }
    }

    // Escuchar cambios en los campos de precio
    private void agregarEscuchasPrecio() {

        JTextField[] campos = {
            campoPrecioBase,
            campoRecargoFlat,
            campoRecargoVista,
            campoRecargoAzotea
        };

        for (JTextField campo : campos) {
            campo.getDocument().addDocumentListener(
                    new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    actualizarPrecioCalculado();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    actualizarPrecioCalculado();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    actualizarPrecioCalculado();
                }
            });
        }
    }

    // Crear un campo de formulario
    private JPanel crearCampo(String titulo, JComponent componente) {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(new EmptyBorder(0, 0, 12, 0));

        JLabel label = etiqueta(titulo, SECUNDARIO, 11, true);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        componente.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 38));

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(componente);

        panel.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 68));

        return panel;
    }

    // Crear un campo de texto
    private JTextField crearCampoTexto() {

        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setBackground(CAMPO);
        campo.setBorder(new LineBorder(BORDE));
        campo.setPreferredSize(new Dimension(200, 36));
        campo.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 38));

        return campo;
    }

    // Aplicar estilo al selector de proyectos
    private void estilizarCombo(JComboBox<?> combo) {

        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setForeground(TEXTO);
        combo.setBackground(CAMPO);
        combo.setPreferredSize(new Dimension(200, 36));
        combo.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 38));
    }

    // Crear boton
    private JButton crearBoton(
            String texto,
            Color fondo,
            Runnable accion) {

        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 11));
        boton.setForeground(Color.WHITE);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(11, 12, 11, 12));
        boton.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR));
        boton.addActionListener(e -> accion.run());

        return boton;
    }

    // Crear etiqueta
    private JLabel etiqueta(
            String texto,
            Color color,
            int tamano,
            boolean negrita) {

        JLabel label = new JLabel(texto);
        label.setForeground(color);
        label.setFont(new Font(
                "Segoe UI",
                negrita ? Font.BOLD : Font.PLAIN,
                tamano));

        return label;
    }

    // Convertir texto decimal aceptando punto o coma
    private double convertirDecimal(String texto) {
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    // Leer un recargo y considerar cero si esta vacio
    private double leerRecargo(JTextField campo) {

        if (campo.getText().trim().isEmpty()) {
            return 0;
        }

        return convertirDecimal(campo.getText());
    }

    // Formatear un importe en soles
    private String formatoPrecio(double precio) {
        return String.format(Locale.US, "S/ %,.2f", precio);
    }

    // Formatear un numero decimal
    private String formatoDecimal(double valor) {
        return String.format(Locale.US, "%.2f", valor);
    }

    // Mostrar un mensaje
    private void mostrarMensaje(
            String mensaje,
            String titulo,
            int tipo) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                titulo,
                tipo);
    }
}
