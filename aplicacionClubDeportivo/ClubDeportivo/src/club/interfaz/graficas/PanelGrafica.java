package club.interfaz.graficas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JPanel;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.title.LegendTitle;
import org.jfree.chart.title.TextTitle;

import club.interfaz.comun.Estilo;

public abstract class PanelGrafica extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String SIN_DATOS = "No hay datos para los filtros seleccionados.";

    private final ChartPanel panel = new ChartPanel(null);
    private String titulo = "";
    private String subtitulo = "";

    protected PanelGrafica() {
        super(new BorderLayout());
        setPreferredSize(new Dimension(640, 400));
        setBackground(Color.WHITE);
        panel.setMouseWheelEnabled(false);
        add(panel, BorderLayout.CENTER);
    }

    public void setTitulo(String titulo, String subtitulo) {
        this.titulo = titulo == null ? "" : titulo;
        this.subtitulo = subtitulo == null ? "" : subtitulo;
    }

    protected void mostrar(JFreeChart grafica) {
        TextTitle principal = new TextTitle(titulo, Estilo.SUBTITULO);
        principal.setPaint(Estilo.TEXTO);
        grafica.setTitle(principal);
        if (!subtitulo.isEmpty()) {
            TextTitle secundario = new TextTitle(subtitulo, Estilo.PEQUENA);
            secundario.setPaint(Estilo.TEXTO_SUAVE);
            grafica.addSubtitle(secundario);
        }
        grafica.setBackgroundPaint(Color.WHITE);
        grafica.setAntiAlias(true);
        Plot plot = grafica.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setNoDataMessage(SIN_DATOS);
        plot.setNoDataMessageFont(Estilo.NORMAL);
        plot.setNoDataMessagePaint(Estilo.TEXTO_SUAVE);
        LegendTitle leyenda = grafica.getLegend();
        if (leyenda != null) leyenda.setItemFont(Estilo.PEQUENA);
        panel.setChart(grafica);
        panel.setDomainZoomable(false);
        panel.setRangeZoomable(false);
    }

    protected static Color color(int i) {
        return Estilo.SERIES[i % Estilo.SERIES.length];
    }

    protected static String numero(double v) {
        if (Math.abs(v) >= 1_000_000) return String.format("%.1fM", v / 1_000_000);
        if (v == Math.rint(v)) return String.format("%,.0f", v);
        return String.format("%.1f", v);
    }
}
