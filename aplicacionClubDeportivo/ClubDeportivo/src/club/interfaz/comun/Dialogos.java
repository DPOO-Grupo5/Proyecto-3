package club.interfaz.comun;

import java.awt.Component;

import javax.swing.JOptionPane;

/** Mensajes al usuario. Los rechazos de la lógica se muestran con el motivo que trae la excepción. */
public final class Dialogos {
    private Dialogos() { }

    public static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Club Deportivo Séneca", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "No se completó la operación", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Pide un texto; devuelve null si el usuario cancela. */
    public static String pedirTexto(Component padre, String mensaje, String inicial) {
        Object r = JOptionPane.showInputDialog(padre, mensaje, "Club Deportivo Séneca", JOptionPane.QUESTION_MESSAGE, null, null, inicial);
        return r == null ? null : r.toString().trim();
    }
}
