package club.interfaz.graficas;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.ToolTipManager;

import club.interfaz.comun.Estilo;

/**
 * Base de las gráficas dibujadas con Java2D. Cada subclase recibe datos ya calculados por la lógica
 * ({@code AnaliticaClub}) y solo los dibuja; no consulta el sistema. Las zonas dibujadas registran un texto
 * que aparece como ayuda emergente al pasar el mouse.
 */
public abstract class Grafica extends JComponent {
    private static final long serialVersionUID = 1L;

    private String titulo = "";
    private String subtitulo = "";
    private final List<Shape> zonas = new ArrayList<>();
    private final List<String> textosZonas = new ArrayList<>();

    protected Grafica() {
        setPreferredSize(new Dimension(640, 400));
        setBackground(Color.WHITE);
        setOpaque(true);
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    public void setTitulo(String titulo, String subtitulo) {
        this.titulo = titulo == null ? "" : titulo;
        this.subtitulo = subtitulo == null ? "" : subtitulo;
        repaint();
    }

    /** Indica si hay datos para dibujar; si no, se muestra un mensaje en lugar de la gráfica. */
    protected abstract boolean tieneDatos();

    /** Dibuja la gráfica dentro del área disponible (ya descontados título y márgenes). */
    protected abstract void dibujar(Graphics2D g, Rectangle area);

    protected String mensajeSinDatos() { return "No hay datos para los filtros seleccionados."; }

    @Override
    protected final void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        zonas.clear();
        textosZonas.clear();
        int y = 22;
        g.setColor(Estilo.TEXTO);
        g.setFont(Estilo.SUBTITULO);
        g.drawString(titulo, 16, y);
        if (!subtitulo.isEmpty()) {
            g.setFont(Estilo.PEQUENA);
            g.setColor(Estilo.TEXTO_SUAVE);
            y += 16;
            g.drawString(subtitulo, 16, y);
        }
        Rectangle area = new Rectangle(16, y + 14, getWidth() - 32, getHeight() - y - 28);
        g.setFont(Estilo.PEQUENA);
        if (!tieneDatos()) {
            g.setColor(Estilo.TEXTO_SUAVE);
            g.setFont(Estilo.NORMAL);
            String m = mensajeSinDatos();
            FontMetrics fm = g.getFontMetrics();
            g.drawString(m, area.x + (area.width - fm.stringWidth(m)) / 2, area.y + area.height / 2);
        } else {
            dibujar(g, area);
        }
        g.dispose();
    }

    /** Registra una zona con ayuda emergente (valor exacto de una porción, barra o punto). */
    protected void zona(Shape forma, String texto) {
        zonas.add(forma);
        textosZonas.add(texto);
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        for (int i = zonas.size() - 1; i >= 0; i--) if (zonas.get(i).contains(e.getPoint())) return textosZonas.get(i);
        return null;
    }

    protected static Color color(int i) { return Estilo.SERIES[i % Estilo.SERIES.length]; }

    /** Leyenda horizontal con un cuadro de color por serie; devuelve la altura usada. */
    protected int leyenda(Graphics2D g, List<String> nombres, List<Color> colores, int x, int y, int ancho) {
        g.setFont(Estilo.PEQUENA);
        FontMetrics fm = g.getFontMetrics();
        int cx = x, cy = y;
        for (int i = 0; i < nombres.size(); i++) {
            int w = 14 + fm.stringWidth(nombres.get(i)) + 16;
            if (cx + w > x + ancho && cx > x) { cx = x; cy += 18; }
            g.setColor(colores.get(i));
            g.fillRect(cx, cy - 9, 10, 10);
            g.setColor(Estilo.TEXTO);
            g.drawString(nombres.get(i), cx + 14, cy);
            cx += w;
        }
        return cy - y + 18;
    }

    /** Escala «bonita» para un eje: devuelve {mínimo, máximo, paso}. */
    protected static double[] escala(double min, double max, int marcas) {
        if (max <= min) { max = min + 1; }
        double rango = max - min;
        double pasoCrudo = rango / marcas;
        double mag = Math.pow(10, Math.floor(Math.log10(pasoCrudo)));
        double[] opciones = { 1, 2, 2.5, 5, 10 };
        double paso = mag;
        for (double o : opciones) if (o * mag >= pasoCrudo) { paso = o * mag; break; }
        return new double[] { Math.floor(min / paso) * paso, Math.ceil(max / paso) * paso, paso };
    }

    protected static String numero(double v) {
        if (Math.abs(v) >= 1_000_000) return String.format("%.1fM", v / 1_000_000);
        if (Math.abs(v) >= 10_000) return String.format("%.0fk", v / 1000);
        if (v == Math.rint(v)) return String.format("%.0f", v);
        return String.format("%.1f", v);
    }

    protected static void textoCentrado(Graphics2D g, String s, int cx, int y) {
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, y);
    }

    protected static Font negrita(Font f) { return f.deriveFont(Font.BOLD); }
}
