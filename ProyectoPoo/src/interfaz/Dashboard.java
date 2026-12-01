package interfaz;

import gestion.empleados.SesionEmpleado;
import modelo.empleados.Empleado;
import modelo.empleados.IngenieroResidente;
import interfaz.administrador.VentanaProyectos;
import interfaz.administrador.VentanaUnidades;
import interfaz.administrador.VentanaPrecios;
import interfaz.administrador.VentanaPersonal;
import interfaz.asesor.VentanaClientes;
import interfaz.asesor.VentanaPagos;
import interfaz.asesor.VentanaVentas;
import interfaz.administrador.VentanaAdicionales;
import interfaz.administrador.VentanaReportes;
import interfaz.ingeniero.VentanaAvanceObra;
import interfaz.ingeniero.VentanaEntregas;
import interfaz.ingeniero.VentanaPostventa;
import gestion.obra.GestionOperativa;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

public class Dashboard extends JFrame {

    private static final Color FONDO = new Color(14, 20, 31);
    private static final Color SIDEBAR = new Color(17, 26, 40);
    private static final Color TARJETA = new Color(25, 34, 49);
    private static final Color BORDE = new Color(48, 63, 83);
    private static final Color TEXTO = new Color(238, 243, 250);
    private static final Color SECUNDARIO = new Color(155, 169, 188);
    private static final Color AZUL = new Color(48, 125, 246);

    private final SesionEmpleado sesion;
    private final Empleado empleado;
    private final JPanel contenido;
    private final JLabel tituloPagina;

