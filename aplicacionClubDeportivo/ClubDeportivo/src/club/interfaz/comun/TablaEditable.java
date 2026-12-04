package club.interfaz.comun;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Tabla para capturar varios valores a la vez (por ejemplo, estadísticas de cada jugador alineado o la alineación
 * con casillas). La primera columna identifica la fila y no se edita; las demás son enteros o casillas.
 */
public class TablaEditable<T> {
    private final List<T> filas = new ArrayList<>();
    private final List<Class<?>> tipos = new ArrayList<>();
    private final DefaultTableModel modelo;
    private final JTable tabla;

    /** @param columnas nombre de cada columna editable; @param booleanas true si la columna es una casilla */
    public TablaEditable(String primera, String[] columnas, boolean[] booleanas) {
        String[] nombres = new String[columnas.length + 1];
        nombres[0] = primera;
        tipos.add(String.class);
        for (int i = 0; i < columnas.length; i++) {
            nombres[i + 1] = columnas[i];
            tipos.add(booleanas[i] ? Boolean.class : Integer.class);
        }
        modelo = new DefaultTableModel(nombres, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return c > 0; }
            @Override public Class<?> getColumnClass(int c) { return tipos.get(c); }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(22);
        tabla.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
    }

    public JTable getTabla() { return tabla; }

    /** Reemplaza las filas: cada objeto con su etiqueta y valores iniciales (0 o false). */
    public void setFilas(List<? extends T> objetos, java.util.function.Function<T, String> etiqueta) {
        filas.clear();
        modelo.setRowCount(0);
        for (T x : objetos) {
            filas.add(x);
            Object[] fila = new Object[tipos.size()];
            fila[0] = etiqueta.apply(x);
            for (int c = 1; c < tipos.size(); c++) fila[c] = tipos.get(c) == Boolean.class ? Boolean.FALSE : Integer.valueOf(0);
            modelo.addRow(fila);
        }
    }

    public List<T> getFilas() { return filas; }

    /** Termina la edición en curso para que el último valor escrito se tenga en cuenta. */
    public void terminarEdicion() {
        if (tabla.isEditing()) tabla.getCellEditor().stopCellEditing();
    }

    public int entero(int fila, int columna) {
        Object v = modelo.getValueAt(fila, columna);
        if (!(v instanceof Integer) || (Integer) v < 0) throw new IllegalArgumentException("Los valores de la tabla deben ser enteros no negativos.");
        return (Integer) v;
    }

    public boolean marcada(int fila, int columna) { return Boolean.TRUE.equals(modelo.getValueAt(fila, columna)); }

    public void marcar(int fila, int columna, boolean valor) { modelo.setValueAt(valor, fila, columna); }
}
