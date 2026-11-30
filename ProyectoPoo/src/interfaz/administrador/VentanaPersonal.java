package interfaz.administrador;

import gestion.empleados.SesionEmpleado;
import modelo.empleados.Administrador;
import modelo.empleados.AsesorInmobiliario;
import modelo.empleados.Empleado;
import modelo.empleados.IngenieroResidente;
import modelo.proyectos.Proyecto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;

public class VentanaPersonal extends JFrame {

    private static final Color FONDO = new Color(14, 20, 31);
    private static final Color TARJETA = new Color(25, 34, 49);
    private static final Color CAMPO = new Color(17, 26, 40);
    private static final Color TEXTO = new Color(238, 243, 250);
    private static final Color SECUNDARIO = new Color(155, 169, 188);
    private static final Color AZUL = new Color(48, 125, 246);
    private static final Color BORDE = new Color(48, 63, 83);
    private static final Color ROJO = new Color(166, 61, 78);

    private final SesionEmpleado sesion;
    private final Runnable accionAlActualizarSesion;

    private JTextField campoDni;
    private JTextField campoNombres;
    private JTextField campoApellidos;
    private JTextField campoUsuario;
    private JPasswordField campoContrasena;
    private JTextField campoCip;
    private JTextField campoBuscar;

    private JComboBox<String> comboRol;
    private JComboBox<Proyecto> comboProyecto;

    private JPanel filaCip;
    private JPanel filaProyecto;

    private JTable tablaPersonal;
    private DefaultTableModel modeloTabla;

    private JLabel etiquetaCantidad;
    private JLabel etiquetaEstado;

    private String dniSeleccionado;
    private boolean cargandoFormulario;
    private boolean cargandoProyectos;

    public VentanaPersonal(SesionEmpleado sesion) {
        this(sesion, null);
    }

    public VentanaPersonal(
            SesionEmpleado sesion,
            Runnable accionAlActualizarSesion) {

        if (sesion == null || !sesion.estaAutenticado()) {
            throw new IllegalArgumentException(
                    "Se necesita una sesion autenticada para gestionar personal.");
        }

        if (!sesion.puedeGestionarEmpleados()) {
            throw new IllegalArgumentException(
                    "No tiene permisos para gestionar empleados.");
        }

        this.sesion = sesion;
        this.accionAlActualizarSesion = accionAlActualizarSesion;
        this.dniSeleccionado = null;
        this.cargandoFormulario = false;
        this.cargandoProyectos = false;

        setTitle("Gestion de personal | Sistema inmobiliario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1250, 780);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);

        setContentPane(crearContenido());
        cargarProyectos();
        actualizarTabla();
        actualizarCamposRol();
    }

    // Crear el contenido principal de la ventana
    private JPanel crearContenido() {

        JPanel principal = new JPanel(new BorderLayout(0, 18));
        principal.setBackground(FONDO);
        principal.setBorder(new EmptyBorder(25, 28, 25, 28));

        principal.add(crearEncabezado(), BorderLayout.NORTH);

        JSplitPane division = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                crearPanelFormulario(),
                crearPanelListado());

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

        JLabel titulo = etiqueta(
                "Gestion de personal", TEXTO, 25, true);

        JLabel subtitulo = etiqueta(
                "Registra, consulta, modifica y administra los empleados.",
                SECUNDARIO, 12, false);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(subtitulo);

        JLabel referencia = etiqueta(
                "RF01", new Color(130, 190, 255), 12, true);

        referencia.setBorder(new EmptyBorder(8, 12, 8, 12));

        encabezado.add(textos, BorderLayout.WEST);
        encabezado.add(referencia, BorderLayout.EAST);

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

        formulario.add(etiqueta(
                "Datos del empleado", TEXTO, 17, true));

        formulario.add(Box.createVerticalStrut(5));

        formulario.add(etiqueta(
                "Completa la informacion del personal.",
                SECUNDARIO, 11, false));

        formulario.add(Box.createVerticalStrut(16));

        campoDni = crearCampoTexto();
        formulario.add(crearCampo("DNI", campoDni));

        campoNombres = crearCampoTexto();
        formulario.add(crearCampo("Nombres", campoNombres));

        campoApellidos = crearCampoTexto();
        formulario.add(crearCampo("Apellidos", campoApellidos));

        campoUsuario = crearCampoTexto();
        formulario.add(crearCampo("Nombre de usuario", campoUsuario));

        campoContrasena = new JPasswordField();
        configurarCampo(campoContrasena);
        campoContrasena.setToolTipText(
                "Al modificar un empleado, ingresa la nueva contrasena.");
        formulario.add(crearCampo(
                "Contrasena", campoContrasena));

        comboRol = new JComboBox<>(new String[]{
            "Administrador",
            "Asesor Inmobiliario",
            "Ingeniero Residente"
        });
        configurarCombo(comboRol);

        comboRol.addActionListener(e -> {
            if (!cargandoFormulario) {
                actualizarCamposRol();
            }
        });

        formulario.add(crearCampo("Rol", comboRol));

        campoCip = crearCampoTexto();
        filaCip = crearCampo("Numero CIP", campoCip);
        formulario.add(filaCip);

        comboProyecto = new JComboBox<>();
        configurarCombo(comboProyecto);
        filaProyecto = crearCampo(
                "Proyecto asignado", comboProyecto);
        formulario.add(filaProyecto);

        formulario.add(Box.createVerticalStrut(5));
        formulario.add(crearBotonesFormulario());

        etiquetaEstado = etiqueta(
                "Listo para gestionar empleados.",
                SECUNDARIO, 11, false);

        etiquetaEstado.setBorder(new EmptyBorder(12, 2, 0, 2));
        formulario.add(etiquetaEstado);

        JScrollPane desplazamiento = new JScrollPane(formulario);
        desplazamiento.setBorder(null);
        desplazamiento.getViewport().setBackground(TARJETA);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);

