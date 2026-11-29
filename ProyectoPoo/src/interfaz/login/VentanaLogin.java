
package interfaz.login;

import gestion.empleados.GestionEmpleados;
import gestion.empleados.SesionEmpleado;
import gestion.proyectos.GestionProyectos;
import modelo.empleados.Administrador;
import interfaz.Dashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Arrays;

public class VentanaLogin extends JFrame {

    private static final Color FONDO = new Color(14, 20, 31);
    private static final Color TARJETA = new Color(25, 34, 49);
    private static final Color CAMPO = new Color(17, 26, 40);
    private static final Color TEXTO = new Color(238, 243, 250);
    private static final Color SECUNDARIO = new Color(155, 169, 188);
    private static final Color AZUL = new Color(48, 125, 246);
    private static final Color BORDE = new Color(54, 68, 88);

    private final SesionEmpleado sesion;

    private CardLayout administradorTarjetas;
    private JPanel panelTarjetas;

    private JTextField campoUsuario;
    private JPasswordField campoContrasena;

    private JLabel etiquetaMensaje;
    private JLabel etiquetaNombre;
    private JLabel etiquetaRol;

    private char caracterOculto;

    // Constructor principal
    public VentanaLogin() {
        this(crearSesionInicial());
    }

    // Constructor para recibir una sesion existente
    public VentanaLogin(SesionEmpleado sesion) {

        if (sesion == null) {
            throw new IllegalArgumentException(
                    "La sesion no puede ser nula.");
        }

        this.sesion = sesion;

        setTitle("Proyecto POO | Inicio de sesion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        setContentPane(crearContenido());
    }

    public SesionEmpleado getSesionEmpleado() {
        return sesion;
    }

    // Crear sesion inicial para las primeras pruebas
    private static SesionEmpleado crearSesionInicial() {

        GestionProyectos gestionProyectos =
                new GestionProyectos();

        GestionEmpleados gestionEmpleados =
                new GestionEmpleados(gestionProyectos);

        Administrador administrador = new Administrador(
                "00000001",
                "Administrador",
                "General",
                "admin",
                "Admin123*"
        );

        String resultado =
                gestionEmpleados.registrarEmpleado(administrador);

        if (!"Empleado registrado correctamente.".equals(resultado)) {
            throw new IllegalStateException(
                    "No se pudo crear el administrador inicial: "
                    + resultado);
        }

        return new SesionEmpleado(
                gestionEmpleados,
                gestionProyectos);
    }

    // Contenedor principal
    private JPanel crearContenido() {

        administradorTarjetas = new CardLayout();

        panelTarjetas = new JPanel(administradorTarjetas);
        panelTarjetas.setBackground(FONDO);

        panelTarjetas.add(crearPanelLogin(), "LOGIN");
        panelTarjetas.add(crearPanelBienvenida(), "BIENVENIDA");

        JPanel contenido = new JPanel(new GridLayout(1, 2));

        contenido.add(crearPanelMarca());
        contenido.add(panelTarjetas);

        return contenido;
    }

    // Panel izquierdo de identidad visual
    private JPanel crearPanelMarca() {

        JPanel panel = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setPaint(new GradientPaint(
                        0, 0,
                        new Color(19, 39, 65),
                        getWidth(), getHeight(),
                        new Color(24, 67, 91)));

                g2.fillRect(
                        0, 0,
                        getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 14));

                g2.fillOval(
                        getWidth() - 190, -100,
                        330, 330);

                g2.fillOval(
                        -130, getHeight() - 190,
                        300, 300);

                g2.dispose();
            }
        };

        panel.setBorder(
                new EmptyBorder(58, 54, 48, 48));

        JPanel textos = new JPanel();

        textos.setOpaque(false);
        textos.setLayout(
                new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel marca = new JLabel("PROYECTO POO");
        marca.setFont(
                new Font("Segoe UI", Font.BOLD, 15));
        marca.setForeground(
                new Color(142, 205, 255));

        JLabel titulo = new JLabel("Gestión");
        titulo.setFont(
                new Font("Segoe UI", Font.BOLD, 43));
        titulo.setForeground(Color.WHITE);

        JLabel titulo2 = new JLabel("inmobiliaria");
        titulo2.setFont(
                new Font("Segoe UI", Font.BOLD, 43));
        titulo2.setForeground(Color.WHITE);

        JLabel descripcion = new JLabel(
                "Administra proyectos, unidades y equipos");

        descripcion.setFont(
                new Font("Segoe UI", Font.PLAIN, 15));
        descripcion.setForeground(
                new Color(207, 220, 235));

        JLabel descripcion2 = new JLabel(
                "desde una plataforma centralizada.");

        descripcion2.setFont(
                new Font("Segoe UI", Font.PLAIN, 15));
        descripcion2.setForeground(
                new Color(207, 220, 235));

        textos.add(marca);
        textos.add(Box.createVerticalStrut(34));
        textos.add(titulo);
        textos.add(titulo2);
        textos.add(Box.createVerticalStrut(20));
        textos.add(descripcion);
        textos.add(descripcion2);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);

        JLabel version = new JLabel(
                "SISTEMA DE GESTION INTERNA | VERSION 1.0");

        version.setFont(
                new Font("Segoe UI", Font.PLAIN, 10));
        version.setForeground(
                new Color(171, 194, 215));

        pie.add(version, BorderLayout.SOUTH);

        panel.add(textos, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);

        return panel;
    }

    // Ventana de inicio de sesion
    private JPanel crearPanelLogin() {

        JPanel fondo = new JPanel(new GridBagLayout());

        fondo.setBackground(FONDO);
        fondo.setBorder(
                new EmptyBorder(30, 28, 30, 28));

        PanelTarjeta tarjeta =
                new PanelTarjeta(TARJETA, 24);

        tarjeta.setLayout(
                new BoxLayout(tarjeta, BoxLayout.Y_AXIS));

        tarjeta.setBorder(
                new EmptyBorder(38, 38, 34, 38));

        tarjeta.setPreferredSize(
                new Dimension(410, 475));

        JLabel superior = new JLabel("ACCESO AL SISTEMA");

        superior.setFont(
                new Font("Segoe UI", Font.BOLD, 11));
        superior.setForeground(
                new Color(119, 178, 255));

        JLabel titulo = new JLabel("Bienvenido");

        titulo.setFont(
                new Font("Segoe UI", Font.BOLD, 30));
        titulo.setForeground(TEXTO);

        JLabel subtitulo = new JLabel(
                "Ingresa tus credenciales para continuar.");

        subtitulo.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(SECUNDARIO);

        tarjeta.add(superior);
        tarjeta.add(Box.createVerticalStrut(9));
        tarjeta.add(titulo);
        tarjeta.add(Box.createVerticalStrut(7));
        tarjeta.add(subtitulo);
        tarjeta.add(Box.createVerticalStrut(32));

        tarjeta.add(crearEtiquetaCampo("USUARIO"));
        tarjeta.add(Box.createVerticalStrut(8));

        campoUsuario = new JTextField();

        configurarCampo(campoUsuario);

        campoUsuario.setToolTipText(
                "Escribe tu nombre de usuario");

        tarjeta.add(campoUsuario);

        tarjeta.add(Box.createVerticalStrut(20));

        tarjeta.add(crearEtiquetaCampo("CONTRASEÑA"));
        tarjeta.add(Box.createVerticalStrut(8));

        campoContrasena = new JPasswordField();

        configurarCampo(campoContrasena);

        caracterOculto = campoContrasena.getEchoChar();

        campoContrasena.setToolTipText(
                "Escribe tu contraseña");

        tarjeta.add(campoContrasena);

        tarjeta.add(Box.createVerticalStrut(10));

        JCheckBox mostrar =
                new JCheckBox("Mostrar contraseña");

        mostrar.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        mostrar.setForeground(SECUNDARIO);
        mostrar.setBackground(TARJETA);
        mostrar.setFocusPainted(false);

        mostrar.addActionListener(e -> {

            campoContrasena.setEchoChar(
                    mostrar.isSelected()
                    ? (char) 0
                    : caracterOculto);
        });

        tarjeta.add(mostrar);

        tarjeta.add(Box.createVerticalStrut(15));

        etiquetaMensaje = new JLabel(" ");

        etiquetaMensaje.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        etiquetaMensaje.setForeground(
                new Color(255, 126, 126));

        tarjeta.add(etiquetaMensaje);

        tarjeta.add(Box.createVerticalStrut(8));

        JButton botonIngresar =
                crearBoton("Iniciar sesion");

        botonIngresar.addActionListener(
                e -> iniciarSesion());

        tarjeta.add(botonIngresar);

        tarjeta.add(Box.createVerticalStrut(22));

        JLabel nota = new JLabel(
                "Acceso exclusivo para personal autorizado");

        nota.setFont(
                new Font("Segoe UI", Font.PLAIN, 11));

        nota.setForeground(
                new Color(125, 142, 164));

        nota.setAlignmentX(Component.CENTER_ALIGNMENT);

        tarjeta.add(nota);

        fondo.add(tarjeta);

        getRootPane().setDefaultButton(botonIngresar);

        return fondo;
    }

    // Pantalla temporal despues de iniciar sesion
    private JPanel crearPanelBienvenida() {

        JPanel fondo = new JPanel(new GridBagLayout());

        fondo.setBackground(FONDO);
        fondo.setBorder(
                new EmptyBorder(30, 28, 30, 28));

        PanelTarjeta tarjeta =
                new PanelTarjeta(TARJETA, 24);

        tarjeta.setLayout(
                new BoxLayout(tarjeta, BoxLayout.Y_AXIS));

        tarjeta.setBorder(
                new EmptyBorder(42, 40, 40, 40));

        tarjeta.setPreferredSize(
                new Dimension(410, 350));

        JLabel superior = new JLabel(
                "AUTENTICACION COMPLETADA");

        superior.setFont(
                new Font("Segoe UI", Font.BOLD, 11));

        superior.setForeground(
                new Color(105, 211, 164));

        superior.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel titulo = new JLabel(
                "Bienvenido al sistema");

        titulo.setFont(
                new Font("Segoe UI", Font.BOLD, 25));

        titulo.setForeground(TEXTO);

        titulo.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        etiquetaNombre = new JLabel(" ");

        etiquetaNombre.setFont(
                new Font("Segoe UI", Font.BOLD, 19));

        etiquetaNombre.setForeground(TEXTO);

        etiquetaNombre.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        etiquetaRol = new JLabel(" ");

        etiquetaRol.setFont(
                new Font("Segoe UI", Font.PLAIN, 14));

        etiquetaRol.setForeground(SECUNDARIO);

        etiquetaRol.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel descripcion = new JLabel(
                "Tu sesion se encuentra activa.");

        descripcion.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        descripcion.setForeground(SECUNDARIO);

        descripcion.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JButton botonCerrar =
                crearBoton("Cerrar sesion");

        botonCerrar.addActionListener(
                e -> cerrarSesion());

        tarjeta.add(superior);
        tarjeta.add(Box.createVerticalStrut(20));
        tarjeta.add(titulo);
        tarjeta.add(Box.createVerticalStrut(24));
        tarjeta.add(etiquetaNombre);
        tarjeta.add(Box.createVerticalStrut(7));
        tarjeta.add(etiquetaRol);
        tarjeta.add(Box.createVerticalStrut(18));
        tarjeta.add(descripcion);
        tarjeta.add(Box.createVerticalStrut(32));
        tarjeta.add(botonCerrar);

        fondo.add(tarjeta);

        return fondo;
    }

    private JLabel crearEtiquetaCampo(String texto) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(
                new Font("Segoe UI", Font.BOLD, 11));

        etiqueta.setForeground(
                new Color(190, 202, 219));

        return etiqueta;
    }

    private void configurarCampo(JTextField campo) {

        campo.setFont(
                new Font("Segoe UI", Font.PLAIN, 14));

        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setBackground(CAMPO);

        campo.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDE, 1, true),
                        new EmptyBorder(11, 13, 11, 13)));

        campo.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46));
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(
                new Font("Segoe UI", Font.BOLD, 14));

        boton.setForeground(Color.WHITE);
        boton.setBackground(AZUL);
        boton.setFocusPainted(false);

        boton.setBorder(
                new EmptyBorder(13, 20, 13, 20));

        boton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        boton.setAlignmentX(Component.LEFT_ALIGNMENT);

        boton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 48));

        boton.setOpaque(true);

        return boton;
    }

    // Validar credenciales utilizando SesionEmpleado
    private void iniciarSesion() {

        String usuario = campoUsuario.getText().trim();

        char[] clave = campoContrasena.getPassword();

        if (usuario.isEmpty() || clave.length == 0) {

            etiquetaMensaje.setText(
                    "Completa el usuario y la contraseña.");

            Arrays.fill(clave, '\0');

            return;
        }

        String contrasena = new String(clave);

        Arrays.fill(clave, '\0');

        String resultado =
                sesion.iniciarSesion(usuario, contrasena);

        campoContrasena.setText("");

        if (!sesion.estaAutenticado()) {

            etiquetaMensaje.setText(resultado);

            return;
        }
        
        dispose();
        new Dashboard(sesion).setVisible(true);


    }

    // Cerrar sesion
    private void cerrarSesion() {

        sesion.cerrarSesion();

        campoUsuario.setText("");
        campoContrasena.setText("");

        etiquetaMensaje.setText(
                "Sesion cerrada correctamente.");

        administradorTarjetas.show(
                panelTarjetas, "LOGIN");

        campoUsuario.requestFocusInWindow();
    }

    // Panel con bordes redondeados
    private static class PanelTarjeta extends JPanel {

        private final Color colorFondo;
        private final int radio;

        PanelTarjeta(Color colorFondo, int radio) {

            this.colorFondo = colorFondo;
            this.radio = radio;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(colorFondo);

            g2.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    radio, radio);

            g2.dispose();
        }
    }
}
