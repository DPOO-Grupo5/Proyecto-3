package club.interfaz.graficas;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import club.interfaz.comun.Estilo;

/**
 * Diagrama de barras agrupadas: una categoría por grupo en el eje X y una barra por serie. Con una sola serie
 * es un diagrama de barras simple (por ejemplo, goles por jugador).
 */
public class GraficaBarras extends Grafica {
    private static final long serialVersionUID = 1L;
    private List<String> categorias = new ArrayList<>();
    private Map<String, double[]> series = new LinkedHashMap<>();
    private String unidad = "";

    /** @param series nombre de la serie → un valor por categoría */
    public void setDatos(List<String> categorias, Map<String, double[]> series, String unidad) {
        this.categorias = new ArrayList<>(categorias);
        this.series = new LinkedHashMap<>(series);
        this.unidad = unidad == null ? "" : unidad;
        repaint();
    }

    @Override
    protected boolean tieneDatos() {
        for (double[] v : series.values()) for (double x : v) if (x != 0) return true;
        return false;
    }

    @Override
    protected void dibujar(Graphics2D g, Rectangle a) {
        double max = 0;
        for (double[] v : series.values()) for (double x : v) max = Math.max(max, x);
        double[] esc = escala(0, max, 5);
        List<String> nombres = new ArrayList<>(series.keySet());
        List<Color> colores = new ArrayList<>();
        for (int i = 0; i < nombres.size(); i++) colores.add(color(i == 0 && nombres.size() == 1 ? 3 : i));
        int alturaLeyenda = nombres.size() > 1 ? leyenda(g, nombres, colores, a.x + 50, a.y + 10, a.width - 50) : 0;
        Rectangle p = new Rectangle(a.x + 60, a.y + alturaLeyenda + 10, a.width - 70, a.height - alturaLeyenda - 50);
        // Eje Y con líneas guía
        g.setFont(Estilo.PEQUENA);
        for (double v = esc[0]; v <= esc[1] + 1e-9; v += esc[2]) {
            int y = p.y + p.height - (int) (p.height * (v - esc[0]) / (esc[1] - esc[0]));
            g.setColor(Estilo.BORDE);
            g.drawLine(p.x, y, p.x + p.width, y);
            g.setColor(Estilo.TEXTO_SUAVE);
            String s = numero(v);
            g.drawString(s, p.x - 6 - g.getFontMetrics().stringWidth(s), y + 4);
        }
        if (!unidad.isEmpty()) g.drawString(unidad, a.x, p.y - 6);
        int n = categorias.size(), k = nombres.size();
        double anchoGrupo = (double) p.width / Math.max(1, n);
        double anchoBarra = Math.min(48, anchoGrupo * 0.8 / k);
        for (int c = 0; c < n; c++) {
            double x0 = p.x + c * anchoGrupo + (anchoGrupo - anchoBarra * k) / 2;
            for (int s = 0; s < k; s++) {
                double v = series.get(nombres.get(s))[c];
                double h = p.height * (v - esc[0]) / (esc[1] - esc[0]);
                Rectangle2D barra = new Rectangle2D.Double(x0 + s * anchoBarra, p.y + p.height - h, anchoBarra - 2, h);
                g.setColor(colores.get(s));
                g.fill(barra);
                zona(barra, categorias.get(c) + (k > 1 ? " · " + nombres.get(s) : "") + ": " + String.format("%,.0f", v) + (unidad.isEmpty() ? "" : " " + unidad));
                if (v > 0 && anchoBarra >= 22) {
                    g.setColor(Estilo.TEXTO);
                    textoCentrado(g, numero(v), (int) (barra.getCenterX()), (int) barra.getY() - 3);
                }
            }
            g.setColor(Estilo.TEXTO);
            String etiqueta = categorias.get(c);
            int max_ = (int) anchoGrupo - 4;
            while (g.getFontMetrics().stringWidth(etiqueta) > max_ && etiqueta.length() > 3) etiqueta = etiqueta.substring(0, etiqueta.length() - 2) + "…";
            textoCentrado(g, etiqueta, (int) (p.x + c * anchoGrupo + anchoGrupo / 2), p.y + p.height + 16);
        }
        g.setColor(Estilo.TEXTO_SUAVE);
        g.drawLine(p.x, p.y + p.height, p.x + p.width, p.y + p.height);
    }
}
