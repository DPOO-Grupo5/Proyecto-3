package club.interfaz.graficas;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;

import club.interfaz.comun.Estilo;

/** Mapa de calor: filas × columnas con intensidad proporcional al valor (usado para la ocupación del club). */
public class MapaCalor extends Grafica {
    private static final long serialVersionUID = 1L;
    private String[] filas = new String[0];
    private String[] columnas = new String[0];
    private int[][] valores = new int[0][0];
    private String unidad = "";

    public void setDatos(String[] filas, String[] columnas, int[][] valores, String unidad) {
        this.filas = filas;
        this.columnas = columnas;
        this.valores = valores;
        this.unidad = unidad;
        repaint();
    }

    private int maximo() {
        int m = 0;
        for (int[] f : valores) for (int v : f) m = Math.max(m, v);
        return m;
    }

    @Override protected boolean tieneDatos() { return maximo() > 0; }

    @Override
    protected void dibujar(Graphics2D g, Rectangle a) {
        int max = maximo();
        int izq = 80, abajo = 44;
        Rectangle p = new Rectangle(a.x + izq, a.y + 6, a.width - izq - 10, a.height - abajo - 6);
        double w = (double) p.width / columnas.length, h = (double) p.height / filas.length;
        g.setFont(Estilo.PEQUENA);
        for (int f = 0; f < filas.length; f++) {
            g.setColor(Estilo.TEXTO);
            g.drawString(filas[f], a.x, (int) (p.y + f * h + h / 2 + 4));
            for (int c = 0; c < columnas.length; c++) {
                int v = valores[f][c];
                Rectangle2D celda = new Rectangle2D.Double(p.x + c * w, p.y + f * h, w - 2, h - 2);
                g.setColor(tono(v, max));
                g.fill(celda);
                zona(celda, filas[f] + " " + columnas[c] + ": " + v + " " + unidad);
                if (v > 0 && w >= 22) {
                    g.setColor(v > max * 0.55 ? Color.WHITE : Estilo.TEXTO);
                    textoCentrado(g, String.valueOf(v), (int) celda.getCenterX(), (int) celda.getCenterY() + 4);
                }
            }
        }
        g.setColor(Estilo.TEXTO_SUAVE);
        for (int c = 0; c < columnas.length; c++) textoCentrado(g, columnas[c], (int) (p.x + c * w + w / 2), p.y + p.height + 14);
        // Escala de color
        int ex = p.x, ey = p.y + p.height + 24;
        g.drawString("0", ex, ey + 10);
        for (int k = 0; k <= 10; k++) {
            g.setColor(tono((int) Math.round(max * k / 10.0), max));
            g.fillRect(ex + 14 + k * 14, ey, 14, 10);
        }
        g.setColor(Estilo.TEXTO_SUAVE);
        g.drawString(max + " " + unidad, ex + 14 + 11 * 14 + 6, ey + 10);
    }

    private static Color tono(int v, int max) {
        if (v == 0) return new Color(0xF2F4F7);
        double t = max == 0 ? 0 : (double) v / max;
        Color c0 = new Color(0xCFE0F1), c1 = Estilo.PRIMARIO;
        return new Color((int) (c0.getRed() + t * (c1.getRed() - c0.getRed())), (int) (c0.getGreen() + t * (c1.getGreen() - c0.getGreen())),
                (int) (c0.getBlue() + t * (c1.getBlue() - c0.getBlue())));
    }
}
