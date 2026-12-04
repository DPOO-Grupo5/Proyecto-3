package club.interfaz;

import javax.swing.SwingUtilities;

/** Punto de entrada de la interfaz gráfica (Proyecto 3): carga los datos y muestra el inicio de sesión. */
public final class AplicacionClub {
    private AplicacionClub() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaLogin(new ContextoClub(ContextoClub.CARPETA_DATOS)).setVisible(true);
        });
    }
}
