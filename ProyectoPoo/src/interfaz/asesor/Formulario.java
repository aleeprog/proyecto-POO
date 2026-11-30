package interfaz.asesor;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JPanel;
import javax.swing.Scrollable;

// Panel vertical de formulario: etiqueta arriba, campo abajo.
public class Formulario extends JPanel implements Scrollable {

    private final GridBagConstraints g = new GridBagConstraints();

    public Formulario() {
        super(new GridBagLayout());
        setBackground(Estilo.PANEL);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
    }

    public void agregarTitulo(String titulo, String descripcion) {
        agregar(Estilo.subtitulo(titulo), 2);
        agregar(Estilo.texto(descripcion), 14);
    }

    public void agregarCampo(String etiqueta, Component campo) {
        agregar(Estilo.etiqueta(etiqueta), 5);
        agregar(campo, 11);
    }

    public void agregar(Component c, int espacioDebajo) {
        g.insets = new Insets(0, 0, espacioDebajo, 0);
        // GridBagLayout usa el tamano minimo si el panel es angosto: conservar la altura.
        c.setMinimumSize(new Dimension(0, c.getPreferredSize().height));
        add(c, g);
        g.gridy++;
    }

    // Dentro de un JScrollPane: ajusta el ancho al panel y solo hace scroll vertical.
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
        return visible.height - 32;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }

    // Empuja todo hacia arriba. Llamar al final.
    public void cerrar() {
        g.weighty = 1;
        add(Box.createVerticalGlue(), g);
        g.gridy++;
    }
}
