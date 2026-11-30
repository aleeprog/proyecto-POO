package interfaz.asesor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// Colores, fuentes y componentes con el tema oscuro del sistema.
public final class Estilo {

    public static final Color FONDO = new Color(11, 17, 28);
    public static final Color PANEL = new Color(23, 32, 48);
    public static final Color CAMPO = new Color(15, 25, 40);
    public static final Color BORDE = new Color(44, 58, 80);
    public static final Color TEXTO = new Color(230, 237, 243);
    public static final Color TEXTO_SUAVE = new Color(148, 163, 184);
    public static final Color ACENTO = new Color(96, 165, 250);
    public static final Color PRIMARIO = new Color(59, 130, 246);
    public static final Color SECUNDARIO = new Color(44, 90, 138);
    public static final Color PELIGRO = new Color(163, 59, 74);
    public static final Color NEUTRO = new Color(63, 75, 94);
    public static final Color EXITO = new Color(22, 128, 90);
    public static final Color VERDE_TEXTO = new Color(74, 222, 128);
    public static final Color ROJO_TEXTO = new Color(248, 113, 113);
    public static final Color AMBAR_TEXTO = new Color(251, 191, 36);

    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font SUBTITULO = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font ETIQUETA = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font MONO = new Font("Consolas", Font.PLAIN, 13);

    private Estilo() {
    }

    // Ajustes globales para dialogos y combos (solo para la demo del modulo).
    public static void aplicarTemaGlobal() {
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("ComboBox.background", CAMPO);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.selectionBackground", SECUNDARIO);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.buttonBackground", NEUTRO);
        UIManager.put("ScrollBar.background", PANEL);
        UIManager.put("TabbedPane.selected", SECUNDARIO);
        UIManager.put("TabbedPane.contentAreaColor", PANEL);
        UIManager.put("Button.select", SECUNDARIO);
    }

    public static JLabel titulo(String texto) {
        return label(texto, TITULO, TEXTO);
    }

    public static JLabel subtitulo(String texto) {
        return label(texto, SUBTITULO, TEXTO);
    }

    public static JLabel etiqueta(String texto) {
        return label(texto, ETIQUETA, TEXTO_SUAVE);
    }

    public static JLabel texto(String texto) {
        return label(texto, PEQUENA, TEXTO_SUAVE);
    }

    public static JLabel label(String texto, Font fuente, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente);
        l.setForeground(color);
        return l;
    }

    public static JTextField campo() {
        JTextField t = new JTextField();
        estilizarCampo(t);
        return t;
    }

    public static void estilizarCampo(JComponent t) {
        t.setBackground(CAMPO);
        t.setForeground(TEXTO);
        t.setFont(NORMAL);
        t.setPreferredSize(new Dimension(60, 34));
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        if (t instanceof JTextField) {
            ((JTextField) t).setCaretColor(TEXTO);
        }
    }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> c = new JComboBox<T>();
        c.setBackground(CAMPO);
        c.setForeground(TEXTO);
        c.setFont(NORMAL);
        c.setPreferredSize(new Dimension(200, 34));
        return c;
    }

    public static JButton boton(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(ETIQUETA);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(150, 36));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextArea areaTexto() {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setBackground(CAMPO);
        a.setForeground(TEXTO);
        a.setFont(MONO);
        a.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return a;
    }

    public static DefaultTableModel modeloTabla(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    public static JTable tabla(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setBackground(CAMPO);
        t.setForeground(TEXTO);
        t.setGridColor(BORDE);
        t.setRowHeight(28);
        t.setFont(PEQUENA);
        t.setSelectionBackground(SECUNDARIO);
        t.setSelectionForeground(Color.WHITE);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(100, 34));
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                    boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(table, value, sel, foco, fila, col);
                setBackground(PANEL);
                setForeground(TEXTO);
                setFont(ETIQUETA);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createMatteBorder(1, 0, 1, 1, BORDE));
                return this;
            }
        });
        return t;
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.getViewport().setBackground(CAMPO);
        sp.setBorder(BorderFactory.createLineBorder(BORDE));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static JPanel tarjeta() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        return p;
    }

    // Encabezado de ventana: titulo, descripcion y codigo de requerimiento a la derecha.
    public static JPanel encabezado(String titulo, String descripcion, String requerimiento) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(FONDO);
        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setBackground(FONDO);
        textos.add(titulo(titulo));
        textos.add(texto(descripcion));
        p.add(textos, BorderLayout.WEST);
        p.add(label(requerimiento, ETIQUETA, ACENTO), BorderLayout.EAST);
        return p;
    }

    public static JPanel raiz() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        return p;
    }
}
