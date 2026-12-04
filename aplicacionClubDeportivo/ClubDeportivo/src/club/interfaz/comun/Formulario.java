package club.interfaz.comun;

import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Panel de formulario: una fila por campo (etiqueta a la izquierda, campo a la derecha) y botones al final. */
public class Formulario extends JPanel {
    private static final long serialVersionUID = 1L;
    private int fila = 0;
    /** Relleno al final que empuja las filas hacia arriba cuando el formulario tiene más alto del necesario. */
    private final JPanel relleno = new JPanel();

    public Formulario() {
        super(new GridBagLayout());
        setOpaque(false);
        relleno.setOpaque(false);
    }

    private void moverRelleno() {
        remove(relleno);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = fila + 1; c.gridwidth = 2; c.weighty = 1; c.fill = GridBagConstraints.VERTICAL;
        add(relleno, c);
    }

    public Formulario campo(String etiqueta, JComponent componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = fila; c.anchor = GridBagConstraints.LINE_END; c.insets = new Insets(4, 4, 4, 8);
        JLabel l = new JLabel(etiqueta);
        l.setFont(Estilo.NORMAL);
        add(l, c);
        c = new GridBagConstraints();
        c.gridx = 1; c.gridy = fila++; c.anchor = GridBagConstraints.LINE_START; c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1; c.insets = new Insets(4, 0, 4, 4);
        add(componente, c);
        moverRelleno();
        return this;
    }

    /** Fila que ocupa todo el ancho (ayudas, botones o tablas pequeñas). */
    public Formulario completo(JComponent componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = fila++; c.gridwidth = 2; c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.insets = new Insets(6, 4, 4, 4);
        add(componente, c);
        moverRelleno();
        return this;
    }

    public Formulario botones(JComponent... botones) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        for (JComponent b : botones) p.add(b);
        return completo(p);
    }
}