    public Dashboard(SesionEmpleado sesion) {

        if (sesion == null || !sesion.estaAutenticado()) {
            throw new IllegalArgumentException(
                    "Se necesita una sesion autenticada para abrir el Dashboard.");
        }

        this.sesion = sesion;
        this.empleado = sesion.getEmpleadoActual();

        // Conecta adicionales y paquetes (RF04) con la ventana de ventas (RF05)
        GestionOperativa.inicializar();

        if (empleado == null) {
            throw new IllegalStateException(
                    "No se pudo recuperar el empleado autenticado.");
        }

        setTitle("Sistema de Gestion Inmobiliaria");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        contenido = new JPanel(new BorderLayout(0, 20));
        contenido.setBackground(FONDO);
        contenido.setBorder(new EmptyBorder(28, 32, 28, 32));

        tituloPagina = new JLabel("Inicio");
        tituloPagina.setForeground(TEXTO);
        tituloPagina.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JPanel zonaPrincipal = new JPanel(new BorderLayout());
        zonaPrincipal.setBackground(FONDO);
        zonaPrincipal.add(crearEncabezado(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(contenido);
        zonaPrincipal.add(scroll, BorderLayout.CENTER);
        zonaPrincipal.setBorder(BorderFactory.createEmptyBorder());

        scroll.setBorder(null);
        scroll.getViewport().setBackground(FONDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        setLayout(new BorderLayout());

        add(crearBarraLateral(), BorderLayout.WEST);
        add(zonaPrincipal, BorderLayout.CENTER);

        mostrarInicio();
    }

    // Crear barra lateral
    private JPanel crearBarraLateral() {

        JPanel lateral = new JPanel(new BorderLayout());

        lateral.setPreferredSize(new Dimension(250, 0));
        lateral.setBackground(SIDEBAR);

        lateral.setBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 0, 1, BORDE));

        JPanel marca = new JPanel();
        marca.setOpaque(false);
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setBorder(new EmptyBorder(28, 22, 25, 22));

        JLabel logo = new JLabel(" IM ");
        logo.setOpaque(true);
        logo.setBackground(AZUL);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setBorder(new EmptyBorder(8, 8, 8, 8));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nombreSistema = etiqueta(
                "INMOBILIARIA", TEXTO, 14, true);

        JLabel subtitulo = etiqueta(
                "Panel de gestion", SECUNDARIO, 11, false);

        nombreSistema.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        marca.add(logo);
        marca.add(Box.createVerticalStrut(16));
        marca.add(nombreSistema);
        marca.add(Box.createVerticalStrut(4));
        marca.add(subtitulo);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(8, 14, 12, 14));

        JLabel encabezadoMenu = etiqueta(
                "MENU PRINCIPAL",
                new Color(111, 132, 158),
                10,
                true);

        encabezadoMenu.setAlignmentX(Component.LEFT_ALIGNMENT);

        menu.add(encabezadoMenu);
        menu.add(Box.createVerticalStrut(13));

        agregarOpcion(menu, "Inicio", this::mostrarInicio);

        // Mostrar opciones de administrador
        if (sesion.puedeGestionarEmpleados()) {
            agregarOpcion(
                    menu,
                    "Gestion de personal",
                    this::mostrarRF01);
        }

        if (sesion.puedeModificarProyectos()) {
            agregarOpcion(
                    menu,
                    "Proyectos",
                    () -> mostrarRF02("Proyectos inmobiliarios"));
        }

        if (sesion.puedeModificarUnidades()) {
            agregarOpcion(
                    menu,
                    "Unidades inmobiliarias",
                    () -> mostrarRF02("Unidades inmobiliarias"));
        }

        if (sesion.puedeModificarPrecios()) {
            agregarOpcion(
                    menu,
                    "Precios y recargos",
                    () -> mostrarRF02("Precios y recargos"));
        }

        if (sesion.puedeGestionarAdicionales()) {
            agregarOpcion(
                    menu,
                    "Adicionales y paquetes",
                    this::mostrarRF04);
        }

        if (sesion.puedeGestionarEmpleados()) {
            agregarOpcion(
                    menu,
                    "Reportes gerenciales",
                    this::mostrarRF08);
        }

        // Mostrar opciones de otros roles
        if (sesion.puedeGestionarClientes()) {
            agregarOpcion(
                    menu,
                    "Clientes",
                    this::mostrarRF03);
        }

        if (sesion.puedeGestionarVentas()) {
            agregarOpcion(
                    menu,
                    "Ventas",
                    this::mostrarRF05);
        }

        if (sesion.puedeGestionarPagos()) {
            agregarOpcion(
                    menu,
                    "Pagos y facturacion",
                    this::mostrarRF06);
        }

        if (sesion.puedeRegistrarAvanceObra()) {
            agregarOpcion(
                    menu,
                    "Avance de obra",
                    this::mostrarAvanceObra);
        }

        if (sesion.puedeRegistrarEntregaUnidades()) {
            agregarOpcion(
                    menu,
                    "Entrega de unidades",
                    this::mostrarEntregas);
        }

        if (sesion.puedeRegistrarObservacionesPostventa()) {
            agregarOpcion(
                    menu,
                    "Postventa",
                    this::mostrarPostventa);
        }

        // Mostrar informacion del empleado
        JPanel perfil = new JPanel();
        perfil.setOpaque(false);
        perfil.setLayout(new BoxLayout(perfil, BoxLayout.Y_AXIS));
        perfil.setBorder(new EmptyBorder(15, 20, 22, 20));

        JLabel nombre = etiqueta(
                empleado.getNombreCompleto(),
                TEXTO,
                12,
                true);

        JLabel rol = etiqueta(
                empleado.getRol(),
                new Color(130, 180, 245),
                11,
                false);

        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        rol.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton cerrar = new JButton("Cerrar sesion");

        cerrar.setForeground(new Color(255, 170, 170));
        cerrar.setBackground(new Color(48, 32, 43));
        cerrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cerrar.setFocusPainted(false);
        cerrar.setBorder(new EmptyBorder(11, 13, 11, 13));
        cerrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        cerrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        cerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        cerrar.addActionListener(e -> cerrarSesion());

        perfil.add(nombre);
        perfil.add(Box.createVerticalStrut(4));
        perfil.add(rol);
        perfil.add(Box.createVerticalStrut(16));
        perfil.add(cerrar);

        lateral.add(marca, BorderLayout.NORTH);
        lateral.add(menu, BorderLayout.CENTER);
        lateral.add(perfil, BorderLayout.SOUTH);

        return lateral;
    }

    // Crear encabezado
    private JPanel crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.setBorder(new EmptyBorder(22, 32, 12, 32));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel descripcion = etiqueta(
                "Resumen general de tu espacio de trabajo",
                SECUNDARIO,
                12,
                false);

        textos.add(tituloPagina);
        textos.add(Box.createVerticalStrut(5));
        textos.add(descripcion);

        JLabel rol = new JLabel(empleado.getRol());
        rol.setForeground(new Color(164, 202, 255));
        rol.setBackground(new Color(29, 54, 86));
        rol.setOpaque(true);
        rol.setFont(new Font("Segoe UI", Font.BOLD, 11));
        rol.setBorder(new EmptyBorder(9, 13, 9, 13));

        encabezado.add(textos, BorderLayout.WEST);
        encabezado.add(rol, BorderLayout.EAST);

