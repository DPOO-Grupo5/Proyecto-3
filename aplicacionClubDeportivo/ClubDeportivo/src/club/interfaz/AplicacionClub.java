package club.interfaz;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto de entrada de la interfaz gráfica (Proyecto 3): carga los datos y muestra el inicio de sesión. */
public final class AplicacionClub {
    private AplicacionClub() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels())
                    if ("Nimbus".equals(info.getName())) UIManager.setLookAndFeel(info.getClassName());
            } catch (Exception e) {
                // Si Nimbus no está disponible se usa el aspecto predeterminado.
            }
            new VentanaLogin(new ContextoClub(ContextoClub.CARPETA_DATOS)).setVisible(true);
        });
    }
}
