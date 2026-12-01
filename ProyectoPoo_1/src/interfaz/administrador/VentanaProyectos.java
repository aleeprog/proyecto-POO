package interfaz.administrador;

import gestion.empleados.SesionEmpleado;
import modelo.proyectos.Proyecto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class VentanaProyectos extends JFrame {

    private static final Color FONDO = new Color(14, 20, 31);
    private static final Color TARJETA = new Color(25, 34, 49);
    private static final Color CAMPO = new Color(17, 26, 40);
    private static final Color BORDE = new Color(48, 63, 83);
    private static final Color TEXTO = new Color(238, 243, 250);
    private static final Color SECUNDARIO = new Color(155, 169, 188);
    private static final Color AZUL = new Color(48, 125, 246);

    private final SesionEmpleado sesion;

    private JTextField campoCodigo;
    private JTextField campoNombre;
    private JTextField campoDireccion;
    private JTextField campoDistrito;
    private JTextField campoTorres;
    private JTextField campoPisos;
    private JTextField campoFecha;
    private JTextField campoBusqueda;

    private JTable tablaProyectos;
    private DefaultTableModel modeloTabla;
    private JLabel etiquetaCantidad;
    private JLabel etiquetaEstado;
    private String codigoSeleccionado;

    public VentanaProyectos(SesionEmpleado sesion) {

        if (sesion == null || !sesion.estaAutenticado()) {
            throw new IllegalArgumentException(
                    "Se necesita una sesion autenticada para abrir proyectos.");
        }

        if (!sesion.puedeModificarProyectos()) {
            throw new IllegalArgumentException(
                    "No tiene permisos para gestionar proyectos.");
        }

        this.sesion = sesion;

        setTitle("Gestion de proyectos | Sistema inmobiliario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1250, 780);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout());

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearContenido(), BorderLayout.CENTER);

        actualizarTabla("");
    }

    private JPanel crearEncabezado() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 12, 28));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        textos.add(etiqueta(
                "Proyectos inmobiliarios", TEXTO, 25, true));

        textos.add(Box.createVerticalStrut(5));

        textos.add(etiqueta(
                "Registra, consulta, modifica y administra los proyectos.",
                SECUNDARIO, 12, false));

        panel.add(textos, BorderLayout.WEST);

        panel.add(etiqueta(
                "RF02", new Color(130, 190, 255), 12, true),
                BorderLayout.EAST);

        return panel;
    }

    private JPanel crearContenido() {

        JPanel contenido = new JPanel(new BorderLayout(18, 0));
        contenido.setBackground(FONDO);
        contenido.setBorder(
                BorderFactory.createEmptyBorder(12, 28, 25, 28));

        JPanel formulario = crearFormulario();
        formulario.setPreferredSize(new Dimension(345, 690));

        JScrollPane scrollFormulario = new JScrollPane(formulario);
        scrollFormulario.setPreferredSize(new Dimension(365, 0));
        scrollFormulario.setBorder(null);
        scrollFormulario.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollFormulario.getViewport().setBackground(FONDO);
        scrollFormulario.getVerticalScrollBar().setUnitIncrement(16);

        contenido.add(scrollFormulario, BorderLayout.WEST);
        contenido.add(crearListado(), BorderLayout.CENTER);

        return contenido;
    }

    private JPanel crearFormulario() {

        JPanel tarjeta = tarjeta(new BorderLayout(0, 14));

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        encabezado.add(etiqueta(
                "Datos del proyecto", TEXTO, 17, true));

        encabezado.add(Box.createVerticalStrut(5));

        encabezado.add(etiqueta(
                "Completa la informacion del proyecto.",
                SECUNDARIO, 11, false));

        JPanel campos = new JPanel();
        campos.setOpaque(false);
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));

        campoCodigo = nuevoCampo("Ej. PROY001");
        campoNombre = nuevoCampo("Nombre del condominio");
        campoDireccion = nuevoCampo("Direccion del proyecto");
        campoDistrito = nuevoCampo("Distrito");
        campoTorres = nuevoCampo("Cantidad de torres");
        campoPisos = nuevoCampo("Cantidad de pisos");
        campoFecha = nuevoCampo("AAAA-MM-DD");

        agregarCampo(campos, "Codigo", campoCodigo);
        agregarCampo(campos, "Nombre del condominio", campoNombre);
        agregarCampo(campos, "Direccion", campoDireccion);
        agregarCampo(campos, "Distrito", campoDistrito);
        agregarCampo(campos, "Cantidad de torres", campoTorres);
        agregarCampo(campos, "Cantidad de pisos", campoPisos);
        agregarCampo(campos, "Fecha estimada de entrega", campoFecha);

        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);

        JButton registrar = boton("Registrar", AZUL);
        JButton modificar = boton(
                "Modificar", new Color(48, 91, 137));
        JButton eliminar = boton(
                "Eliminar", new Color(176, 62, 76));
        JButton limpiar = boton(
                "Limpiar", new Color(55, 68, 87));

        registrar.addActionListener(e -> registrarProyecto());
        modificar.addActionListener(e -> modificarProyecto());
        eliminar.addActionListener(e -> eliminarProyecto());
        limpiar.addActionListener(e -> limpiarFormulario());

        botones.add(registrar);
        botones.add(modificar);
        botones.add(eliminar);
        botones.add(limpiar);

        etiquetaEstado = etiqueta(
                "Selecciona un proyecto de la tabla para modificarlo.",
                SECUNDARIO, 11, false);

        etiquetaEstado.setVerticalAlignment(SwingConstants.TOP);

        JPanel inferior = new JPanel(new BorderLayout(0, 12));
        inferior.setOpaque(false);
        inferior.add(botones, BorderLayout.NORTH);
        inferior.add(etiquetaEstado, BorderLayout.CENTER);

        tarjeta.add(encabezado, BorderLayout.NORTH);
        tarjeta.add(campos, BorderLayout.CENTER);
        tarjeta.add(inferior, BorderLayout.SOUTH);

        return tarjeta;
    }

    private JPanel crearListado() {

        JPanel tarjeta = tarjeta(new BorderLayout(0, 14));

        JPanel encabezado = new JPanel(new BorderLayout(10, 10));
        encabezado.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        textos.add(etiqueta(
                "Proyectos registrados", TEXTO, 17, true));

        textos.add(Box.createVerticalStrut(5));

        etiquetaCantidad = etiqueta(
                "0 proyectos registrados", SECUNDARIO, 11, false);

        textos.add(etiquetaCantidad);

        campoBusqueda = nuevoCampo(
                "Buscar por codigo, nombre o distrito");

        JButton buscar = boton("Buscar", AZUL);
        JButton verTodos = boton(
                "Ver todos", new Color(55, 68, 87));

        buscar.addActionListener(e ->
                actualizarTabla(campoBusqueda.getText()));

        campoBusqueda.addActionListener(e ->
                actualizarTabla(campoBusqueda.getText()));

        verTodos.addActionListener(e -> {
            campoBusqueda.setText("");
            actualizarTabla("");
        });

        JPanel accionesBusqueda = new JPanel(
                new GridLayout(1, 2, 8, 0));

        accionesBusqueda.setOpaque(false);
        accionesBusqueda.add(buscar);
        accionesBusqueda.add(verTodos);

        JPanel busqueda = new JPanel(new BorderLayout(8, 0));
        busqueda.setOpaque(false);
        busqueda.add(campoBusqueda, BorderLayout.CENTER);
        busqueda.add(accionesBusqueda, BorderLayout.EAST);

        JPanel zonaSuperior = new JPanel(new BorderLayout(0, 13));
        zonaSuperior.setOpaque(false);
        zonaSuperior.add(textos, BorderLayout.NORTH);
        zonaSuperior.add(busqueda, BorderLayout.CENTER);

        String[] columnas = {
            "Codigo", "Condominio", "Distrito",
            "Torres", "Pisos", "Entrega"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaProyectos = new JTable(modeloTabla);
        tablaProyectos.setRowHeight(30);
        tablaProyectos.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));
        tablaProyectos.setForeground(TEXTO);
        tablaProyectos.setBackground(CAMPO);
        tablaProyectos.setSelectionBackground(
                new Color(39, 75, 119));
        tablaProyectos.setSelectionForeground(Color.WHITE);
        tablaProyectos.setGridColor(BORDE);
        tablaProyectos.setShowVerticalLines(false);

        tablaProyectos.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tablaProyectos.getTableHeader().setReorderingAllowed(false);
        tablaProyectos.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 11));
        tablaProyectos.getTableHeader().setForeground(TEXTO);
        tablaProyectos.getTableHeader().setBackground(
                new Color(30, 43, 62));

        tablaProyectos.getTableHeader().setPreferredSize(
                new Dimension(0, 34));

        tablaProyectos.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tablaProyectos.getSelectedRow() >= 0) {

                cargarProyectoSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tablaProyectos);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(CAMPO);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        tarjeta.add(zonaSuperior, BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);

        return tarjeta;
    }

    private JPanel tarjeta(LayoutManager layout) {

        JPanel panel = new JPanel(layout);
        panel.setBackground(TARJETA);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(19, 19, 19, 19)));

        return panel;
    }

    private JLabel etiqueta(
            String texto, Color color, int tamano, boolean negrita) {

        JLabel label = new JLabel(texto);
        label.setForeground(color);

        label.setFont(new Font(
                "Segoe UI",
                negrita ? Font.BOLD : Font.PLAIN,
                tamano));

        return label;
    }

    private JTextField nuevoCampo(String ayuda) {

        JTextField campo = new JTextField();

        campo.setForeground(TEXTO);
        campo.setBackground(CAMPO);
        campo.setCaretColor(Color.WHITE);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        campo.setPreferredSize(new Dimension(100, 36));
        campo.setToolTipText(ayuda);

        return campo;
    }

    private JButton boton(String texto, Color fondo) {

        JButton button = new JButton(texto);

        button.setForeground(Color.WHITE);
        button.setBackground(fondo);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 12, 10, 12));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void agregarCampo(
            JPanel panel, String nombre, JTextField campo) {

        JLabel label = etiqueta(nombre, SECUNDARIO, 11, true);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);

        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(campo);
        panel.add(Box.createVerticalStrut(11));
    }

    private Proyecto leerProyectoFormulario() {

        String codigo = campoCodigo.getText().trim();
        String nombre = campoNombre.getText().trim();
        String direccion = campoDireccion.getText().trim();
        String distrito = campoDistrito.getText().trim();

        String textoTorres = campoTorres.getText().trim();
        String textoPisos = campoPisos.getText().trim();
        String textoFecha = campoFecha.getText().trim();

        if (codigo.isEmpty() || nombre.isEmpty()
                || direccion.isEmpty() || distrito.isEmpty()
                || textoTorres.isEmpty() || textoPisos.isEmpty()
                || textoFecha.isEmpty()) {

            throw new IllegalArgumentException(
                    "Todos los campos son obligatorios.");
        }

        int torres;
        int pisos;

        try {
            torres = Integer.parseInt(textoTorres);
            pisos = Integer.parseInt(textoPisos);

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "La cantidad de torres y pisos debe ser numerica.");
        }

        if (torres <= 0 || pisos <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad de torres y pisos debe ser mayor que cero.");
        }

        LocalDate fecha;

        try {
            fecha = LocalDate.parse(textoFecha);

        } catch (DateTimeParseException ex) {

            throw new IllegalArgumentException(
                    "La fecha no es valida. Utiliza el formato AAAA-MM-DD.");
        }

        return new Proyecto(
                codigo,
                nombre,
                direccion,
                distrito,
                torres,
                pisos,
                fecha);
    }

    private void registrarProyecto() {

        try {
            String resultado = sesion.registrarProyecto(
                    leerProyectoFormulario());

            mostrarEstado(resultado);

            if ("Proyecto registrado correctamente.".equals(resultado)) {

                actualizarTabla("");
                limpiarFormulario();

                JOptionPane.showMessageDialog(
                        this, resultado,
                        "Registro completado",
                        JOptionPane.INFORMATION_MESSAGE);

            } else {

                JOptionPane.showMessageDialog(
                        this, resultado,
                        "No se pudo registrar",
                        JOptionPane.WARNING_MESSAGE);
            }

        } catch (IllegalArgumentException ex) {

            mostrarAviso(ex.getMessage());
        }
    }

    private void modificarProyecto() {

        if (codigoSeleccionado == null) {
            mostrarAviso("Selecciona un proyecto de la tabla.");
            return;
        }

        try {
            Proyecto proyecto = leerProyectoFormulario();

            String resultado = sesion.modificarProyecto(
                    codigoSeleccionado,
                    proyecto.getCodigo(),
                    proyecto.getNombreCondominio(),
                    proyecto.getDireccion(),
                    proyecto.getDistrito(),
                    proyecto.getCantidadTorres(),
                    proyecto.getCantidadPisos(),
                    proyecto.getFechaEstimadaEntrega());

            mostrarEstado(resultado);

            if ("Proyecto modificado correctamente.".equals(resultado)) {

                actualizarTabla("");
                limpiarFormulario();

                JOptionPane.showMessageDialog(
                        this, resultado,
                        "Modificacion completada",
                        JOptionPane.INFORMATION_MESSAGE);

            } else {

                JOptionPane.showMessageDialog(
                        this, resultado,
                        "No se pudo modificar",
                        JOptionPane.WARNING_MESSAGE);
            }

        } catch (IllegalArgumentException ex) {

            mostrarAviso(ex.getMessage());
        }
    }

    private void eliminarProyecto() {

        if (codigoSeleccionado == null) {
            mostrarAviso("Selecciona un proyecto de la tabla.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Estas seguro de eliminar el proyecto "
                + codigoSeleccionado + "?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        String resultado = sesion.eliminarProyecto(codigoSeleccionado);

        mostrarEstado(resultado);

        if ("Proyecto eliminado correctamente.".equals(resultado)) {

            actualizarTabla("");
            limpiarFormulario();

            JOptionPane.showMessageDialog(
                    this, resultado,
                    "Eliminacion completada",
                    JOptionPane.INFORMATION_MESSAGE);

        } else {

            JOptionPane.showMessageDialog(
                    this, resultado,
                    "No se pudo eliminar",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarTabla(String filtro) {

        modeloTabla.setRowCount(0);

        String busqueda = filtro == null
                ? "" : filtro.trim().toLowerCase();

        for (Proyecto proyecto : sesion.listarProyectos()) {

            String datos = (
                    proyecto.getCodigo() + " "
                    + proyecto.getNombreCondominio() + " "
                    + proyecto.getDireccion() + " "
                    + proyecto.getDistrito()).toLowerCase();

            if (busqueda.isEmpty() || datos.contains(busqueda)) {

                modeloTabla.addRow(new Object[]{
                    proyecto.getCodigo(),
                    proyecto.getNombreCondominio(),
                    proyecto.getDistrito(),
                    proyecto.getCantidadTorres(),
                    proyecto.getCantidadPisos(),
                    proyecto.getFechaEstimadaEntrega()
                });
            }
        }

        etiquetaCantidad.setText(
                modeloTabla.getRowCount() + " proyectos encontrados");

        tablaProyectos.clearSelection();
    }

    private void cargarProyectoSeleccionado() {

        int fila = tablaProyectos.getSelectedRow();

        if (fila < 0) {
            return;
        }

        String codigo = modeloTabla.getValueAt(fila, 0).toString();

        Proyecto proyecto = sesion.buscarProyecto(codigo);

        if (proyecto == null) {
            mostrarEstado(
                    "No se pudo recuperar el proyecto seleccionado.");
            return;
        }

        codigoSeleccionado = proyecto.getCodigo();

        campoCodigo.setText(proyecto.getCodigo());
        campoNombre.setText(proyecto.getNombreCondominio());
        campoDireccion.setText(proyecto.getDireccion());
        campoDistrito.setText(proyecto.getDistrito());

        campoTorres.setText(
                String.valueOf(proyecto.getCantidadTorres()));

        campoPisos.setText(
                String.valueOf(proyecto.getCantidadPisos()));

        campoFecha.setText(
                proyecto.getFechaEstimadaEntrega().toString());

        mostrarEstado("Proyecto seleccionado: " + codigoSeleccionado);
    }

    private void limpiarFormulario() {

        campoCodigo.setText("");
        campoNombre.setText("");
        campoDireccion.setText("");
        campoDistrito.setText("");
        campoTorres.setText("");
        campoPisos.setText("");
        campoFecha.setText("");

        codigoSeleccionado = null;

        tablaProyectos.clearSelection();

        mostrarEstado(
                "Formulario limpio. Puedes registrar un proyecto.");

        campoCodigo.requestFocusInWindow();
    }

    private void mostrarEstado(String mensaje) {
        etiquetaEstado.setText(mensaje);
    }

    private void mostrarAviso(String mensaje) {

        mostrarEstado(mensaje);

        JOptionPane.showMessageDialog(
                this, mensaje,
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
    }
}
