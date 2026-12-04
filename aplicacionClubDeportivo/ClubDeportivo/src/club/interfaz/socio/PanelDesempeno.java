package club.interfaz.socio;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.interfaz.comun.Textos;
import club.interfaz.graficas.GraficaLineas;
import club.interfaz.graficas.GraficaPastel;
import club.modelo.analitica.AnaliticaClub;
import club.modelo.analitica.AnaliticaClub.ConteoResultados;
import club.modelo.deportesconjunto.EstadisticaJugadorBaloncesto;
import club.modelo.deportesconjunto.EstadisticaJugadorFutbol;
import club.modelo.deportesconjunto.EstadisticaJugadorPartido;
import club.modelo.deportesconjunto.EstadisticaJugadorVoleibol;
import club.modelo.entrenamiento.Asistencia;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.InscripcionDisciplina;
import club.modelo.entrenamiento.SesionEntrenamiento;
import club.modelo.usuarios.Socio;

/**
 * Mi desempeño: asistencia y evaluaciones (HU-S09), estadísticas propias (HU-S10) y, como apoyo visual, mis
 * resultados de práctica y la evolución de mi ELO en una disciplina.
 */
public class PanelDesempeno extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final JLabel resumen = new JLabel(" ");
    private final ModeloTabla<String[]> asistencias = new ModeloTabla<String[]>()
            .columna("Sesión", f -> f[0]).columna("Estado", f -> f[1]).columna("Nota", f -> f[2]).columna("Comentario", f -> f[3]);
    private final Selector<DisciplinaIndividual> disciplina = new Selector<>("una disciplina", Textos::disciplina);
    private final GraficaPastel pastel = new GraficaPastel();
    private final GraficaLineas lineas = new GraficaLineas();

    public PanelDesempeno(VentanaPrincipal ventana) {
        super(ventana, "Mi desempeño", "Asistencia a entrenamientos, evaluaciones de los entrenadores, estadísticas en partidos y evolución de su ranking.");
        JScrollPane tabla = new JScrollPane(asistencias.crearTabla());
        tabla.setBorder(Estilo.grupo("Asistencia y evaluaciones (las sesiones sin registro aparecen como pendientes)"));
        tabla.setPreferredSize(new Dimension(400, 200));
        disciplina.addActionListener(e -> consultar(this::graficar));
        JPanel graficas = new JPanel(new GridLayout(1, 2, 8, 0));
        graficas.setOpaque(false);
        for (javax.swing.JComponent g : Arrays.asList(pastel, lineas)) {
            g.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
            g.setPreferredSize(new Dimension(360, 300));
            graficas.add(g);
        }
        JPanel abajo = new JPanel(new BorderLayout(0, 6));
        abajo.setOpaque(false);
        abajo.add(new Formulario().campo("Disciplina:", disciplina), BorderLayout.NORTH);
        abajo.add(graficas, BorderLayout.CENTER);
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(resumen, BorderLayout.NORTH);
        centro.add(tabla, BorderLayout.CENTER);
        centro.add(abajo, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        Socio s = (Socio) usuario();
        List<String[]> filas = new ArrayList<>();
        for (SesionEntrenamiento p : s.sesionesPendientesDeAsistencia())
            filas.add(new String[] { p.getFechaHora().toString().replace('T', ' ') + " · " + p.getTipo(), "pendiente", "-", "" });
        List<Asistencia> lista = new ArrayList<>(s.getAsistencias());
        lista.sort((a, b) -> b.getSesion().getFechaHora().compareTo(a.getSesion().getFechaHora()));
        for (Asistencia a : lista)
            filas.add(new String[] { a.getSesion().getFechaHora().toString().replace('T', ' ') + " · " + a.getSesion().getTipo(), a.getEstado(),
                    a.getNotaDesempeno() == null ? "-" : a.getNotaDesempeno().toString(), a.getComentario() == null ? "" : a.getComentario() });
        asistencias.setFilas(filas);
        int goles = 0, asist = 0, puntos = 0, aces = 0;
        for (EstadisticaJugadorPartido e : s.getEstadisticas()) {
            if (e instanceof EstadisticaJugadorFutbol) { goles += ((EstadisticaJugadorFutbol) e).getGoles(); asist += ((EstadisticaJugadorFutbol) e).getAsistencias(); }
            else if (e instanceof EstadisticaJugadorBaloncesto) puntos += ((EstadisticaJugadorBaloncesto) e).getPuntos();
            else if (e instanceof EstadisticaJugadorVoleibol) aces += ((EstadisticaJugadorVoleibol) e).getAces();
        }
        resumen.setText(String.format("<html>Asistencia: <b>%.1f %%</b> · Goles: <b>%d</b> · Asistencias de gol: <b>%d</b> · Puntos (baloncesto): <b>%d</b> · Aces (voleibol): <b>%d</b></html>",
                s.getPorcentajeAsistencia(), goles, asist, puntos, aces));
        List<DisciplinaIndividual> mias = new ArrayList<>();
        for (InscripcionDisciplina i : s.getInscripcionesDisciplina()) if (i.isActiva()) mias.add(i.getDisciplina());
        disciplina.setOpciones(mias);
        graficar();
    }

    private void graficar() {
        Socio s = (Socio) usuario();
        DisciplinaIndividual d = disciplina.getSeleccionOpcional();
        AnaliticaClub analitica = new AnaliticaClub(sistema());
        Map<String, Double> datos = new LinkedHashMap<>();
        Map<String, List<AnaliticaClub.Punto>> serie = new LinkedHashMap<>();
        if (d != null) {
            ConteoResultados c = analitica.resultadosJugador(s, d, null, null);
            datos.put("Victorias", (double) c.getVictorias());
            datos.put("Derrotas", (double) c.getDerrotas());
            serie.put(s.getNombre(), analitica.evolucionRanking(s, d, null, null));
        }
        pastel.setTitulo("Mis resultados de práctica", d == null ? "" : Textos.disciplina(d));
        pastel.setDatos(datos, Arrays.asList(Estilo.SERIES[0], Estilo.SERIES[1]));
        lineas.setTitulo("Evolución de mi ELO", d == null ? "" : Textos.disciplina(d));
        lineas.setDatos(serie, "ELO", false, null);
    }
}
