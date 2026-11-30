package interfaz.asesor;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import gestion.clientes.GestionClientes;
import gestion.empleados.SesionEmpleado;
import gestion.ventas.GestionComercial;
import modelo.clientes.Cliente;
import modelo.clientes.ClienteContado;
import modelo.clientes.ClienteCredito;
import modelo.clientes.ClienteCreditoHipotecario;
import modelo.clientes.ClienteMivivienda;
import modelo.clientes.Conyuge;
import modelo.ventas.ValidacionException;
import util.Formato;

// RF03 - Registrar, modificar, eliminar y buscar clientes.
public class VentanaClientes extends JFrame {

    private final GestionClientes gestion = GestionComercial.getGestionClientes();

    private final JTextField txtDni = Estilo.campo();
    private final JTextField txtNombres = Estilo.campo();
    private final JTextField txtApellidos = Estilo.campo();
    private final JComboBox<String> cboEstadoCivil = Estilo.combo();
    private final JTextField txtConyugeDni = Estilo.campo();
    private final JTextField txtConyugeNombres = Estilo.campo();
    private final JTextField txtConyugeApellidos = Estilo.campo();
    private final JTextField txtTelefono = Estilo.campo();
    private final JTextField txtCorreo = Estilo.campo();
    private final JTextField txtIngreso = Estilo.campo();
    private final JComboBox<String> cboModalidad = Estilo.combo();
    private final JTextField txtEntidad = Estilo.campo();
    private final JTextField txtBuscar = Estilo.campo();
    private final JLabel lblEstado = Estilo.texto("Listo para gestionar clientes.");
    private final JLabel lblContador = Estilo.texto("");
    private final DefaultTableModel modelo = Estilo.modeloTabla(
            "DNI", "Nombre completo", "Estado civil", "Telefono", "Ingreso familiar", "Modalidad", "Condicion");
    private final JTable tabla = Estilo.tabla(modelo);
    private Cliente[] filasMostradas = new Cliente[0];
    private String dniSeleccionado;

    public VentanaClientes(SesionEmpleado sesion) {
        super("Gestion de clientes | Sistema inmobiliario");

        // Solo el Asesor Inmobiliario gestiona clientes (RF09)
        if (sesion == null || !sesion.puedeGestionarClientes()) {
            throw new IllegalStateException("Acceso denegado a la gestion de clientes.");
        }
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);

        JPanel raiz = Estilo.raiz();
        raiz.add(Estilo.encabezado("Gestion de clientes",
                "Registra, consulta, modifica y elimina clientes con su modalidad de compra.", "RF03"),
                BorderLayout.NORTH);
        raiz.add(crearFormulario(), BorderLayout.WEST);
        raiz.add(crearTabla(), BorderLayout.CENTER);
        setContentPane(raiz);