        tarjeta.add(desplazamiento, BorderLayout.CENTER);

        return tarjeta;
    }

    // Crear botones del formulario
    private JPanel crearBotonesFormulario() {

        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        botones.add(crearBoton(
                "Registrar", AZUL, this::registrarEmpleado));

        botones.add(crearBoton(
                "Modificar", new Color(43, 91, 137),
                this::modificarEmpleado));

        botones.add(crearBoton(
                "Eliminar", ROJO, this::eliminarEmpleado));

        botones.add(crearBoton(
                "Limpiar", new Color(64, 78, 98),
                this::limpiarFormulario));

        return botones;
    }

    // Crear panel del listado de empleados
    private JPanel crearPanelListado() {

        JPanel tarjeta = new JPanel(new BorderLayout(0, 14));
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        textos.add(etiqueta(
                "Empleados registrados", TEXTO, 17, true));

        etiquetaCantidad = etiqueta(
                "0 empleados encontrados", SECUNDARIO, 11, false);

        textos.add(Box.createVerticalStrut(5));
        textos.add(etiquetaCantidad);

        encabezado.add(textos, BorderLayout.WEST);
        tarjeta.add(encabezado, BorderLayout.NORTH);

        JPanel zonaTabla = new JPanel(new BorderLayout(8, 12));
        zonaTabla.setOpaque(false);

        JPanel busqueda = new JPanel(new BorderLayout(8, 0));
        busqueda.setOpaque(false);

        campoBuscar = crearCampoTexto();
        campoBuscar.setToolTipText("Buscar empleado por DNI");
        campoBuscar.addActionListener(e -> buscarEmpleado());

        JButton botonBuscar = crearBoton(
                "Buscar", AZUL, this::buscarEmpleado);

        JButton botonTodos = crearBoton(
                "Ver todos", new Color(64, 78, 98),
                this::actualizarTabla);

        JPanel botonesBusqueda = new JPanel(
                new GridLayout(1, 2, 8, 0));

        botonesBusqueda.setOpaque(false);
        botonesBusqueda.add(botonBuscar);
        botonesBusqueda.add(botonTodos);

        busqueda.add(campoBuscar, BorderLayout.CENTER);
        busqueda.add(botonesBusqueda, BorderLayout.EAST);

        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "DNI", "Nombre completo", "Usuario",
                    "Rol", "CIP", "Proyecto"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaPersonal = new JTable(modeloTabla);
        tablaPersonal.setRowHeight(30);
        tablaPersonal.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tablaPersonal.setForeground(TEXTO);
        tablaPersonal.setBackground(CAMPO);
        tablaPersonal.setSelectionBackground(new Color(43, 76, 116));
        tablaPersonal.setSelectionForeground(Color.WHITE);
        tablaPersonal.setGridColor(BORDE);
        tablaPersonal.setShowGrid(true);
        tablaPersonal.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        tablaPersonal.setAutoCreateRowSorter(true);
        tablaPersonal.getTableHeader().setReorderingAllowed(false);
        tablaPersonal.getTableHeader().setPreferredSize(
                new Dimension(0, 34));
        tablaPersonal.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 11));
        tablaPersonal.getTableHeader().setForeground(TEXTO);
        tablaPersonal.getTableHeader().setBackground(
                new Color(31, 45, 64));

        tablaPersonal.getSelectionModel().addListSelectionListener(
                this::cargarEmpleadoSeleccionado);

        JScrollPane desplazamientoTabla = new JScrollPane(tablaPersonal);
        desplazamientoTabla.setBorder(new LineBorder(BORDE, 1));
        desplazamientoTabla.getViewport().setBackground(CAMPO);
        desplazamientoTabla.getVerticalScrollBar().setUnitIncrement(16);

        zonaTabla.add(busqueda, BorderLayout.NORTH);
        zonaTabla.add(desplazamientoTabla, BorderLayout.CENTER);

        tarjeta.add(zonaTabla, BorderLayout.CENTER);

        return tarjeta;
    }

    // Cargar proyectos en el selector
    private void cargarProyectos() {

        cargandoProyectos = true;
        comboProyecto.removeAllItems();

        Proyecto[] proyectos = sesion.listarProyectos();

        for (Proyecto proyecto : proyectos) {
            comboProyecto.addItem(proyecto);
        }

        cargandoProyectos = false;

        comboProyecto.setEnabled(comboProyecto.getItemCount() > 0);
    }

    // Actualizar la tabla de empleados
    private void actualizarTabla() {

        if (modeloTabla == null) {
            return;
        }

        modeloTabla.setRowCount(0);

        Empleado[] empleados = sesion.listarEmpleados();

        for (Empleado empleado : empleados) {

            String cip = "";
            String proyecto = "";

            if (empleado instanceof IngenieroResidente) {

                IngenieroResidente ingeniero =
                        (IngenieroResidente) empleado;

                cip = ingeniero.getNumeroCIP();
                proyecto = ingeniero.getCodigoProyectoCargo();
            }

            modeloTabla.addRow(new Object[]{
                empleado.getDni(),
                empleado.getNombreCompleto(),
                empleado.getUsuario(),
                empleado.getRol(),
                cip,
                proyecto
            });
        }

        etiquetaCantidad.setText(
                empleados.length + (empleados.length == 1
                        ? " empleado encontrado"
                        : " empleados encontrados"));
    }

    // Registrar un empleado
    private void registrarEmpleado() {

        Empleado empleado = crearEmpleadoDesdeFormulario();

        if (empleado == null) {
            return;
        }

        String resultado = sesion.registrarEmpleado(empleado);

        mostrarResultado(
                resultado,
                "Registro de empleado",
                "Empleado registrado correctamente.");

        if ("Empleado registrado correctamente.".equals(resultado)) {
            actualizarTabla();
            limpiarFormulario();
        }
    }

    // Buscar empleado por DNI
    private void buscarEmpleado() {

        String dni = campoBuscar.getText().trim();

        if (dni.isEmpty()) {
            mostrarMensaje(
                    "Ingresa el DNI del empleado que deseas buscar.",
                    "Busqueda");
            campoBuscar.requestFocus();
            return;
        }

        Empleado empleado = sesion.buscarEmpleado(dni);

        if (empleado == null) {
            mostrarMensaje(
                    "No se encontro un empleado con ese DNI.",
                    "Busqueda");
            return;
        }

        cargarDatosEmpleado(empleado);

        for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {

            if (modeloTabla.getValueAt(fila, 0).toString()
                    .equalsIgnoreCase(empleado.getDni())) {

                int filaVista = tablaPersonal.convertRowIndexToView(fila);

                tablaPersonal.setRowSelectionInterval(
                        filaVista, filaVista);

                tablaPersonal.scrollRectToVisible(
                        tablaPersonal.getCellRect(filaVista, 0, true));

                break;
            }
        }
    }

    // Cargar datos del empleado seleccionado en la tabla
    private void cargarEmpleadoSeleccionado(ListSelectionEvent evento) {

        if (evento.getValueIsAdjusting()) {
            return;
        }

        int filaVista = tablaPersonal.getSelectedRow();

        if (filaVista < 0) {
            return;
        }

        int filaModelo = tablaPersonal.convertRowIndexToModel(filaVista);
        String dni = modeloTabla.getValueAt(filaModelo, 0).toString();

        Empleado empleado = sesion.buscarEmpleado(dni);

        if (empleado != null) {
            cargarDatosEmpleado(empleado);
        }
    }

    // Mostrar los datos del empleado en el formulario
    private void cargarDatosEmpleado(Empleado empleado) {

        cargandoFormulario = true;

        dniSeleccionado = empleado.getDni();

        campoDni.setText(empleado.getDni());
        campoNombres.setText(empleado.getNombres());
        campoApellidos.setText(empleado.getApellidos());
        campoUsuario.setText(empleado.getUsuario());
        campoContrasena.setText("");

        comboRol.setSelectedItem(empleado.getRol());

        campoCip.setText("");
        comboProyecto.setSelectedItem(null);

        if (empleado instanceof IngenieroResidente) {

            IngenieroResidente ingeniero =
                    (IngenieroResidente) empleado;

            campoCip.setText(ingeniero.getNumeroCIP());

            for (int i = 0; i < comboProyecto.getItemCount(); i++) {

                Proyecto proyecto = comboProyecto.getItemAt(i);

                if (proyecto.getCodigo().equalsIgnoreCase(
                        ingeniero.getCodigoProyectoCargo())) {

                    comboProyecto.setSelectedIndex(i);
                    break;
                }
            }
        }

        cargandoFormulario = false;

        actualizarCamposRol();
        etiquetaEstado.setText(
                "Empleado seleccionado: " + empleado.getDni());
    }

    // Modificar los datos de un empleado
    private void modificarEmpleado() {

        if (dniSeleccionado == null) {
            mostrarMensaje(
                    "Primero busca o selecciona un empleado de la tabla.",
                    "Modificar empleado");
            return;
        }

        String dniNuevo = campoDni.getText().trim();
        String nombres = campoNombres.getText().trim();
        String apellidos = campoApellidos.getText().trim();
        String usuario = campoUsuario.getText().trim();
        String contrasena = obtenerContrasena();

        if (dniNuevo.isEmpty() || nombres.isEmpty()
                || apellidos.isEmpty() || usuario.isEmpty()
                || contrasena.isEmpty()) {

            mostrarMensaje(
                    "Completa todos los campos. Para modificar, ingresa una nueva contrasena.",
                    "Datos incompletos");
            return;
        }

        String rol = (String) comboRol.getSelectedItem();
        String cip = campoCip.getText().trim();
        Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

        if ("Ingeniero Residente".equals(rol)) {

            if (cip.isEmpty() || proyecto == null) {
                mostrarMensaje(
                        "El ingeniero residente necesita un numero CIP y un proyecto asignado.",
                        "Datos incompletos");
                return;
            }
        }

        Empleado actual = sesion.buscarEmpleado(dniSeleccionado);
        if (actual == null) {
            mostrarMensaje(
                    "El empleado seleccionado ya no existe.",
                    "Modificar empleado");
            actualizarTabla();
            limpiarFormulario();
            return;
        }

        Empleado empleadoSesion = sesion.getEmpleadoActual();

        boolean modificaSesionActual = empleadoSesion != null
                && empleadoSesion.getDni().equalsIgnoreCase(dniSeleccionado);

        String resultado = sesion.modificarEmpleado(
                dniSeleccionado,
                dniNuevo,
                nombres,
                apellidos,
                usuario,
                contrasena);

        if (!"Empleado modificado correctamente.".equals(resultado)) {
            mostrarResultado(
                    resultado,
                    "Modificar empleado",
                    "Empleado modificado correctamente.");
            return;
        }

        String codigoProyecto = proyecto != null
                ? proyecto.getCodigo() : "";

        resultado = sesion.modificarRolEmpleado(
                dniNuevo,
                rol,
                cip,
                codigoProyecto);

        if (!"Rol del empleado modificado correctamente.".equals(resultado)) {
            mostrarResultado(
                    resultado,
                    "Modificar rol",
                    "Rol del empleado modificado correctamente.");

            if (modificaSesionActual) {
                cerrarVentanaYActualizarSesion();
                return;
            }

            actualizarTabla();

            Empleado actualizado = sesion.buscarEmpleado(dniNuevo);
            if (actualizado != null) {
                cargarDatosEmpleado(actualizado);
            }

            return;
        }

        if (modificaSesionActual) {
            cerrarVentanaYActualizarSesion();
            return;
        }

        mostrarResultado(
                "Empleado modificado correctamente.",
                "Modificar empleado",
                "Empleado modificado correctamente.");

        actualizarTabla();
        limpiarFormulario();
    }

    // Eliminar un empleado
    private void eliminarEmpleado() {

        if (dniSeleccionado == null) {
            mostrarMensaje(
                    "Primero busca o selecciona un empleado de la tabla.",
                    "Eliminar empleado");
            return;
        }

        Empleado empleado = sesion.buscarEmpleado(dniSeleccionado);

        if (empleado == null) {
            mostrarMensaje(
                    "El empleado seleccionado ya no existe.",
                    "Eliminar empleado");
            actualizarTabla();
            limpiarFormulario();
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Estas seguro de eliminar a "
                + empleado.getNombreCompleto() + "?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        Empleado empleadoSesion = sesion.getEmpleadoActual();

        boolean eliminaSesionActual = empleadoSesion != null
                && empleadoSesion.getDni().equalsIgnoreCase(dniSeleccionado);

        String resultado = sesion.eliminarEmpleado(dniSeleccionado);

        if (!"Empleado eliminado correctamente.".equals(resultado)) {
            mostrarResultado(
                    resultado,
                    "Eliminar empleado",
                    "Empleado eliminado correctamente.");
            return;
        }

        if (eliminaSesionActual || !sesion.estaAutenticado()) {
            cerrarVentanaYActualizarSesion();
            return;
        }

        mostrarResultado(
                resultado,
                "Eliminar empleado",
                "Empleado eliminado correctamente.");

        actualizarTabla();
        limpiarFormulario();
    }

    // Crear un empleado a partir del formulario
    private Empleado crearEmpleadoDesdeFormulario() {

        String dni = campoDni.getText().trim();
        String nombres = campoNombres.getText().trim();
        String apellidos = campoApellidos.getText().trim();
        String usuario = campoUsuario.getText().trim();
        String contrasena = obtenerContrasena();
        String rol = (String) comboRol.getSelectedItem();

        if (dni.isEmpty() || nombres.isEmpty()
                || apellidos.isEmpty() || usuario.isEmpty()
                || contrasena.isEmpty()) {

            mostrarMensaje(
                    "Completa todos los campos obligatorios.",
                    "Datos incompletos");
            return null;
        }

        if ("Administrador".equals(rol)) {
            return new Administrador(
                    dni, nombres, apellidos, usuario, contrasena);
        }

        if ("Asesor Inmobiliario".equals(rol)) {
            return new AsesorInmobiliario(
                    dni, nombres, apellidos, usuario, contrasena);
        }

        if ("Ingeniero Residente".equals(rol)) {

            String cip = campoCip.getText().trim();
            Proyecto proyecto = (Proyecto) comboProyecto.getSelectedItem();

            if (cip.isEmpty() || proyecto == null) {
                mostrarMensaje(
                        "El ingeniero residente necesita un numero CIP y un proyecto asignado.",
                        "Datos incompletos");
                return null;
            }

            return new IngenieroResidente(
                    dni,
                    nombres,
                    apellidos,
                    usuario,
                    contrasena,
                    cip,
                    proyecto.getCodigo());
        }

        mostrarMensaje("Selecciona un rol valido.", "Datos incorrectos");
        return null;
    }

    // Actualizar campos que dependen del rol seleccionado
    private void actualizarCamposRol() {

        if (filaCip == null || comboRol == null) {
            return;
        }

        boolean esIngeniero =
                "Ingeniero Residente".equals(comboRol.getSelectedItem());

        filaCip.setVisible(esIngeniero);
        filaProyecto.setVisible(esIngeniero);

        filaCip.getParent().revalidate();
        filaCip.getParent().repaint();
    }

    // Limpiar todos los campos del formulario
    private void limpiarFormulario() {

        cargandoFormulario = true;

        dniSeleccionado = null;

        campoDni.setText("");
        campoNombres.setText("");
        campoApellidos.setText("");
        campoUsuario.setText("");
        campoContrasena.setText("");
        campoCip.setText("");
        campoBuscar.setText("");

        comboRol.setSelectedIndex(0);
        comboProyecto.setSelectedItem(null);

        tablaPersonal.clearSelection();

        cargandoFormulario = false;

        actualizarCamposRol();
        etiquetaEstado.setText("Formulario limpio.");
    }

    // Crear un campo de texto con el estilo de la interfaz
    private JTextField crearCampoTexto() {

        JTextField campo = new JTextField();
        configurarCampo(campo);

        return campo;
    }

    // Configurar el estilo de un campo de texto
    private void configurarCampo(JTextField campo) {

        campo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setBackground(CAMPO);

        campo.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDE, 1),
                new EmptyBorder(8, 10, 8, 10)));

        campo.setPreferredSize(new Dimension(240, 38));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    // Crear una fila con etiqueta y componente
    private JPanel crearCampo(String texto, Component componente) {

        JPanel fila = new JPanel();
        fila.setOpaque(false);
        fila.setLayout(new BoxLayout(fila, BoxLayout.Y_AXIS));
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nombre = etiqueta(texto, SECUNDARIO, 11, true);
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);

        componente.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        componente.setPreferredSize(new Dimension(240, 38));

        if (componente instanceof JComponent) {
            ((JComponent) componente).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        fila.add(nombre);
        fila.add(Box.createVerticalStrut(5));
        fila.add(componente);
        fila.add(Box.createVerticalStrut(10));

        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        return fila;
    }

    // Configurar el selector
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

    // Obtener la contrasena y limpiar el arreglo temporal
    private String obtenerContrasena() {

        char[] caracteres = campoContrasena.getPassword();
        String contrasena = new String(caracteres);

        Arrays.fill(caracteres, '\0');

        return contrasena.trim();
    }

    // Mostrar resultado de una operacion
    private void mostrarResultado(
            String resultado,
            String titulo,
            String mensajeExito) {

        boolean correcto = mensajeExito.equals(resultado);

        JOptionPane.showMessageDialog(
                this,
                resultado,
                titulo,
                correcto
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);

        etiquetaEstado.setText(resultado);
    }

    // Mostrar un mensaje informativo
    private void mostrarMensaje(String mensaje, String titulo) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                titulo,
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Cerrar esta ventana y actualizar la sesion principal
    private void cerrarVentanaYActualizarSesion() {

        dispose();

        if (accionAlActualizarSesion != null) {
            accionAlActualizarSesion.run();
        }
    }
}
