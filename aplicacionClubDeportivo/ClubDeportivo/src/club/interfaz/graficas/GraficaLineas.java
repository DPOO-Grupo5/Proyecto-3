package club.interfaz.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import club.interfaz.comun.Estilo;
import club.modelo.analitica.AnaliticaClub.Punto;

/**
 * Diagrama de líneas sobre un eje de fechas: una línea por serie (por ejemplo, el ELO de varios jugadores) y
 * un punto con ayuda emergente en cada registro.
 */
public class GraficaLineas extends Grafica {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter CORTA = DateTimeFormatter.ofPattern("dd MMM");
    private Map<String, List<Punto>> series = new LinkedHashMap<>();
    private String unidad = "";
    private boolean desdeCero = false;
    private Double maximoFijo = null;

    public void setDatos(Map<String, List<Punto>> series, String unidad, boolean desdeCero, Double maximoFijo) {
        this.series = new LinkedHashMap<>(series);
        this.unidad = unidad == null ? "" : unidad;
        this.desdeCero = desdeCero;
        this.maximoFijo = maximoFijo;
        repaint();
    }

    @Override
    protected boolean tieneDatos() {
        for (List<Punto> s : series.values()) if (!s.isEmpty()) return true;
        return false;
    }

    @Override
    protected void dibujar(Graphics2D g, Rectangle a) {
        LocalDate f0 = null, f1 = null;
        double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
        for (List<Punto> s : series.values()) for (Punto p : s) {
            if (f0 == null || p.getFecha().isBefore(f0)) f0 = p.getFecha();
            if (f1 == null || p.getFecha().isAfter(f1)) f1 = p.getFecha();
            min = Math.min(min, p.getValor());
            max = Math.max(max, p.getValor());
        }
        if (desdeCero) min = 0;
        if (maximoFijo != null) max = maximoFijo;
        double margen = desdeCero ? 0 : Math.max(5, (max - min) * 0.1);
        double[] esc = escala(min - margen, max + (maximoFijo != null ? 0 : margen), 5);
        if (desdeCero) esc[0] = 0;
        long dias = Math.max(1, ChronoUnit.DAYS.between(f0, f1));

        List<String> nombres = new ArrayList<>(series.keySet());
        List<Color> colores = new ArrayList<>();
        for (int i = 0; i < nombres.size(); i++) colores.add(color(i + 3));
        int alturaLeyenda = leyenda(g, nombres, colores, a.x + 50, a.y + 10, a.width - 50);
        Rectangle p = new Rectangle(a.x + 60, a.y + alturaLeyenda + 10, a.width - 80, a.height - alturaLeyenda - 50);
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
        // Marcas del eje X (hasta 8 fechas)
        int marcas = (int) Math.min(8, dias);
        for (int k = 0; k <= marcas; k++) {
            LocalDate f = f0.plusDays(Math.round((double) dias * k / Math.max(1, marcas)));
            int x = p.x + (int) (p.width * ChronoUnit.DAYS.between(f0, f) / (double) dias);
            g.setColor(Estilo.BORDE);
            g.drawLine(x, p.y + p.height, x, p.y + p.height + 4);
            g.setColor(Estilo.TEXTO_SUAVE);
            textoCentrado(g, f.format(CORTA), x, p.y + p.height + 18);
        }
        g.drawLine(p.x, p.y + p.height, p.x + p.width, p.y + p.height);
        int i = 0;
        for (Map.Entry<String, List<Punto>> e : series.entrySet()) {
            Path2D linea = new Path2D.Double();
            boolean primero = true;
            List<double[]> puntos = new ArrayList<>();
            for (Punto pt : e.getValue()) {
                double x = p.x + p.width * ChronoUnit.DAYS.between(f0, pt.getFecha()) / (double) dias;
                double y = p.y + p.height - p.height * (pt.getValor() - esc[0]) / (esc[1] - esc[0]);
                if (primero) linea.moveTo(x, y); else linea.lineTo(x, y);
                primero = false;
                puntos.add(new double[] { x, y });
            }
            g.setColor(colores.get(i));
            g.setStroke(new BasicStroke(2.2f));
            g.draw(linea);
            for (int k = 0; k < puntos.size(); k++) {
                Ellipse2D c = new Ellipse2D.Double(puntos.get(k)[0] - 4, puntos.get(k)[1] - 4, 8, 8);
                g.fill(c);
                Punto pt = e.getValue().get(k);
                zona(new Ellipse2D.Double(puntos.get(k)[0] - 7, puntos.get(k)[1] - 7, 14, 14),
                        e.getKey() + " · " + pt.getFecha() + ": " + numero(pt.getValor()) + (unidad.isEmpty() ? "" : " " + unidad));
            }
            i++;
        }
        g.setStroke(new BasicStroke(1f));
    }
}
