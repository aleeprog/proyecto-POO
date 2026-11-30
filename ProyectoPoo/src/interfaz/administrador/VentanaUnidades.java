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
import java.awt.*;
import java.util.Locale;

public class VentanaUnidades extends JFrame {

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
    private JComboBox<String> comboTipo;
    private JComboBox<String> comboVista;
    private JComboBox<String> comboEstado;

    private JTextField campoCodigo;
    private JTextField campoTorre;
    private JTextField campoPiso;
    private JTextField campoAreaTechada;
    private JTextField campoAreaLibre;
    private JTextField campoDormitorios;
    private JTextField campoPrecioBase;
    private JTextField campoRecargoFlat;
    private JTextField campoRecargoVista;
    private JTextField campoRecargoAzotea;
    private JTextField campoBuscar;

    private JLabel etiquetaPrecio;
    private JLabel etiquetaCantidad;

    private JPanel filaRecargoFlat;
    private JPanel filaRecargoVista;
    private JPanel filaRecargoAzotea;

    private JTable tablaUnidades;
    private DefaultTableModel modeloTabla;

    private String codigoUnidadActual;
    private boolean cargandoFormulario;
    private boolean cargandoProyectos;

    public VentanaUnidades(SesionEmpleado sesion) {

        if (sesion == null || !sesion.estaAutenticado()) {
            throw new IllegalArgumentException(
                    "Se necesita una sesion autenticada para abrir esta ventana.");
        }

        if (!sesion.puedeModificarUnidades()
                || !sesion.puedeModificarPrecios()) {
            throw new IllegalArgumentException(
                    "El usuario no tiene permisos para gestionar unidades inmobiliarias.");
        }

        this.sesion = sesion;
        this.codigoUnidadActual = null;
        this.cargandoFormulario = false;
        this.cargandoProyectos = false;

        setTitle("Gestion de unidades | Sistema inmobiliario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1250, 780);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);

        setContentPane(crearContenido());
        cargarProyectos();
        actualizarCamposTipo();
        actualizarPrecioEstimado();
    }

    // Crear el contenido principal de la ventana
    private JPanel crearContenido() {

        JPanel principal = new JPanel(new BorderLayout(0, 18));
        principal.setBackground(FONDO);
        principal.setBorder(new EmptyBorder(25, 28, 25, 28));

        principal.add(crearEncabezado(), BorderLayout.NORTH);

        JPanel formulario = crearPanelFormulario();
        JPanel listado = crearPanelListado();

        JSplitPane division = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                formulario,
                listado);

        division.setBorder(null);
        division.setDividerSize(8);
        division.setResizeWeight(0.36);
        division.setDividerLocation(420);
        division.setBackground(FONDO);

        principal.add(division, BorderLayout.CENTER);

        return principal;
    }

