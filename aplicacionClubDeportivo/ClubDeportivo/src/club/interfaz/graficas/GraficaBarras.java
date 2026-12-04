package club.interfaz.graficas;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.labels.CategoryToolTipGenerator;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.DefaultCategoryDataset;

import club.interfaz.comun.Estilo;

public class GraficaBarras extends PanelGrafica {
    private static final long serialVersionUID = 1L;

    public void setDatos(List<String> categorias, Map<String, double[]> series, String unidad) {
        String medida = unidad == null ? "" : unidad;
        DefaultCategoryDataset conjunto = new DefaultCategoryDataset();
        if (hayValores(series)) {
            Set<String> usadas = new HashSet<>();
            for (int c = 0; c < categorias.size(); c++) {
                String clave = categorias.get(c);
                for (int n = 2; !usadas.add(clave); n++) clave = categorias.get(c) + " (" + n + ")";
                for (Map.Entry<String, double[]> serie : series.entrySet()) conjunto.addValue(serie.getValue()[c], serie.getKey(), clave);
            }
        }
        boolean varias = series.size() > 1;
        JFreeChart grafica = ChartFactory.createBarChart("", null, medida, conjunto, PlotOrientation.VERTICAL, varias, true, false);
        CategoryPlot plot = grafica.getCategoryPlot();
        plot.setRangeGridlinePaint(Estilo.BORDE);
        plot.getDomainAxis().setTickLabelFont(Estilo.PEQUENA);
        plot.getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        plot.getRangeAxis().setTickLabelFont(Estilo.PEQUENA);
        plot.getRangeAxis().setLabelFont(Estilo.PEQUENA);
        BarRenderer barras = (BarRenderer) plot.getRenderer();
        barras.setBarPainter(new StandardBarPainter());
        barras.setShadowVisible(false);
        barras.setMaximumBarWidth(0.12);
        for (int s = 0; s < series.size(); s++) barras.setSeriesPaint(s, color(!varias ? 3 : s));
        barras.setDefaultItemLabelsVisible(true);
        barras.setDefaultItemLabelFont(Estilo.PEQUENA);
        barras.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator());
        barras.setDefaultToolTipGenerator(ayuda(medida, varias));
        mostrar(grafica);
    }

    private static boolean hayValores(Map<String, double[]> series) {
        for (double[] valores : series.values()) for (double v : valores) if (v != 0) return true;
        return false;
    }

    private static CategoryToolTipGenerator ayuda(String medida, boolean varias) {
        return (CategoryDataset datos, int fila, int columna) ->
                datos.getColumnKey(columna) + (varias ? " · " + datos.getRowKey(fila) : "") + ": "
                        + numero(datos.getValue(fila, columna).doubleValue()) + (medida.isEmpty() ? "" : " " + medida);
    }
}
