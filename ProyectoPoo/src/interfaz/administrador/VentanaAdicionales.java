package interfaz.administrador;

import gestion.adicionales.GestionAdicionales;
import gestion.empleados.SesionEmpleado;
import gestion.obra.GestionOperativa;
import interfaz.asesor.Estilo;
import interfaz.asesor.Formulario;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import modelo.adicionales.Adicional;
import modelo.adicionales.PaquetePromocional;
import modelo.proyectos.Proyecto;
import modelo.ventas.ValidacionException;
import util.Formato;

// RF04 - Registrar, modificar y eliminar adicionales y paquetes promocionales.
public class VentanaAdicionales extends JFrame {

    private final SesionEmpleado sesion;
    private final GestionAdicionales gestion = GestionOperativa.getGestionAdicionales();

    // ---- pestana de adicionales
    private final JComboBox<Proyecto> cboProyectoAd = Estilo.combo();
    private final JTextField txtCodigoAd = Estilo.campo();
    private final JTextField txtNombreAd = Estilo.campo();
    private final JComboBox<String> cboCategoria = Estilo.combo();
    private final JTextField txtPrecioAd = Estilo.campo();
    private final JTextField txtCantidadAd = Estilo.campo();
    private final JTextField txtBuscarAd = Estilo.campo();
    private final JLabel lblEstadoAd = Estilo.texto("Listo para gestionar adicionales.");
    private final JLabel lblContadorAd = Estilo.texto("");
    private final DefaultTableModel modeloAd = Estilo.modeloTabla(
            "Proyecto", "Codigo", "Nombre", "Categoria", "Precio", "Disponibles", "Vendidos");
    private final JTable tablaAd = Estilo.tabla(modeloAd);
    private Adicional[] filasAd = new Adicional[0];
    private Adicional adicionalSeleccionado;

    // ---- pestana de paquetes
    private final JComboBox<Proyecto> cboProyectoPq = Estilo.combo();
    private final JTextField txtCodigoPq = Estilo.campo();
    private final JTextField txtNombrePq = Estilo.campo();
    private final JTextField txtPrecioPq = Estilo.campo();
    private final JComboBox<Adicional> cboAdicionalPq = Estilo.combo();
    private final JSpinner spnCantidadPq = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final DefaultListModel<String> modeloItems = new DefaultListModel<String>();
    private final JList<String> lstItems = new JList<String>(modeloItems);
    private final JLabel lblResumenPq = Estilo.label("", Estilo.ETIQUETA, Estilo.ACENTO);
    private final JLabel lblEstadoPq = Estilo.texto("Listo para gestionar paquetes.");
    private final JLabel lblContadorPq = Estilo.texto("");
    private final DefaultTableModel modeloPq = Estilo.modeloTabla(
            "Proyecto", "Codigo", "Nombre", "Incluye", "Precio regular", "Precio promocional", "Disponibles");
    private final JTable tablaPq = Estilo.tabla(modeloPq);
    private PaquetePromocional[] filasPq = new PaquetePromocional[0];
    // Contenido del paquete que se esta armando (arreglos paralelos).
    private final Adicional[] itemsPq = new Adicional[PaquetePromocional.MAX_ITEMS];
    private final int[] cantidadesPq = new int[PaquetePromocional.MAX_ITEMS];
    private int nItemsPq;
    private PaquetePromocional paqueteSeleccionado;
    private boolean cargando;

    public VentanaAdicionales(SesionEmpleado sesion) {
        super("Adicionales y paquetes | Sistema inmobiliario");

        // Solo el Administrador gestiona adicionales (RF09)
        if (sesion == null || !sesion.puedeGestionarAdicionales()) {
            throw new IllegalStateException("Acceso denegado a la gestion de adicionales.");
        }
        this.sesion = sesion;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1320, 800);
        setLocationRelativeTo(null);

