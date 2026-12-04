package club.interfaz.graficas;

import java.awt.Color;
import java.text.NumberFormat;
import java.util.List;
import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import club.interfaz.comun.Estilo;

public class GraficaPastel extends PanelGrafica {
    private static final long serialVersionUID = 1L;

    public void setDatos(Map<String, Double> datos, List<Color> colores) {
        double total = 0;
        for (double v : datos.values()) total += v;
        DefaultPieDataset<String> conjunto = new DefaultPieDataset<>();
        if (total > 0) {
            for (Map.Entry<String, Double> e : datos.entrySet()) conjunto.setValue(e.getKey(), e.getValue());
        }
        JFreeChart grafica = ChartFactory.createPieChart("", conjunto, true, true, false);
        PiePlot plot = (PiePlot) grafica.getPlot();
        int i = 0;
        for (String clave : datos.keySet()) {
            plot.setSectionPaint(clave, colores != null && i < colores.size() ? colores.get(i) : color(i));
            i++;
        }
        plot.setIgnoreZeroValues(true);
        plot.setShadowPaint(null);
        plot.setLabelFont(Estilo.PEQUENA);
        plot.setLabelBackgroundPaint(Color.WHITE);
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})",
                NumberFormat.getIntegerInstance(), NumberFormat.getPercentInstance()));
        mostrar(grafica);
    }
}