        return encabezado;
    }

    // Agregar opcion al menu
    private void agregarOpcion(
            JPanel menu,
            String texto,
            Runnable accion) {

        JButton boton = new JButton(texto);

        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setForeground(new Color(205, 216, 231));
        boton.setBackground(SIDEBAR);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(12, 13, 12, 10));
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        boton.addActionListener(e -> accion.run());

        menu.add(boton);
        menu.add(Box.createVerticalStrut(4));
    }

    // Mostrar panel de inicio
    private void mostrarInicio() {

        tituloPagina.setText("Inicio");
        contenido.removeAll();
        contenido.setLayout(new BorderLayout(0, 22));

        JPanel bienvenida = tarjeta(new BorderLayout());

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        textos.add(etiqueta(
                "Bienvenido, " + empleado.getNombres(),
                TEXTO,
                23,
                true));

        textos.add(Box.createVerticalStrut(8));

        textos.add(etiqueta(
                "Has iniciado sesion como " + empleado.getRol() + ".",
                SECUNDARIO,
                13,
                false));

        bienvenida.add(textos, BorderLayout.CENTER);

        contenido.add(bienvenida, BorderLayout.NORTH);

        if (sesion.puedeGestionarEmpleados()) {

            JPanel resumen = new JPanel(
                    new BorderLayout(0, 18));

            resumen.setOpaque(false);

            JPanel indicadores = new JPanel(
                    new GridLayout(1, 3, 15, 0));

            indicadores.setOpaque(false);

            indicadores.add(indicador(
                    "Empleados registrados",
                    String.valueOf(sesion.listarEmpleados().length),
                    "RF01"));

            indicadores.add(indicador(
                    "Proyectos registrados",
                    String.valueOf(sesion.listarProyectos().length),
                    "RF02"));

            indicadores.add(indicador(
                    "Unidades inmobiliarias",
                    String.valueOf(sesion.listarUnidades().length),
                    "RF02"));

            JLabel tituloAccesos = etiqueta(
                    "Accesos de administracion",
                    TEXTO,
                    16,
                    true);

            JPanel accesos = new JPanel(
                    new GridLayout(0, 2, 12, 12));

            accesos.setOpaque(false);

            accesos.add(acceso(
                    "Gestion de personal",
                    "Empleados, roles y asignaciones de ingenieros."));

            accesos.add(acceso(
                    "Proyectos inmobiliarios",
                    "Registro y administracion de proyectos."));

            accesos.add(acceso(
                    "Unidades inmobiliarias",
                    "Registro, consulta y administracion de unidades."));

            accesos.add(acceso(
                    "Precios y recargos",
                    "Actualizacion de precios base y recargos por tipo de unidad."));

            JPanel zonaAccesos = new JPanel(
                    new BorderLayout(0, 12));

            zonaAccesos.setOpaque(false);
            zonaAccesos.add(tituloAccesos, BorderLayout.NORTH);
            zonaAccesos.add(accesos, BorderLayout.CENTER);

            resumen.add(indicadores, BorderLayout.NORTH);
            resumen.add(zonaAccesos, BorderLayout.CENTER);

            contenido.add(resumen, BorderLayout.CENTER);

        } else {

            JPanel resumen = tarjeta(new BorderLayout(0, 12));

            JPanel textosRol = new JPanel();
            textosRol.setOpaque(false);
            textosRol.setLayout(new BoxLayout(textosRol, BoxLayout.Y_AXIS));

            textosRol.add(etiqueta(
                    "Tus accesos disponibles",
                    TEXTO,
                    17,
                    true));

            textosRol.add(Box.createVerticalStrut(9));

            textosRol.add(etiqueta(
                    "El menu lateral muestra las opciones autorizadas para tu rol.",
                    SECUNDARIO,
                    13,
                    false));

            if (empleado instanceof IngenieroResidente) {

                IngenieroResidente ingeniero =
                        (IngenieroResidente) empleado;

                textosRol.add(Box.createVerticalStrut(15));

                textosRol.add(etiqueta(
                        "Proyecto asignado: "
                        + ingeniero.getCodigoProyectoCargo(),
                        new Color(164, 202, 255),
                        13,
                        false));
            }

            resumen.add(textosRol, BorderLayout.NORTH);
            contenido.add(resumen, BorderLayout.CENTER);
        }

        contenido.revalidate();
        contenido.repaint();
    }

    // Crear indicador
    private JPanel indicador(
            String nombre,
            String valor,
            String referencia) {

        JPanel panel = tarjeta(new BorderLayout(0, 10));

        panel.add(
                etiqueta(nombre, SECUNDARIO, 12, false),
                BorderLayout.NORTH);

        JPanel inferior = new JPanel(new BorderLayout());
        inferior.setOpaque(false);

        inferior.add(
                etiqueta(valor, TEXTO, 30, true),
                BorderLayout.WEST);

        inferior.add(
                etiqueta(referencia, new Color(125, 180, 255), 10, true),
                BorderLayout.EAST);

        panel.add(inferior, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(180, 112));

        return panel;
    }

    // Crear tarjeta de acceso
    private JPanel acceso(
            String nombre,
            String descripcion) {

        JPanel panel = tarjeta(new BorderLayout(0, 8));

        panel.add(
                etiqueta(nombre, TEXTO, 14, true),
                BorderLayout.NORTH);

        JLabel detalle = new JLabel(
                "<html><div style='width:240px'>"
                + descripcion
                + "</div></html>");

        detalle.setForeground(SECUNDARIO);
        detalle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(detalle, BorderLayout.CENTER);

        return panel;
    }

    // Crear tarjeta
    private JPanel tarjeta(BorderLayout layout) {

        JPanel panel = new JPanel(layout);
        panel.setBackground(TARJETA);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE),
                        new EmptyBorder(20, 21, 20, 21)));

        return panel;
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

    // Abrir la ventana de gestion de personal RF01
    private void mostrarRF01() {

        VentanaPersonal ventana = new VentanaPersonal(
                sesion,
                () -> {
                    dispose();

                    if (sesion.estaAutenticado()) {
                        new Dashboard(sesion).setVisible(true);
                    } else {
                        new interfaz.login.VentanaLogin(sesion).setVisible(true);
                    }
                });

        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    }

    // Abrir las ventanas de gestion de proyectos, unidades y precios
    private void mostrarRF02(String modulo) {

        if ("Proyectos inmobiliarios".equals(modulo)) {

            VentanaProyectos ventana = new VentanaProyectos(sesion);
            ventana.setLocationRelativeTo(this);
            ventana.setVisible(true);

            return;
        }

        if ("Unidades inmobiliarias".equals(modulo)) {

            VentanaUnidades ventana = new VentanaUnidades(sesion);
            ventana.setLocationRelativeTo(this);
            ventana.setVisible(true);

            return;
        }

        if ("Precios y recargos".equals(modulo)) {

            VentanaPrecios ventana = new VentanaPrecios(sesion);
            ventana.setLocationRelativeTo(this);
            ventana.setVisible(true);
        }
    }

    // Abrir la ventana de gestion de clientes RF03
    private void mostrarRF03() {

        VentanaClientes ventana = new VentanaClientes(sesion);
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    }

    // Abrir la ventana de separacion y venta RF05
    private void mostrarRF05() {

        VentanaVentas ventana = new VentanaVentas(sesion);
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    }

    // Abrir la ventana de pagos y facturacion RF06 y RF07
    private void mostrarRF06() {

        VentanaPagos ventana = new VentanaPagos(sesion, null);
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    }




    // Abrir la ventana de adicionales y paquetes RF04
    private void mostrarRF04() {

        VentanaAdicionales ventana = new VentanaAdicionales(sesion);
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    }

    // Abrir la ventana de reportes gerenciales RF08
    private void mostrarRF08() {

        VentanaReportes ventana = new VentanaReportes(sesion);
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    }

    // Abrir la ventana de avance de obra RF06
    private void mostrarAvanceObra() {

        try {
            VentanaAvanceObra ventana = new VentanaAvanceObra(sesion);
            ventana.setLocationRelativeTo(this);
            ventana.setVisible(true);
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Avance de obra", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Abrir la ventana de entrega de unidades RF06
    private void mostrarEntregas() {

        try {
            VentanaEntregas ventana = new VentanaEntregas(sesion);
            ventana.setLocationRelativeTo(this);
            ventana.setVisible(true);
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Entrega de unidades", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Abrir la ventana de postventa RF06
    private void mostrarPostventa() {

        try {
            VentanaPostventa ventana = new VentanaPostventa(sesion);
            ventana.setLocationRelativeTo(this);
            ventana.setVisible(true);
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Postventa", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Mostrar modulo pendiente de integracion
    private void mostrarPendiente(String modulo) {

        mostrarModulo(
                modulo,
                "Esta funcionalidad corresponde a otro requerimiento del proyecto. "
                + "Se habilitara cuando se integre el modulo desarrollado por su responsable.");
    }

    // Mostrar contenido del modulo seleccionado
    private void mostrarModulo(
            String titulo,
            String descripcion) {

        tituloPagina.setText(titulo);
        contenido.removeAll();
        contenido.setLayout(new BorderLayout());

        JPanel panel = tarjeta(new BorderLayout(0, 14));

        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));

        cabecera.add(etiqueta(titulo, TEXTO, 21, true));
        cabecera.add(Box.createVerticalStrut(9));

        cabecera.add(etiqueta(
                "INTERFAZ EN DESARROLLO",
                new Color(255, 205, 112),
                10,
                true));

        JLabel detalle = new JLabel(
                "<html><div style='width:560px'>"
                + descripcion
                + "</div></html>");

        detalle.setForeground(SECUNDARIO);
        detalle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(detalle, BorderLayout.CENTER);

        contenido.add(panel, BorderLayout.NORTH);

        contenido.revalidate();
        contenido.repaint();
    }

    // Cerrar sesion
    private void cerrarSesion() {

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas cerrar la sesion actual?",
                "Confirmar cierre de sesion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        sesion.cerrarSesion();

        dispose();

        new interfaz.login.VentanaLogin(sesion).setVisible(true);
    }
}