        JPanel raiz = Estilo.raiz();
        raiz.add(Estilo.encabezado("Adicionales y paquetes promocionales",
                "Estacionamientos, depositos, equipamiento y paquetes con precio promocional por proyecto.",
                "RF04"), BorderLayout.NORTH);
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.ETIQUETA);
        pestanas.setBackground(Estilo.PANEL);
        pestanas.setForeground(Estilo.TEXTO);
        pestanas.addTab("Adicionales", crearPestanaAdicionales());
        pestanas.addTab("Paquetes promocionales", crearPestanaPaquetes());
        raiz.add(pestanas, BorderLayout.CENTER);
        setContentPane(raiz);

        tablaAd.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarAdicional();
            }
        });
        tablaPq.getColumnModel().getColumn(3).setPreferredWidth(260);
        tablaPq.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarPaquete();
            }
        });
        cboProyectoAd.addActionListener(e -> {
            if (!cargando) {
                refrescarAdicionales();
            }
        });
        cboProyectoPq.addActionListener(e -> {
            if (!cargando) {
                limpiarItems();
                recargarAdicionalesDelPaquete();
                refrescarPaquetes();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                refrescarAdicionales();
                refrescarPaquetes();
            }
        });
        cargarProyectos();
        refrescarAdicionales();
        refrescarPaquetes();
    }

    // ================================================================== adicionales

    private JPanel crearPestanaAdicionales() {
        for (String c : Adicional.CATEGORIAS) {
            cboCategoria.addItem(c);
        }
        Formulario f = new Formulario();
        f.agregarTitulo("Datos del adicional", "El codigo es unico dentro de cada proyecto.");
        f.agregarCampo("Proyecto", cboProyectoAd);
        f.agregarCampo("Codigo", txtCodigoAd);
        f.agregarCampo("Nombre", txtNombreAd);
        f.agregarCampo("Categoria", cboCategoria);
        f.agregarCampo("Precio (S/)", txtPrecioAd);
        f.agregarCampo("Cantidad disponible en el proyecto", txtCantidadAd);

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
        f.agregar(lblEstadoAd, 0);
        f.cerrar();

        btnRegistrar.addActionListener(e -> registrarAdicional());
        btnModificar.addActionListener(e -> modificarAdicional());
        btnEliminar.addActionListener(e -> eliminarAdicional());
        btnLimpiar.addActionListener(e -> limpiarAdicional());

        JScrollPane sp = Estilo.scroll(f);
        sp.getViewport().setBackground(Estilo.PANEL);
        sp.setPreferredSize(new Dimension(380, 600));

        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Estilo.FONDO);
        panel.add(sp, BorderLayout.WEST);
        panel.add(crearTarjetaTabla("Adicionales registrados", lblContadorAd, txtBuscarAd, tablaAd,
                () -> refrescarAdicionales()), BorderLayout.CENTER);
        return panel;
    }

    private void registrarAdicional() {
        try {
            Adicional a = new Adicional(txtCodigoAd.getText(), txtNombreAd.getText(), proyectoAd(),
                    (String) cboCategoria.getSelectedItem(), Formato.leerMonto(txtPrecioAd.getText(), "Precio"),
                    leerEntero(txtCantidadAd.getText(), "Cantidad disponible"));
            gestion.registrarAdicional(a);
            exito(lblEstadoAd, "Adicional '" + a.getNombre() + "' registrado en el proyecto " + a.getCodigoProyecto()
                    + ".");
            limpiarAdicional();
            refrescarAdicionales();
            recargarAdicionalesDelPaquete();
        } catch (ValidacionException ex) {
            error(lblEstadoAd, ex.getMessage());
        }
    }

    private void modificarAdicional() {
        if (adicionalSeleccionado == null) {
            error(lblEstadoAd, "Seleccione un adicional de la tabla para modificar.");
            return;
        }
        try {
            gestion.modificarAdicional(adicionalSeleccionado.getCodigoProyecto(), adicionalSeleccionado.getCodigo(),
                    txtNombreAd.getText(), (String) cboCategoria.getSelectedItem(),
                    Formato.leerMonto(txtPrecioAd.getText(), "Precio"),
                    leerEntero(txtCantidadAd.getText(), "Cantidad disponible"));
            exito(lblEstadoAd, "Adicional actualizado. El codigo y el proyecto no se modifican.");
            limpiarAdicional();
            refrescarAdicionales();
            refrescarPaquetes();
        } catch (ValidacionException ex) {
            error(lblEstadoAd, ex.getMessage());
        }
    }

    private void eliminarAdicional() {
        if (adicionalSeleccionado == null) {
            error(lblEstadoAd, "Seleccione un adicional de la tabla para eliminar.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Eliminar el adicional '" + adicionalSeleccionado.getNombre()
                + "'?", "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gestion.eliminarAdicional(adicionalSeleccionado.getCodigoProyecto(), adicionalSeleccionado.getCodigo());
            exito(lblEstadoAd, "Adicional eliminado.");
            limpiarAdicional();
            refrescarAdicionales();
            recargarAdicionalesDelPaquete();
        } catch (ValidacionException ex) {
            error(lblEstadoAd, ex.getMessage());
        }
    }

    private void cargarAdicional() {
        int fila = tablaAd.getSelectedRow();
        if (fila < 0 || fila >= filasAd.length) {
            return;
        }
        Adicional a = filasAd[fila];
        adicionalSeleccionado = a;
        seleccionarProyecto(cboProyectoAd, a.getCodigoProyecto());
        txtCodigoAd.setText(a.getCodigo());
        txtNombreAd.setText(a.getNombre());
        cboCategoria.setSelectedItem(a.getCategoria());
        txtPrecioAd.setText(String.valueOf(a.getPrecio()));
        txtCantidadAd.setText(String.valueOf(a.getCantidadDisponible()));
        txtCodigoAd.setEnabled(false);
        cboProyectoAd.setEnabled(false);
        lblEstadoAd.setForeground(Estilo.TEXTO_SUAVE);
        lblEstadoAd.setText("Editando " + a.getCodigo() + " - " + a.getNombre());
    }

    private void limpiarAdicional() {
        adicionalSeleccionado = null;
        txtCodigoAd.setText("");
        txtNombreAd.setText("");
        txtPrecioAd.setText("");
        txtCantidadAd.setText("");
        cboCategoria.setSelectedIndex(0);
        txtCodigoAd.setEnabled(true);
        cboProyectoAd.setEnabled(true);
        tablaAd.clearSelection();
    }

    private void refrescarAdicionales() {
        filasAd = gestion.listarAdicionales(proyectoAd(), txtBuscarAd.getText());
        modeloAd.setRowCount(0);
        for (Adicional a : filasAd) {
            modeloAd.addRow(new Object[]{a.getCodigoProyecto(), a.getCodigo(), a.getNombre(), a.getCategoria(),
                Formato.moneda(a.getPrecio()), a.getCantidadDisponible(), a.getCantidadVendida()});
        }
        lblContadorAd.setText(filasAd.length + " adicionales en el proyecto " + proyectoAd());
    }

    // ================================================================== paquetes

    private JPanel crearPestanaPaquetes() {
        Estilo.estilizarCampo(((JSpinner.DefaultEditor) spnCantidadPq.getEditor()).getTextField());
        spnCantidadPq.setBorder(null);
        lstItems.setBackground(Estilo.CAMPO);
        lstItems.setForeground(Estilo.TEXTO);
        lstItems.setFont(Estilo.PEQUENA);
        lstItems.setSelectionBackground(Estilo.SECUNDARIO);
        lstItems.setVisibleRowCount(5);

        Formulario f = new Formulario();
        f.agregarTitulo("Datos del paquete", "El precio promocional es cerrado: no se recalcula.");
        f.agregarCampo("Proyecto", cboProyectoPq);
        f.agregarCampo("Codigo", txtCodigoPq);
        f.agregarCampo("Nombre (ej. Pack Full Equipado)", txtNombrePq);
        f.agregarCampo("Precio promocional (S/)", txtPrecioPq);

        cboAdicionalPq.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean sel, boolean foco) {
                super.getListCellRendererComponent(list, value, index, sel, foco);
                if (value == null) {
                    setText("(el proyecto no tiene adicionales)");
                } else {
                    Adicional a = (Adicional) value;
                    setText(a.getCodigo() + " - " + a.getNombre() + "  " + Formato.moneda(a.getPrecio())
                            + "  (stock " + a.getCantidadDisponible() + ")");
                }
                return this;
            }
        });
        f.agregarCampo("Adicional del proyecto", cboAdicionalPq);
        JPanel agregar = new JPanel(new BorderLayout(8, 0));
        agregar.setOpaque(false);
        spnCantidadPq.setPreferredSize(new Dimension(80, 34));
        JButton btnAgregarItem = Estilo.boton("Agregar al paquete", Estilo.SECUNDARIO);
        agregar.add(spnCantidadPq, BorderLayout.WEST);
        agregar.add(btnAgregarItem, BorderLayout.CENTER);
        f.agregarCampo("Cantidad", agregar);

        JScrollPane spItems = Estilo.scroll(lstItems);
        spItems.setPreferredSize(new Dimension(100, 110));
        f.agregarCampo("Adicionales incluidos", spItems);
        JButton btnQuitarItem = Estilo.boton("Quitar seleccionado", Estilo.NEUTRO);
        f.agregar(btnQuitarItem, 8);
        f.agregar(lblResumenPq, 12);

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
        f.agregar(lblEstadoPq, 0);
        f.cerrar();

        btnAgregarItem.addActionListener(e -> agregarItem());
        btnQuitarItem.addActionListener(e -> quitarItem());
        btnRegistrar.addActionListener(e -> registrarPaquete());
        btnModificar.addActionListener(e -> modificarPaquete());
        btnEliminar.addActionListener(e -> eliminarPaquete());
        btnLimpiar.addActionListener(e -> limpiarPaquete());
        txtPrecioPq.addCaretListener(e -> actualizarResumen());

        JScrollPane sp = Estilo.scroll(f);
        sp.getViewport().setBackground(Estilo.PANEL);
        sp.setPreferredSize(new Dimension(420, 600));

        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Estilo.FONDO);
        panel.add(sp, BorderLayout.WEST);
        panel.add(crearTarjetaTabla("Paquetes registrados", lblContadorPq, Estilo.campo(), tablaPq,
                () -> refrescarPaquetes()), BorderLayout.CENTER);
        return panel;
    }

    private void agregarItem() {
        Adicional a = (Adicional) cboAdicionalPq.getSelectedItem();
        if (a == null) {
            error(lblEstadoPq, "El proyecto no tiene adicionales. Registre primero los adicionales.");
            return;
        }
        int cantidad = (Integer) spnCantidadPq.getValue();
        for (int i = 0; i < nItemsPq; i++) {
            if (itemsPq[i] == a) {
                cantidadesPq[i] += cantidad;
                mostrarItems();
                return;
            }
        }
        if (nItemsPq >= PaquetePromocional.MAX_ITEMS) {
            error(lblEstadoPq, "Un paquete puede tener como maximo " + PaquetePromocional.MAX_ITEMS + " adicionales.");
            return;
        }
        itemsPq[nItemsPq] = a;
        cantidadesPq[nItemsPq] = cantidad;
        nItemsPq++;
        mostrarItems();
    }

    private void quitarItem() {
        int pos = lstItems.getSelectedIndex();
        if (pos < 0) {
            error(lblEstadoPq, "Seleccione un adicional de la lista para quitarlo.");
            return;
        }
        for (int i = pos; i < nItemsPq - 1; i++) {
            itemsPq[i] = itemsPq[i + 1];
            cantidadesPq[i] = cantidadesPq[i + 1];
        }
        nItemsPq--;
        itemsPq[nItemsPq] = null;
        mostrarItems();
    }

    private void mostrarItems() {
        modeloItems.clear();
        for (int i = 0; i < nItemsPq; i++) {
            modeloItems.addElement(cantidadesPq[i] + " x " + itemsPq[i].getNombre() + "  ("
                    + Formato.moneda(itemsPq[i].getPrecio() * cantidadesPq[i]) + ")");
        }
        actualizarResumen();
    }

    private void actualizarResumen() {
        double regular = 0;
        for (int i = 0; i < nItemsPq; i++) {
            regular += itemsPq[i].getPrecio() * cantidadesPq[i];
        }
        String texto = "Precio regular: " + Formato.moneda(regular);
        try {
            double promo = Double.parseDouble(txtPrecioPq.getText().trim().replace(",", ""));
            texto += "   |   Ahorro: " + Formato.moneda(regular - promo);
        } catch (NumberFormatException ex) {
            // Aun no se ingreso el precio promocional.
        }
        lblResumenPq.setText(texto);
    }

    // Arma un paquete con los datos del formulario.
    private PaquetePromocional construirPaquete() throws ValidacionException {
        PaquetePromocional p = new PaquetePromocional(txtCodigoPq.getText(), txtNombrePq.getText(), proyectoPq(),
                Formato.leerMonto(txtPrecioPq.getText(), "Precio promocional"));
        for (int i = 0; i < nItemsPq; i++) {
            p.agregarAdicional(itemsPq[i], cantidadesPq[i]);
        }
        p.validar();
        return p;
    }

    private void registrarPaquete() {
        try {
            PaquetePromocional p = construirPaquete();
            gestion.registrarPaquete(p);
            exito(lblEstadoPq, "Paquete '" + p.getNombre() + "' registrado a " + Formato.moneda(p.getPrecio())
                    + " (ahorro de " + Formato.moneda(p.getAhorro()) + ").");
            limpiarPaquete();
            refrescarPaquetes();
        } catch (ValidacionException ex) {
            error(lblEstadoPq, ex.getMessage());
        }
    }

    private void modificarPaquete() {
        if (paqueteSeleccionado == null) {
            error(lblEstadoPq, "Seleccione un paquete de la tabla para modificar.");
            return;
        }
        try {
            gestion.modificarPaquete(construirPaquete());
            exito(lblEstadoPq, "Paquete actualizado.");
            limpiarPaquete();
            refrescarPaquetes();
        } catch (ValidacionException ex) {
            error(lblEstadoPq, ex.getMessage());
        }
    }

    private void eliminarPaquete() {
        if (paqueteSeleccionado == null) {
            error(lblEstadoPq, "Seleccione un paquete de la tabla para eliminar.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Eliminar el paquete '" + paqueteSeleccionado.getNombre()
                + "'?", "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gestion.eliminarPaquete(paqueteSeleccionado.getCodigoProyecto(), paqueteSeleccionado.getCodigo());
            exito(lblEstadoPq, "Paquete eliminado.");
            limpiarPaquete();
            refrescarPaquetes();
        } catch (ValidacionException ex) {
            error(lblEstadoPq, ex.getMessage());
        }
    }

    private void cargarPaquete() {
        int fila = tablaPq.getSelectedRow();
        if (fila < 0 || fila >= filasPq.length) {
            return;
        }
        PaquetePromocional p = filasPq[fila];
        paqueteSeleccionado = p;
        txtCodigoPq.setText(p.getCodigo());
        txtNombrePq.setText(p.getNombre());
        txtPrecioPq.setText(String.valueOf(p.getPrecio()));
        nItemsPq = 0;
        for (int i = 0; i < p.getCantidadItems(); i++) {
            itemsPq[nItemsPq] = p.getAdicional(i);
            cantidadesPq[nItemsPq] = p.getCantidad(i);
            nItemsPq++;
        }
        mostrarItems();
        txtCodigoPq.setEnabled(false);
        cboProyectoPq.setEnabled(false);
        lblEstadoPq.setForeground(Estilo.TEXTO_SUAVE);
        lblEstadoPq.setText("Editando " + p.getCodigo() + " - " + p.getNombre());
    }

    private void limpiarPaquete() {
        paqueteSeleccionado = null;
        txtCodigoPq.setText("");
        txtNombrePq.setText("");
        txtPrecioPq.setText("");
        limpiarItems();
        txtCodigoPq.setEnabled(true);
        cboProyectoPq.setEnabled(true);
        tablaPq.clearSelection();
    }

    private void limpiarItems() {
        for (int i = 0; i < PaquetePromocional.MAX_ITEMS; i++) {
            itemsPq[i] = null;
        }
        nItemsPq = 0;
        mostrarItems();
    }

    private void recargarAdicionalesDelPaquete() {
        cboAdicionalPq.removeAllItems();
        for (Adicional a : gestion.listarAdicionales(proyectoPq(), "")) {
            cboAdicionalPq.addItem(a);
        }
    }

    private void refrescarPaquetes() {
        filasPq = gestion.listarPaquetes(proyectoPq(), "");
        modeloPq.setRowCount(0);
        for (PaquetePromocional p : filasPq) {
            modeloPq.addRow(new Object[]{p.getCodigoProyecto(), p.getCodigo(), p.getNombre(), p.getDetalle(),
                Formato.moneda(p.getPrecioRegular()), Formato.moneda(p.getPrecio()), p.getCantidadDisponible()});
        }
        lblContadorPq.setText(filasPq.length + " paquetes en el proyecto " + proyectoPq());
    }

    // ================================================================== apoyo

    private JPanel crearTarjetaTabla(String titulo, JLabel contador, JTextField buscar, JTable tabla,
            Runnable refrescar) {
        JPanel card = Estilo.tarjeta();
        JPanel arriba = new JPanel(new BorderLayout(8, 8));
        arriba.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(2, 1));
        titulos.setOpaque(false);
        titulos.add(Estilo.subtitulo(titulo));
        titulos.add(contador);
        arriba.add(titulos, BorderLayout.NORTH);
        if (buscar == txtBuscarAd) {
            JPanel busqueda = new JPanel(new BorderLayout(8, 0));
            busqueda.setOpaque(false);
            JButton btnBuscar = Estilo.boton("Buscar", Estilo.PRIMARIO);
            btnBuscar.setPreferredSize(new Dimension(90, 36));
            busqueda.add(buscar, BorderLayout.CENTER);
            busqueda.add(btnBuscar, BorderLayout.EAST);
            arriba.add(busqueda, BorderLayout.SOUTH);
            btnBuscar.addActionListener(e -> refrescar.run());
            buscar.addActionListener(e -> refrescar.run());
        }
        card.add(arriba, BorderLayout.NORTH);
        card.add(Estilo.scroll(tabla), BorderLayout.CENTER);
        return card;
    }

    private void cargarProyectos() {
        cargando = true;
        cboProyectoAd.removeAllItems();
        cboProyectoPq.removeAllItems();
        for (Proyecto p : sesion.listarProyectos()) {
            cboProyectoAd.addItem(p);
            cboProyectoPq.addItem(p);
        }
        cargando = false;
        recargarAdicionalesDelPaquete();
    }

    private void seleccionarProyecto(JComboBox<Proyecto> combo, String codigo) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getCodigo().equalsIgnoreCase(codigo)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private String proyectoAd() {
        Proyecto p = (Proyecto) cboProyectoAd.getSelectedItem();
        return p == null ? "" : p.getCodigo();
    }

    private String proyectoPq() {
        Proyecto p = (Proyecto) cboProyectoPq.getSelectedItem();
        return p == null ? "" : p.getCodigo();
    }

    private int leerEntero(String texto, String campo) throws ValidacionException {
        double valor = Formato.leerMonto(texto, campo);
        if (valor != Math.floor(valor)) {
            throw new ValidacionException("El campo '" + campo + "' debe ser un numero entero.");
        }
        return (int) valor;
    }

    private void exito(JLabel estado, String msg) {
        estado.setForeground(Estilo.VERDE_TEXTO);
        estado.setText(msg);
        JOptionPane.showMessageDialog(this, msg, "Operacion exitosa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(JLabel estado, String msg) {
        estado.setForeground(Estilo.ROJO_TEXTO);
        estado.setText("Revise los datos.");
        JOptionPane.showMessageDialog(this, msg, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }
}