        cboEstadoCivil.addActionListener(e -> actualizarCamposDependientes());
        cboModalidad.addActionListener(e -> actualizarCamposDependientes());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                refrescarTabla();
            }
        });
        actualizarCamposDependientes();
        refrescarTabla();
    }

    private JScrollPane crearFormulario() {
        for (String ec : Cliente.ESTADOS_CIVILES) {
            cboEstadoCivil.addItem(ec);
        }
        for (String m : Cliente.MODALIDADES) {
            cboModalidad.addItem(m);
        }
        Formulario f = new Formulario();
        f.agregarTitulo("Datos del cliente", "Completa la informacion del cliente.");
        f.agregarCampo("DNI", txtDni);
        f.agregarCampo("Nombres", txtNombres);
        f.agregarCampo("Apellidos", txtApellidos);
        f.agregarCampo("Estado civil", cboEstadoCivil);
        f.agregarCampo("DNI del conyuge", txtConyugeDni);
        f.agregarCampo("Nombres del conyuge", txtConyugeNombres);
        f.agregarCampo("Apellidos del conyuge", txtConyugeApellidos);
        f.agregarCampo("Telefono", txtTelefono);
        f.agregarCampo("Correo electronico", txtCorreo);
        f.agregarCampo("Ingreso mensual familiar (S/)", txtIngreso);
        f.agregarCampo("Modalidad de compra", cboModalidad);
        f.agregarCampo("Entidad financiera (solo credito)", txtEntidad);

        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);
        JButton btnRegistrar = Estilo.boton("Registrar", Estilo.PRIMARIO);
        JButton btnModificar = Estilo.boton("Modificar", Estilo.SECUNDARIO);
        JButton btnEliminar = Estilo.boton("Eliminar", Estilo.PELIGRO);
        JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.NEUTRO);
        botones.add(btnRegistrar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        f.agregar(botones, 10);
        f.agregar(lblEstado, 0);
        f.cerrar();

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        JScrollPane sp = Estilo.scroll(f);
        sp.getViewport().setBackground(Estilo.PANEL);
        sp.setPreferredSize(new Dimension(410, 600));
        return sp;
    }

    private JPanel crearTabla() {
        JPanel card = Estilo.tarjeta();
        JPanel arriba = new JPanel(new BorderLayout(8, 8));
        arriba.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(2, 1));
        titulos.setOpaque(false);
        titulos.add(Estilo.subtitulo("Clientes registrados"));
        titulos.add(lblContador);
        arriba.add(titulos, BorderLayout.NORTH);
        JPanel busqueda = new JPanel(new BorderLayout(8, 0));
        busqueda.setOpaque(false);
        JButton btnBuscar = Estilo.boton("Buscar", Estilo.PRIMARIO);
        JButton btnTodos = Estilo.boton("Ver todos", Estilo.NEUTRO);
        btnBuscar.setPreferredSize(new Dimension(90, 36));
        btnTodos.setPreferredSize(new Dimension(100, 36));
        JPanel bs = new JPanel(new GridLayout(1, 2, 8, 0));
        bs.setOpaque(false);
        bs.add(btnBuscar);
        bs.add(btnTodos);
        busqueda.add(txtBuscar, BorderLayout.CENTER);
        busqueda.add(bs, BorderLayout.EAST);
        arriba.add(busqueda, BorderLayout.SOUTH);
        card.add(arriba, BorderLayout.NORTH);
        card.add(Estilo.scroll(tabla), BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> refrescarTabla());
        txtBuscar.addActionListener(e -> refrescarTabla());
        btnTodos.addActionListener(e -> {
            txtBuscar.setText("");
            refrescarTabla();
        });
        return card;
    }

    private void actualizarCamposDependientes() {
        boolean conyuge = "Casado".equals(cboEstadoCivil.getSelectedItem())
                || "Conviviente".equals(cboEstadoCivil.getSelectedItem());
        txtConyugeDni.setEnabled(conyuge);
        txtConyugeNombres.setEnabled(conyuge);
        txtConyugeApellidos.setEnabled(conyuge);
        boolean credito = !ClienteContado.MODALIDAD.equals(cboModalidad.getSelectedItem());
        txtEntidad.setEnabled(credito);
    }

    // Crea el objeto de la subclase que corresponde a la modalidad elegida.
    private Cliente construirCliente() throws ValidacionException {
        String dni = txtDni.getText().trim();
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String estadoCivil = (String) cboEstadoCivil.getSelectedItem();
        Conyuge conyuge = null;
        if (txtConyugeDni.isEnabled()) {
            conyuge = new Conyuge(txtConyugeDni.getText().trim(), txtConyugeNombres.getText().trim(),
                    txtConyugeApellidos.getText().trim());
        }
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        double ingreso = Formato.leerMonto(txtIngreso.getText(), "Ingreso mensual familiar");
        String entidad = txtEntidad.getText().trim();
        String modalidad = (String) cboModalidad.getSelectedItem();

        Cliente cliente;
        if (ClienteCreditoHipotecario.MODALIDAD.equals(modalidad)) {
            cliente = new ClienteCreditoHipotecario(dni, nombres, apellidos, estadoCivil, conyuge, telefono,
                    correo, ingreso, entidad);
        } else if (ClienteMivivienda.MODALIDAD.equals(modalidad)) {
            cliente = new ClienteMivivienda(dni, nombres, apellidos, estadoCivil, conyuge, telefono, correo,
                    ingreso, entidad);
        } else {
            cliente = new ClienteContado(dni, nombres, apellidos, estadoCivil, conyuge, telefono, correo, ingreso);
        }
        cliente.validar();
        return cliente;
    }

    private void registrar() {
        try {
            Cliente c = construirCliente();
            gestion.registrarCliente(c);
            exito("Cliente " + c.getNombreCompleto() + " registrado (" + c.getModalidad() + ").");
            limpiar();
            refrescarTabla();
        } catch (ValidacionException ex) {
            error(ex.getMessage());
        }
    }

    private void modificar() {
        if (dniSeleccionado == null) {
            error("Seleccione un cliente de la tabla para modificar.");
            return;
        }
        try {
            Cliente c = construirCliente();
            gestion.modificarCliente(dniSeleccionado, c);
            exito("Cliente actualizado correctamente.");
            limpiar();
            refrescarTabla();
        } catch (ValidacionException ex) {
            error(ex.getMessage());
        }
    }

    private void eliminar() {
        if (dniSeleccionado == null) {
            error("Seleccione un cliente de la tabla para eliminar.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Eliminar al cliente con DNI " + dniSeleccionado + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gestion.eliminarCliente(dniSeleccionado);
            exito("Cliente eliminado.");
            limpiar();
            refrescarTabla();
        } catch (ValidacionException ex) {
            error(ex.getMessage());
        }
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= filasMostradas.length) {
            return;
        }
        Cliente c = filasMostradas[fila];
        dniSeleccionado = c.getDni();
        txtDni.setText(c.getDni());
        txtNombres.setText(c.getNombres());
        txtApellidos.setText(c.getApellidos());
        cboEstadoCivil.setSelectedItem(c.getEstadoCivil());
        Conyuge cy = c.getConyuge();
        txtConyugeDni.setText(cy == null ? "" : cy.getDni());
        txtConyugeNombres.setText(cy == null ? "" : cy.getNombres());
        txtConyugeApellidos.setText(cy == null ? "" : cy.getApellidos());
        txtTelefono.setText(c.getTelefono());
        txtCorreo.setText(c.getCorreo());
        txtIngreso.setText(String.valueOf(c.getIngresoMensualFamiliar()));
        cboModalidad.setSelectedItem(c.getModalidad());
        txtEntidad.setText(c instanceof ClienteCredito ? ((ClienteCredito) c).getEntidadFinanciera() : "");
        lblEstado.setText("Editando a " + c.getNombreCompleto());
    }

    private void limpiar() {
        dniSeleccionado = null;
        JTextField[] campos = {txtDni, txtNombres, txtApellidos, txtConyugeDni, txtConyugeNombres,
            txtConyugeApellidos, txtTelefono, txtCorreo, txtIngreso, txtEntidad};
        for (JTextField t : campos) {
            t.setText("");
        }
        cboEstadoCivil.setSelectedIndex(0);
        cboModalidad.setSelectedIndex(0);
        tabla.clearSelection();
    }

    private void refrescarTabla() {
        filasMostradas = gestion.buscarClientes(txtBuscar.getText());
        modelo.setRowCount(0);
        for (Cliente c : filasMostradas) {
            modelo.addRow(new Object[]{c.getDni(), c.getNombreCompleto(), c.getEstadoCivil(), c.getTelefono(),
                Formato.moneda(c.getIngresoMensualFamiliar()), c.getModalidad(), c.describirCondicion()});
        }
        lblContador.setText(filasMostradas.length + " clientes encontrados");
    }

    private void exito(String msg) {
        lblEstado.setForeground(Estilo.VERDE_TEXTO);
        lblEstado.setText(msg);
        JOptionPane.showMessageDialog(this, msg, "Operacion exitosa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        lblEstado.setForeground(Estilo.ROJO_TEXTO);
        lblEstado.setText("Revise los datos.");
        JOptionPane.showMessageDialog(this, msg, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }
}
