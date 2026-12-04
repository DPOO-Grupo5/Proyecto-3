package club.interfaz.comun;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

/**
 * Modelo de tabla de solo lectura construido a partir de una lista de objetos del dominio y una función por
 * columna. La tabla muestra; los objetos siguen siendo los del modelo, así que la fila elegida se puede pasar
 * directamente a la lógica.
 */
public class ModeloTabla<T> extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private final List<String> columnas = new ArrayList<>();
    private final List<Function<T, Object>> valores = new ArrayList<>();
    private List<T> filas = new ArrayList<>();

    public ModeloTabla<T> columna(String nombre, Function<T, Object> valor) {
        columnas.add(nombre);
        valores.add(valor);
        return this;
    }

    public void setFilas(List<? extends T> nuevas) {
        filas = new ArrayList<>(nuevas);
        fireTableDataChanged();
    }

    public List<T> getFilas() { return filas; }

    public T getFila(int i) { return filas.get(i); }

    @Override public int getRowCount() { return filas.size(); }
    @Override public int getColumnCount() { return columnas.size(); }
    @Override public String getColumnName(int c) { return columnas.get(c); }
    @Override public Object getValueAt(int r, int c) { return valores.get(c).apply(filas.get(r)); }

    /** Crea una tabla de selección única para este modelo. */
    public JTable crearTabla() {
        JTable t = new JTable(this);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(false);
        t.setFillsViewportHeight(true);
        t.setRowHeight(22);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /** Fila seleccionada en la tabla; si no hay, informa al usuario qué debe elegir. */
    public T seleccion(JTable tabla, String nombre) {
        int i = tabla.getSelectedRow();
        if (i < 0) throw new IllegalArgumentException("Seleccione " + nombre + " en la tabla.");
        return filas.get(tabla.convertRowIndexToModel(i));
    }
}
