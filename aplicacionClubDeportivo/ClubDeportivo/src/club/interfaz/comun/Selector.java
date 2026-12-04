package club.interfaz.comun;

import java.awt.Component;
import java.util.List;
import java.util.function.Function;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;

/**
 * Lista desplegable de objetos del modelo que muestra cada uno con una etiqueta legible. Evita que el usuario
 * escriba nombres a mano: solo puede elegir opciones válidas.
 */
public class Selector<T> extends JComboBox<T> {
    private static final long serialVersionUID = 1L;
    private final String nombre;

    public Selector(String nombre, Function<T, String> etiqueta) {
        this.nombre = nombre;
        setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @SuppressWarnings("unchecked")
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean foco) {
                String texto = value == null ? "(seleccione)" : etiqueta.apply((T) value);
                return super.getListCellRendererComponent(list, texto, index, sel, foco);
            }
        });
    }

    /** Reemplaza las opciones conservando la selección si sigue disponible. */
    public void setOpciones(List<? extends T> opciones) {
        Object anterior = getSelectedItem();
        DefaultComboBoxModel<T> modelo = new DefaultComboBoxModel<>();
        for (T x : opciones) modelo.addElement(x);
        setModel(modelo);
        if (anterior != null && opciones.contains(anterior)) setSelectedItem(anterior);
        else if (!opciones.isEmpty()) setSelectedIndex(0);
    }

    /** Opción elegida; si no hay, informa al usuario qué falta. */
    @SuppressWarnings("unchecked")
    public T getSeleccion() {
        Object x = getSelectedItem();
        if (x == null) throw new IllegalArgumentException("Seleccione " + nombre + ".");
        return (T) x;
    }

    @SuppressWarnings("unchecked")
    public T getSeleccionOpcional() { return (T) getSelectedItem(); }
}