    // Crear encabezado
    private JPanel crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Unidades inmobiliarias");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitulo = new JLabel(
                "Registra, consulta, modifica y administra las unidades de cada proyecto.");
        subtitulo.setForeground(SECUNDARIO);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(subtitulo);

        JLabel codigoRF = new JLabel("RF02");
        codigoRF.setForeground(new Color(130, 180, 245));
        codigoRF.setFont(new Font("Segoe UI", Font.BOLD, 12));
        codigoRF.setBorder(new EmptyBorder(8, 12, 8, 12));

        encabezado.add(textos, BorderLayout.WEST);
        encabezado.add(codigoRF, BorderLayout.EAST);

        return encabezado;
    }

    // Crear panel del formulario
    private JPanel crearPanelFormulario() {

        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(new LineBorder(BORDE, 1));
        tarjeta.setPreferredSize(new Dimension(410, 600));

        JPanel formulario = new JPanel();
        formulario.setBackground(TARJETA);
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel titulo = etiqueta("Datos de la unidad", TEXTO, 17, true);
        JLabel descripcion = etiqueta(
                "Completa la informacion de la unidad inmobiliaria.",
                SECUNDARIO, 11, false);

        formulario.add(titulo);
        formulario.add(Box.createVerticalStrut(5));
        formulario.add(descripcion);
        formulario.add(Box.createVerticalStrut(16));

        comboProyecto = new JComboBox<>();
        configurarCombo(comboProyecto);
        formulario.add(crearCampo("Proyecto", comboProyecto));

        campoCodigo = crearCampoTexto();
        formulario.add(crearCampo("Codigo de unidad", campoCodigo));

        comboTipo = new JComboBox<>(new String[]{
            "Flat", "Duplex", "Penthouse"
        });
        configurarCombo(comboTipo);

        comboTipo.addActionListener(e -> {
            if (!cargandoFormulario) {
                actualizarCamposTipo();
                actualizarPrecioEstimado();
            }
        });

        formulario.add(crearCampo("Tipo de unidad", comboTipo));

        campoTorre = crearCampoTexto();
        formulario.add(crearCampo("Numero de torre", campoTorre));

        campoPiso = crearCampoTexto();
        formulario.add(crearCampo("Numero de piso", campoPiso));

        campoAreaTechada = crearCampoTexto();
        formulario.add(crearCampo("Area techada (m2)", campoAreaTechada));

        campoAreaLibre = crearCampoTexto();
        formulario.add(crearCampo("Area libre (m2)", campoAreaLibre));

        campoDormitorios = crearCampoTexto();
        formulario.add(crearCampo("Numero de dormitorios", campoDormitorios));

        comboVista = new JComboBox<>(new String[]{
            UnidadInmobiliaria.VISTA_EXTERIOR,
            UnidadInmobiliaria.VISTA_INTERIOR
        });
        configurarCombo(comboVista);
        formulario.add(crearCampo("Vista", comboVista));

        campoPrecioBase = crearCampoTexto();
        formulario.add(crearCampo("Precio base por m2 (S/)", campoPrecioBase));

        comboEstado = new JComboBox<>(new String[]{
            UnidadInmobiliaria.DISPONIBLE,
            UnidadInmobiliaria.SEPARADA,
            UnidadInmobiliaria.VENDIDA,
            UnidadInmobiliaria.ENTREGADA
        });
        configurarCombo(comboEstado);
        formulario.add(crearCampo("Estado", comboEstado));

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

        JPanel panelPrecio = new JPanel(new BorderLayout());
        panelPrecio.setBackground(CAMPO);
        panelPrecio.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel textoPrecio = etiqueta(
                "Precio calculado", SECUNDARIO, 11, false);

        etiquetaPrecio = etiqueta(
                "S/ --", new Color(130, 190, 255), 17, true);

        panelPrecio.add(textoPrecio, BorderLayout.WEST);
        panelPrecio.add(etiquetaPrecio, BorderLayout.EAST);
        panelPrecio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        formulario.add(Box.createVerticalStrut(4));
        formulario.add(panelPrecio);
        formulario.add(Box.createVerticalStrut(14));
        formulario.add(crearBotonesFormulario());

        JScrollPane desplazamiento = new JScrollPane(formulario);
        desplazamiento.setBorder(null);
        desplazamiento.getViewport().setBackground(TARJETA);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);

        tarjeta.add(desplazamiento, BorderLayout.CENTER);

        agregarEscuchaPrecio(campoTorre);
        agregarEscuchaPrecio(campoPiso);
        agregarEscuchaPrecio(campoAreaTechada);
        agregarEscuchaPrecio(campoAreaLibre);
        agregarEscuchaPrecio(campoPrecioBase);
        agregarEscuchaPrecio(campoRecargoFlat);
        agregarEscuchaPrecio(campoRecargoVista);
        agregarEscuchaPrecio(campoRecargoAzotea);

        return tarjeta;
    }

    // Crear los botones del formulario
    private JPanel crearBotonesFormulario() {

        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        botones.add(crearBoton(
                "Registrar", AZUL, this::registrarUnidad));

        botones.add(crearBoton(
                "Modificar", new Color(43, 91, 137), this::modificarUnidad));

        botones.add(crearBoton(
                "Eliminar", ROJO, this::eliminarUnidad));

        botones.add(crearBoton(
                "Limpiar", new Color(64, 78, 98), this::limpiarFormulario));

        return botones;
    }

    // Crear panel del listado de unidades
    private JPanel crearPanelListado() {

        JPanel tarjeta = new JPanel(new BorderLayout(0, 14));
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel titulo = etiqueta(
                "Unidades registradas", TEXTO, 17, true);

        etiquetaCantidad = etiqueta(
                "0 unidades encontradas", SECUNDARIO, 11, false);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(etiquetaCantidad);

        encabezado.add(textos, BorderLayout.WEST);
        tarjeta.add(encabezado, BorderLayout.NORTH);

        JPanel zonaTabla = new JPanel(new BorderLayout(8, 12));
        zonaTabla.setOpaque(false);

        JPanel busqueda = new JPanel(new BorderLayout(8, 0));
        busqueda.setOpaque(false);

        campoBuscar = crearCampoTexto();
        campoBuscar.setToolTipText("Escribe el codigo de la unidad");

        JButton botonBuscar = crearBoton(
                "Buscar", AZUL, this::buscarUnidad);

        JButton botonTodos = crearBoton(
                "Ver todos", new Color(64, 78, 98), this::actualizarTabla);

        JPanel botonesBusqueda = new JPanel(new GridLayout(1, 2, 8, 0));
        botonesBusqueda.setOpaque(false);
        botonesBusqueda.add(botonBuscar);
        botonesBusqueda.add(botonTodos);

        busqueda.add(campoBuscar, BorderLayout.CENTER);
        busqueda.add(botonesBusqueda, BorderLayout.EAST);

        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "Codigo", "Tipo", "Torre", "Piso",
                    "Area techada", "Area libre", "Dorm.",
                    "Vista", "Estado", "Precio"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaUnidades = new JTable(modeloTabla);
        tablaUnidades.setRowHeight(30);
        tablaUnidades.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tablaUnidades.setForeground(TEXTO);
        tablaUnidades.setBackground(CAMPO);
        tablaUnidades.setSelectionBackground(new Color(43, 76, 116));
        tablaUnidades.setSelectionForeground(Color.WHITE);
        tablaUnidades.setGridColor(BORDE);
        tablaUnidades.setShowGrid(true);
        tablaUnidades.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUnidades.getTableHeader().setReorderingAllowed(false);
        tablaUnidades.getTableHeader().setPreferredSize(
                new Dimension(0, 34));
        tablaUnidades.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 11));
        tablaUnidades.getTableHeader().setForeground(TEXTO);
        tablaUnidades.getTableHeader().setBackground(
                new Color(31, 45, 64));

        tablaUnidades.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarUnidadSeleccionada();
            }
        });

        JScrollPane desplazamientoTabla = new JScrollPane(tablaUnidades);
        desplazamientoTabla.setBorder(new LineBorder(BORDE, 1));
        desplazamientoTabla.getViewport().setBackground(CAMPO);
        desplazamientoTabla.getVerticalScrollBar().setUnitIncrement(16);

        zonaTabla.add(busqueda, BorderLayout.NORTH);
        zonaTabla.add(desplazamientoTabla, BorderLayout.CENTER);

        tarjeta.add(zonaTabla, BorderLayout.CENTER);

        return tarjeta;
    }

    // Cargar los proyectos disponibles en el selector
    private void cargarProyectos() {

        cargandoProyectos = true;
        comboProyecto.removeAllItems();

        Proyecto[] proyectos = sesion.listarProyectos();

        for (Proyecto proyecto : proyectos) {
            comboProyecto.addItem(proyecto);
        }

        cargandoProyectos = false;

        comboProyecto.addActionListener(e -> {
            if (!cargandoProyectos) {
                codigoUnidadActual = null;
                limpiarCamposSinCambiarProyecto();
                actualizarTabla();
            }
        });

        if (comboProyecto.getItemCount() == 0) {
            comboProyecto.setEnabled(false);

            JOptionPane.showMessageDialog(
                    this,
                    "Primero debes registrar al menos un proyecto.",
                    "No hay proyectos registrados",
                    JOptionPane.INFORMATION_MESSAGE);

        } else {
            comboProyecto.setSelectedIndex(0);
            actualizarTabla();
        }
    }

    // Actualizar la tabla con las unidades del proyecto seleccionado
    private void actualizarTabla() {

        if (modeloTabla == null) {
            return;
        }

        modeloTabla.setRowCount(0);

        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        if (proyecto == null) {
            etiquetaCantidad.setText("Selecciona un proyecto");
            return;
        }

        UnidadInmobiliaria[] unidades =
                sesion.listarUnidadesPorProyecto(proyecto.getCodigo());

        for (UnidadInmobiliaria unidad : unidades) {

            modeloTabla.addRow(new Object[]{
                unidad.getCodigo(),
                unidad.getTipo(),
                unidad.getTorre(),
                unidad.getPiso(),
                formatoDecimal(unidad.getAreaTechada()),
                formatoDecimal(unidad.getAreaLibre()),
                unidad.getNumeroDormitorios(),
                unidad.getVista(),
                unidad.getEstado(),
                formatoPrecio(unidad.calcularPrecio())
            });
        }

        etiquetaCantidad.setText(
                unidades.length + (unidades.length == 1
                        ? " unidad encontrada" : " unidades encontradas"));
    }

    // Registrar una unidad inmobiliaria
    private void registrarUnidad() {

        if (codigoUnidadActual != null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Limpia el formulario antes de registrar una nueva unidad.",
                    "Registro de unidad",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        UnidadInmobiliaria unidad = crearUnidadDesdeFormulario();

        if (unidad == null) {
            return;
        }

        String resultado = sesion.registrarUnidad(unidad);

        JOptionPane.showMessageDialog(
                this,
                resultado,
                "Registro de unidad",
                resultado.equals("Unidad inmobiliaria registrada correctamente.")
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);

        if (resultado.equals("Unidad inmobiliaria registrada correctamente.")) {
            actualizarTabla();
            limpiarFormulario();
        }
    }

    // Buscar una unidad por su codigo dentro del proyecto seleccionado
    private void buscarUnidad() {

        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        if (proyecto == null) {
            mostrarMensaje(
                    "Selecciona un proyecto antes de buscar.",
                    "Busqueda");
            return;
        }

        String codigo = campoBuscar.getText().trim();

        if (codigo.isEmpty()) {
            mostrarMensaje(
                    "Ingresa el codigo de la unidad que deseas buscar.",
                    "Busqueda");
            campoBuscar.requestFocus();
            return;
        }

        UnidadInmobiliaria unidad = sesion.buscarUnidad(
                proyecto.getCodigo(), codigo);

        if (unidad == null) {
            mostrarMensaje(
                    "No se encontro una unidad con ese codigo en el proyecto seleccionado.",
                    "Busqueda");
            return;
        }

        cargarDatosUnidad(unidad);

        for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {

            if (modeloTabla.getValueAt(fila, 0).toString()
                    .equalsIgnoreCase(unidad.getCodigo())) {

                tablaUnidades.setRowSelectionInterval(fila, fila);

                tablaUnidades.scrollRectToVisible(
                        tablaUnidades.getCellRect(fila, 0, true));

                break;
            }
        }
    }

    // Cargar en el formulario la unidad seleccionada en la tabla
    private void cargarUnidadSeleccionada() {

        int fila = tablaUnidades.getSelectedRow();

        if (fila < 0) {
            return;
        }

        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        if (proyecto == null) {
            return;
        }

        String codigo = modeloTabla.getValueAt(fila, 0).toString();

        UnidadInmobiliaria unidad = sesion.buscarUnidad(
                proyecto.getCodigo(), codigo);

        if (unidad != null) {
            cargarDatosUnidad(unidad);
        }
    }

    // Mostrar los datos de una unidad en el formulario
    private void cargarDatosUnidad(UnidadInmobiliaria unidad) {

        cargandoFormulario = true;

        codigoUnidadActual = unidad.getCodigo();

        campoCodigo.setText(unidad.getCodigo());
        comboTipo.setSelectedItem(unidad.getTipo());
        comboTipo.setEnabled(false);

        campoTorre.setText(String.valueOf(unidad.getTorre()));
        campoPiso.setText(String.valueOf(unidad.getPiso()));

        campoAreaTechada.setText(
                formatoDecimal(unidad.getAreaTechada()));

        campoAreaLibre.setText(
                formatoDecimal(unidad.getAreaLibre()));

        campoDormitorios.setText(
                String.valueOf(unidad.getNumeroDormitorios()));

        comboVista.setSelectedItem(unidad.getVista());

        campoPrecioBase.setText(
                formatoDecimal(unidad.getPrecioBasePorMetroCuadrado()));

        comboEstado.setSelectedItem(unidad.getEstado());

        campoRecargoFlat.setText("");
        campoRecargoVista.setText("");
        campoRecargoAzotea.setText("");

        if (unidad instanceof Flat) {
            campoRecargoFlat.setText(formatoDecimal(
                    ((Flat) unidad).getRecargoPorPiso()));
        }

        if (unidad instanceof Penthouse) {

            Penthouse penthouse = (Penthouse) unidad;

            campoRecargoVista.setText(formatoDecimal(
                    penthouse.getRecargoPorVista()));

            campoRecargoAzotea.setText(formatoDecimal(
                    penthouse.getRecargoPorAzoteaPrivada()));
        }

        cargandoFormulario = false;

        actualizarCamposTipo();
        actualizarPrecioEstimado();
    }

    // Modificar la unidad seleccionada
    private void modificarUnidad() {

        if (codigoUnidadActual == null) {
            mostrarMensaje(
                    "Primero busca o selecciona una unidad de la tabla.",
                    "Modificar unidad");
            return;
        }

        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        if (proyecto == null) {
            mostrarMensaje("Selecciona un proyecto.", "Modificar unidad");
            return;
        }

        UnidadInmobiliaria nueva = crearUnidadDesdeFormulario();

        if (nueva == null) {
            return;
        }

        String resultado = sesion.modificarUnidad(
                proyecto.getCodigo(),
                codigoUnidadActual,
                nueva.getCodigo(),
                nueva.getTorre(),
                nueva.getPiso(),
                nueva.getAreaTechada(),
                nueva.getAreaLibre(),
                nueva.getNumeroDormitorios(),
                nueva.getVista(),
                nueva.getPrecioBasePorMetroCuadrado(),
                nueva.getEstado());

        if (resultado.equals("Unidad inmobiliaria modificada correctamente.")) {

            if (nueva instanceof Flat) {

                resultado = sesion.modificarRecargoFlat(
                        proyecto.getCodigo(),
                        nueva.getCodigo(),
                        ((Flat) nueva).getRecargoPorPiso());

            } else if (nueva instanceof Penthouse) {

                Penthouse penthouse = (Penthouse) nueva;

                resultado = sesion.modificarRecargosPenthouse(
                        proyecto.getCodigo(),
                        nueva.getCodigo(),
                        penthouse.getRecargoPorVista(),
                        penthouse.getRecargoPorAzoteaPrivada());

            } else {
                resultado = "Unidad inmobiliaria modificada correctamente.";
            }
        }

        JOptionPane.showMessageDialog(
                this,
                resultado,
                "Modificar unidad",
                resultado.contains("correctamente")
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);

        if (resultado.contains("correctamente")) {
            actualizarTabla();
            limpiarFormulario();
        } else {
            actualizarTabla();
        }
    }

    // Eliminar la unidad seleccionada
    private void eliminarUnidad() {

        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        if (proyecto == null) {
            mostrarMensaje("Selecciona un proyecto.", "Eliminar unidad");
            return;
        }

        String codigo = codigoUnidadActual;

        if (codigo == null || codigo.trim().isEmpty()) {
            codigo = campoCodigo.getText().trim();
        }

        if (codigo.isEmpty()) {
            mostrarMensaje(
                    "Selecciona una unidad o ingresa su codigo.",
                    "Eliminar unidad");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Estas seguro de eliminar la unidad " + codigo + "?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        String resultado = sesion.eliminarUnidad(
                proyecto.getCodigo(), codigo);

        JOptionPane.showMessageDialog(
                this,
                resultado,
                "Eliminar unidad",
                resultado.equals("Unidad inmobiliaria eliminada correctamente.")
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);

        if (resultado.equals("Unidad inmobiliaria eliminada correctamente.")) {
            actualizarTabla();
            limpiarFormulario();
        }
    }

    // Limpiar todos los campos del formulario
    private void limpiarFormulario() {
        limpiarCamposSinCambiarProyecto();
    }

    // Limpiar los campos sin modificar el proyecto seleccionado
    private void limpiarCamposSinCambiarProyecto() {

        cargandoFormulario = true;

        codigoUnidadActual = null;

        campoCodigo.setText("");
        comboTipo.setSelectedIndex(0);
        comboTipo.setEnabled(true);

        campoTorre.setText("");
        campoPiso.setText("");
        campoAreaTechada.setText("");
        campoAreaLibre.setText("");
        campoDormitorios.setText("");

        comboVista.setSelectedItem(
                UnidadInmobiliaria.VISTA_EXTERIOR);

        campoPrecioBase.setText("");

        comboEstado.setSelectedItem(
                UnidadInmobiliaria.DISPONIBLE);

        campoRecargoFlat.setText("");
        campoRecargoVista.setText("");
        campoRecargoAzotea.setText("");

        campoBuscar.setText("");
        tablaUnidades.clearSelection();

        cargandoFormulario = false;

        actualizarCamposTipo();
        actualizarPrecioEstimado();
    }

    // Crear el objeto de unidad a partir de los datos del formulario
    private UnidadInmobiliaria crearUnidadDesdeFormulario() {

        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        if (proyecto == null) {
            mostrarMensaje(
                    "Primero debes registrar y seleccionar un proyecto.",
                    "Datos incompletos");
            return null;
        }

        String codigo = campoCodigo.getText().trim();

        if (codigo.isEmpty()) {
            mostrarMensaje(
                    "El codigo de la unidad es obligatorio.",
                    "Datos incompletos");
            campoCodigo.requestFocus();
            return null;
        }

        if (campoTorre.getText().trim().isEmpty()
                || campoPiso.getText().trim().isEmpty()
                || campoAreaTechada.getText().trim().isEmpty()
                || campoAreaLibre.getText().trim().isEmpty()
                || campoDormitorios.getText().trim().isEmpty()
                || campoPrecioBase.getText().trim().isEmpty()) {

            mostrarMensaje(
                    "Completa todos los campos numericos obligatorios.",
                    "Datos incompletos");
            return null;
        }

        try {

            int torre = Integer.parseInt(campoTorre.getText().trim());
            int piso = Integer.parseInt(campoPiso.getText().trim());

            double areaTechada =
                    convertirDecimal(campoAreaTechada.getText());

            double areaLibre =
                    convertirDecimal(campoAreaLibre.getText());

            int dormitorios =
                    Integer.parseInt(campoDormitorios.getText().trim());

            double precioBase =
                    convertirDecimal(campoPrecioBase.getText());

            if (torre <= 0 || torre > proyecto.getCantidadTorres()) {

                mostrarMensaje(
                        "La torre debe estar entre 1 y "
                        + proyecto.getCantidadTorres() + ".",
                        "Torre no valida");

                return null;
            }

            if (piso <= 0 || piso > proyecto.getCantidadPisos()) {

                mostrarMensaje(
                        "El piso debe estar entre 1 y "
                        + proyecto.getCantidadPisos() + ".",
                        "Piso no valido");

                return null;
            }

            if (!Double.isFinite(areaTechada) || areaTechada <= 0
                    || !Double.isFinite(areaLibre) || areaLibre < 0
                    || dormitorios < 0
                    || !Double.isFinite(precioBase) || precioBase <= 0) {

                mostrarMensaje(
                        "Revisa las areas, los dormitorios y el precio base. Los valores deben ser validos y no negativos.",
                        "Datos numericos no validos");

                return null;
            }

            String tipo = (String) comboTipo.getSelectedItem();
            String vista = (String) comboVista.getSelectedItem();
            String estado = (String) comboEstado.getSelectedItem();

            double recargoFlat = "Flat".equals(tipo)
                    ? leerRecargo(campoRecargoFlat) : 0;

            double recargoVista = "Penthouse".equals(tipo)
                    ? leerRecargo(campoRecargoVista) : 0;

            double recargoAzotea = "Penthouse".equals(tipo)
                    ? leerRecargo(campoRecargoAzotea) : 0;

            if (recargoFlat < 0 || recargoVista < 0 || recargoAzotea < 0
                    || !Double.isFinite(recargoFlat)
                    || !Double.isFinite(recargoVista)
                    || !Double.isFinite(recargoAzotea)) {

                mostrarMensaje(
                        "Los recargos deben ser valores validos y no negativos.",
                        "Recargo no valido");

                return null;
            }

            return construirUnidad(
                    tipo, codigo, proyecto, torre, piso,
                    areaTechada, areaLibre, dormitorios,
                    vista, precioBase, estado,
                    recargoFlat, recargoVista, recargoAzotea);

        } catch (NumberFormatException ex) {

            mostrarMensaje(
                    "Ingresa numeros validos en los campos de torre, piso, areas, dormitorios, precio y recargos.",
                    "Formato incorrecto");

            return null;
        }
    }

    // Crear la subclase correspondiente al tipo seleccionado
    private UnidadInmobiliaria construirUnidad(
            String tipo,
            String codigo,
            Proyecto proyecto,
            int torre,
            int piso,
            double areaTechada,
            double areaLibre,
            int dormitorios,
            String vista,
            double precioBase,
            String estado,
            double recargoFlat,
            double recargoVista,
            double recargoAzotea) {

        if ("Flat".equals(tipo)) {

            return new Flat(
                    codigo, proyecto, torre, piso,
                    areaTechada, areaLibre, dormitorios,
                    vista, precioBase, estado, recargoFlat);
        }

        if ("Duplex".equals(tipo)) {

            return new Duplex(
                    codigo, proyecto, torre, piso,
                    areaTechada, areaLibre, dormitorios,
                    vista, precioBase, estado);
        }

        return new Penthouse(
                codigo, proyecto, torre, piso,
                areaTechada, areaLibre, dormitorios,
                vista, precioBase, estado,
                recargoVista, recargoAzotea);
    }

    // Mostrar u ocultar los campos de recargo segun el tipo de unidad
    private void actualizarCamposTipo() {

        if (filaRecargoFlat == null) {
            return;
        }

        String tipo = (String) comboTipo.getSelectedItem();

        boolean esFlat = "Flat".equals(tipo);
        boolean esPenthouse = "Penthouse".equals(tipo);

        filaRecargoFlat.setVisible(esFlat);
        filaRecargoVista.setVisible(esPenthouse);
        filaRecargoAzotea.setVisible(esPenthouse);

        filaRecargoFlat.getParent().revalidate();
        filaRecargoFlat.getParent().repaint();
    }

    // Calcular el precio estimado usando el metodo polimorfico de cada tipo
    private void actualizarPrecioEstimado() {

        if (etiquetaPrecio == null || cargandoFormulario) {
            return;
        }

        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        if (proyecto == null) {
            etiquetaPrecio.setText("S/ --");
            return;
        }

        try {

            int torre = Integer.parseInt(campoTorre.getText().trim());
            int piso = Integer.parseInt(campoPiso.getText().trim());

            double areaTechada =
                    convertirDecimal(campoAreaTechada.getText());

            double areaLibre = campoAreaLibre.getText().trim().isEmpty()
                    ? 0 : convertirDecimal(campoAreaLibre.getText());

            int dormitorios = campoDormitorios.getText().trim().isEmpty()
                    ? 0 : Integer.parseInt(campoDormitorios.getText().trim());

            double precioBase =
                    convertirDecimal(campoPrecioBase.getText());

            String codigo = campoCodigo.getText().trim().isEmpty()
                    ? "TEMP" : campoCodigo.getText().trim();

            String tipo = (String) comboTipo.getSelectedItem();

            double recargoFlat = "Flat".equals(tipo)
                    ? leerRecargo(campoRecargoFlat) : 0;

            double recargoVista = "Penthouse".equals(tipo)
                    ? leerRecargo(campoRecargoVista) : 0;

            double recargoAzotea = "Penthouse".equals(tipo)
                    ? leerRecargo(campoRecargoAzotea) : 0;

            UnidadInmobiliaria temporal = construirUnidad(
                    tipo,
                    codigo,
                    proyecto,
                    torre,
                    piso,
                    areaTechada,
                    areaLibre,
                    dormitorios,
                    (String) comboVista.getSelectedItem(),
                    precioBase,
                    (String) comboEstado.getSelectedItem(),
                    recargoFlat,
                    recargoVista,
                    recargoAzotea);

            etiquetaPrecio.setText(
                    formatoPrecio(temporal.calcularPrecio()));

        } catch (RuntimeException ex) {
            etiquetaPrecio.setText("S/ --");
        }
    }

    // Actualizar el precio cuando cambia un campo numerico
    private void agregarEscuchaPrecio(JTextField campo) {

        campo.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarPrecioEstimado();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarPrecioEstimado();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarPrecioEstimado();
            }
        });
    }

    // Crear un campo de texto con el estilo de la interfaz
    private JTextField crearCampoTexto() {

        JTextField campo = new JTextField();

        campo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setBackground(CAMPO);

        campo.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDE, 1),
                new EmptyBorder(8, 10, 8, 10)));

        campo.setPreferredSize(new Dimension(240, 38));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        return campo;
    }

    // Crear una fila con etiqueta y componente
    private JPanel crearCampo(String texto, Component componente) {

        JPanel fila = new JPanel();

        fila.setOpaque(false);
        fila.setLayout(new BoxLayout(fila, BoxLayout.Y_AXIS));
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel etiqueta = etiqueta(texto, SECUNDARIO, 11, true);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);

        componente.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        componente.setPreferredSize(new Dimension(240, 38));

        if (componente instanceof JComponent) {
            ((JComponent) componente).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        fila.add(etiqueta);
        fila.add(Box.createVerticalStrut(5));
        fila.add(componente);
        fila.add(Box.createVerticalStrut(10));

        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        return fila;
    }

    // Configurar el estilo de los selectores
    private void configurarCombo(JComboBox<?> combo) {

        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setForeground(TEXTO);
        combo.setBackground(CAMPO);
        combo.setBorder(new LineBorder(BORDE, 1));
        combo.setPreferredSize(new Dimension(240, 38));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    // Crear una etiqueta con formato uniforme
    private JLabel etiqueta(
            String texto, Color color, int tamano, boolean negrita) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setForeground(color);

        etiqueta.setFont(new Font(
                "Segoe UI",
                negrita ? Font.BOLD : Font.PLAIN,
                tamano));

        return etiqueta;
    }

    // Crear un boton con el estilo de la interfaz
    private JButton crearBoton(
            String texto, Color fondo, Runnable accion) {

        JButton boton = new JButton(texto);

        boton.setFont(new Font("Segoe UI", Font.BOLD, 11));
        boton.setForeground(Color.WHITE);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(10, 12, 10, 12));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        boton.addActionListener(e -> accion.run());

        return boton;
    }

    // Convertir texto decimal aceptando punto o coma
    private double convertirDecimal(String texto) {
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    // Leer un recargo y considerar cero si el campo esta vacio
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

    // Mostrar un mensaje informativo
    private void mostrarMensaje(String mensaje, String titulo) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                titulo,
                JOptionPane.INFORMATION_MESSAGE);
    }
}
