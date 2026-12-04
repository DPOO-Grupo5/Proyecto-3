package club.interfaz.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import club.interfaz.comun.Estilo;

/** Diagrama de pastel con porcentajes y cantidades; cada porción tiene ayuda emergente con su valor exacto. */
public class GraficaPastel extends Grafica {
    private static final long serialVersionUID = 1L;
    private Map<String, Double> datos = new LinkedHashMap<>();
    private List<Color> colores = new ArrayList<>();

    /** Datos en orden (etiqueta → valor) y un color por etiqueta (null para la paleta por defecto). */
    public void setDatos(Map<String, Double> datos, List<Color> colores) {
        this.datos = new LinkedHashMap<>(datos);
        this.colores = new ArrayList<>();
        int i = 0;
        for (int k = 0; k < this.datos.size(); k++, i++) this.colores.add(colores != null && i < colores.size() ? colores.get(i) : color(i));
        repaint();
    }

    private double total() {
        double t = 0;
        for (double v : datos.values()) t += v;
        return t;
    }

    @Override protected boolean tieneDatos() { return total() > 0; }

    @Override
    protected void dibujar(Graphics2D g, Rectangle a) {
        double total = total();
        List<String> etiquetas = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Double> e : datos.entrySet())
            etiquetas.add(String.format("%s: %s (%.0f %%)", e.getKey(), numero(e.getValue()), 100 * e.getValue() / total));
        int alturaLeyenda = leyenda(g, etiquetas, colores, a.x, a.y + 10, a.width);
        int d = Math.min(a.width, a.height - alturaLeyenda - 10) - 20;
        int x = a.x + (a.width - d) / 2, y = a.y + alturaLeyenda + 10;
        double inicio = 90;
        i = 0;
        for (Map.Entry<String, Double> e : datos.entrySet()) {
            double grados = 360 * e.getValue() / total;
            if (grados > 0) {
                Arc2D arco = new Arc2D.Double(x, y, d, d, inicio, -grados, Arc2D.PIE);
                g.setColor(colores.get(i));
                g.fill(arco);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2f));
                g.draw(arco);
                zona(arco, String.format("%s: %s de %s (%.1f %%)", e.getKey(), numero(e.getValue()), numero(total), 100 * e.getValue() / total));
                if (grados >= 18) {
                    double medio = Math.toRadians(inicio - grados / 2);
                    int lx = (int) (x + d / 2.0 + Math.cos(medio) * d * 0.32);
                    int ly = (int) (y + d / 2.0 - Math.sin(medio) * d * 0.32);
                    g.setFont(negrita(Estilo.NORMAL));
                    textoCentrado(g, String.format("%.0f %%", 100 * e.getValue() / total), lx, ly + 5);
                }
            }
            inicio -= grados;
            i++;
        }
    }
}
