package club.interfaz.comun;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 * Campos de entrada con validación de formato. Cada lectura lanza IllegalArgumentException con un mensaje
 * claro, que la ventana muestra sin cambiar el estado del sistema (equivalente a volver a preguntar en consola).
 */
public final class Campos {
    private Campos() { }

    public static JTextField texto(int columnas) { return new JTextField(columnas); }

    public static JTextField fecha(LocalDate inicial) {
        JTextField f = new JTextField(inicial == null ? "" : inicial.toString(), 10);
        f.setToolTipText("Formato AAAA-MM-DD");
        return f;
    }

    public static JTextField hora(String inicial) {
        JTextField f = new JTextField(inicial, 5);
        f.setToolTipText("Formato HH:mm (24 horas)");
        return f;
    }

    public static JSpinner entero(int inicial, int min, int max) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(inicial, min, max, 1));
        s.setEditor(new JSpinner.NumberEditor(s, "#")); // sin separador de miles (por ejemplo, el año 2026)
        return s;
    }

    public static String leerTexto(JTextField campo, String nombre) {
        String t = campo.getText().trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Escriba " + nombre + ".");
        return t;
    }

    public static LocalDate leerFecha(JTextField campo, String nombre) {
        String t = campo.getText().trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Escriba " + nombre + " (AAAA-MM-DD).");
        try {
            return LocalDate.parse(t);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(nombre + ": use el formato AAAA-MM-DD (por ejemplo 2026-12-05).");
        }
    }

    /** Fecha que puede quedar vacía (filtro opcional). */
    public static LocalDate leerFechaOpcional(JTextField campo, String nombre) {
        return campo.getText().trim().isEmpty() ? null : leerFecha(campo, nombre);
    }

    public static LocalTime leerHora(JTextField campo, String nombre) {
        String t = campo.getText().trim();
        try {
            return LocalTime.parse(t.length() == 4 ? "0" + t : t);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(nombre + ": use el formato HH:mm (por ejemplo 07:30).");
        }
    }

    public static LocalDateTime leerFechaHora(JTextField fecha, JTextField hora, String nombre) {
        return leerFecha(fecha, "la fecha de " + nombre).atTime(leerHora(hora, "la hora de " + nombre));
    }

    public static int leerEntero(JSpinner campo) {
        return ((Number) campo.getValue()).intValue();
    }

    public static double leerDecimal(JTextField campo, String nombre) {
        String t = campo.getText().trim().replace(',', '.');
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número.");
        }
    }
}
