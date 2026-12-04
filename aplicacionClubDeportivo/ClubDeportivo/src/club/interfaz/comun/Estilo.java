package club.interfaz.comun;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;

/** Colores y tipografía comunes de la aplicación. */
public final class Estilo {
    private Estilo() { }

    public static final Color PRIMARIO = new Color(0x1F4E79);
    public static final Color PRIMARIO_CLARO = new Color(0xEEF3F8);
    public static final Color TEXTO = new Color(0x1E1E1E);
    public static final Color TEXTO_SUAVE = new Color(0x5A6470);
    public static final Color FONDO = Color.WHITE;
    public static final Color BORDE = new Color(0xD5DCE4);
    /** Paleta categórica de las gráficas (distinguible también en escala de grises). */
    public static final Color[] SERIES = { new Color(0x2E7D32), new Color(0xC62828), new Color(0xF9A825),
            new Color(0x1565C0), new Color(0x6A1B9A), new Color(0x00838F), new Color(0xEF6C00), new Color(0x5D4037) };

    public static final Font TITULO = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    public static final Font SUBTITULO = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font PEQUENA = new Font(Font.SANS_SERIF, Font.PLAIN, 11);

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(TITULO);
        l.setForeground(PRIMARIO);
        return l;
    }

    public static JLabel ayuda(String texto) {
        JLabel l = new JLabel("<html>" + texto + "</html>");
        l.setFont(PEQUENA);
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    public static JButton botonPrincipal(String texto) {
        JButton b = new JButton(texto);
        b.setFont(SUBTITULO.deriveFont(13f));
        return b;
    }

    public static Border margen(int px) { return BorderFactory.createEmptyBorder(px, px, px, px); }

    public static Border grupo(String titulo) {
        return BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDE), titulo),
                BorderFactory.createEmptyBorder(4, 6, 6, 6));
    }
}
