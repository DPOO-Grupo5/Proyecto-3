package club.interfaz.graficas;

import java.awt.BasicStroke;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.XYToolTipGenerator;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.XYDataset;

import club.interfaz.comun.Estilo;
import club.modelo.analitica.AnaliticaClub.Punto;

public class GraficaLineas extends PanelGrafica {
    private static final long serialVersionUID = 1L;

    public void setDatos(Map<String, List<Punto>> series, String unidad, boolean desdeCero, Double maximoFijo) {
        String medida = unidad == null ? "" : unidad;
        TimeSeriesCollection conjunto = new TimeSeriesCollection();
        for (Map.Entry<String, List<Punto>> e : series.entrySet()) {
            TimeSeries linea = new TimeSeries(e.getKey());
            for (Punto p : e.getValue()) {
                LocalDate fecha = p.getFecha();
                linea.addOrUpdate(new Day(fecha.getDayOfMonth(), fecha.getMonthValue(), fecha.getYear()), p.getValor());
            }
            conjunto.addSeries(linea);
        }
        JFreeChart grafica = ChartFactory.createTimeSeriesChart("", null, medida, conjunto, true, true, false);
        XYPlot plot = grafica.getXYPlot();
        plot.setRangeGridlinePaint(Estilo.BORDE);
        plot.setDomainGridlinePaint(Estilo.BORDE);
        DateAxis fechas = (DateAxis) plot.getDomainAxis();
        fechas.setDateFormatOverride(new SimpleDateFormat("dd MMM", Locale.forLanguageTag("es")));
        fechas.setTickLabelFont(Estilo.PEQUENA);
        NumberAxis valores = (NumberAxis) plot.getRangeAxis();
        valores.setTickLabelFont(Estilo.PEQUENA);
        valores.setLabelFont(Estilo.PEQUENA);
        if (desdeCero && maximoFijo != null) valores.setRange(0, maximoFijo);
        else valores.setAutoRangeIncludesZero(desdeCero);
        XYLineAndShapeRenderer lineas = (XYLineAndShapeRenderer) plot.getRenderer();
        lineas.setDefaultShapesVisible(true);
        lineas.setDefaultStroke(new BasicStroke(2.2f));
        for (int s = 0; s < series.size(); s++) lineas.setSeriesPaint(s, color(s + 3));
        lineas.setDefaultToolTipGenerator(ayuda(medida));
        mostrar(grafica);
    }

    private static XYToolTipGenerator ayuda(String medida) {
        return (XYDataset datos, int serie, int punto) -> {
            LocalDate fecha = Instant.ofEpochMilli((long) datos.getXValue(serie, punto)).atZone(ZoneId.systemDefault()).toLocalDate();
            return datos.getSeriesKey(serie) + " · " + fecha + ": " + numero(datos.getYValue(serie, punto)) + (medida.isEmpty() ? "" : " " + medida);
        };
    }
}
