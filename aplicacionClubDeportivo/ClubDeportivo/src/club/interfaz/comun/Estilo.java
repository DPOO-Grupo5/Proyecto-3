package club.interfaz.comun;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;

public final class Estilo {
    private Estilo() { }

    private static final Font BASE = fuenteBase();

    public static final Color PRIMARIO = new Color(0x1F4E79);
    public static final Color PRIMARIO_CLARO = fondoPanel();
    public static final Color TEXTO = Color.BLACK;
    public static final Color TEXTO_SUAVE = Color.DARK_GRAY;
    public static final Color FONDO = fondoPanel();
    public static final Color BORDE = Color.GRAY;
    public static final Color[] SERIES = { new Color(0x2E7D32), new Color(0xC62828), new Color(0xF9A825),
            new Color(0x1565C0), new Color(0x6A1B9A), new Color(0x00838F), new Color(0xEF6C00), new Color(0x5D4037) };

    public static final Font TITULO = BASE.deriveFont(Font.BOLD, BASE.getSize2D() + 4);
    public static final Font SUBTITULO = BASE.deriveFont(Font.BOLD);
    public static final Font NORMAL = BASE;
    public static final Font PEQUENA = BASE.deriveFont(BASE.getSize2D() - 1);

    private static Font fuenteBase() {
        Font fuente = UIManager.getFont("Label.font");
        return fuente != null ? fuente.deriveFont(Font.PLAIN) : new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    }

    private static Color fondoPanel() {
        Color color = UIManager.getColor("Panel.background");
        return color != null ? color : Color.LIGHT_GRAY;
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(TITULO);
        return l;
    }

    public static JLabel ayuda(String texto) {
        return new JLabel("<html>" + texto + "</html>");
    }

    public static JButton botonPrincipal(String texto) {
        return new JButton(texto);
    }

    public static Border margen(int px) { return BorderFactory.createEmptyBorder(px, px, px, px); }

    public static Border grupo(String titulo) {
        return BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(titulo),
                BorderFactory.createEmptyBorder(4, 6, 6, 6));
    }
}
