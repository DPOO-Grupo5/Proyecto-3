package club.interfaz.graficas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.Selector;
import club.interfaz.comun.Textos;
import club.modelo.Reloj;
import club.modelo.analitica.AnaliticaClub;
import club.modelo.analitica.AnaliticaClub.ConteoResultados;
import club.modelo.analitica.AnaliticaClub.Punto;
import club.modelo.analitica.AnaliticaClub.TipoPartido;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.InscripcionDisciplina;
import club.modelo.usuarios.Socio;

/**
 * Visualizaciones del Proyecto 3 para la administración (y la analítica del entrenador): pastel de resultados,
 * barras de desempeño o ingresos, líneas de ranking o asistencia y, como gráfica complementaria, el mapa de
 * ocupación de instalaciones. Cada pestaña tiene sus filtros; al cambiar un filtro se vuelve a consultar
 * {@link AnaliticaClub} y la gráfica se redibuja con los datos actuales del sistema.
 */
public class PanelAnalitica extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private static final String TODAS = "Todas las instalaciones";

    private final JTabbedPane pestanas = new JTabbedPane();
    private boolean construido = false;

    // Pastel
    private final GraficaPastel pastel = new GraficaPastel();
    private final JRadioButton pastelEquipo = new JRadioButton("Equipo", true), pastelJugador = new JRadioButton("Jugador individual");
    private final Selector<Equipo> pastelEquipoSel = new Selector<>("un equipo", Textos::equipo);
    private final Selector<TipoPartido> pastelTipo = new Selector<>("el tipo de partido", TipoPartido::toString);
    private final Selector<DisciplinaIndividual> pastelDisciplina = new Selector<>("una disciplina", Textos::disciplina);
    private final Selector<Socio> pastelSocio = new Selector<>("un jugador", Textos::persona);
    private final JTextField pastelDesde = Campos.fecha(null), pastelHasta = Campos.fecha(null);

    // Barras
    private final GraficaBarras barras = new GraficaBarras();
    private final JRadioButton barrasJugadores = new JRadioButton("Estadística por jugador", true), barrasIngresos = new JRadioButton("Ingresos por rubro (5 días)");
    private final Selector<Equipo> barrasEquipo = new Selector<>("un equipo", Textos::equipo);
    private final Selector<String> barrasEstadistica = new Selector<>("una estadística", s -> s);
    private final Selector<TipoPartido> barrasTipo = new Selector<>("el tipo de partido", TipoPartido::toString);
    private final JTextField barrasDesde = Campos.fecha(null), barrasHasta = Campos.fecha(null);
    private final JTextField ingresosInicio = Campos.fecha(null);
    private final JCheckBox[] rubros = { new JCheckBox("Tienda", true), new JCheckBox("Cafetería", true), new JCheckBox("Mensualidades", true) };

    // Líneas
    private final GraficaLineas lineas = new GraficaLineas();
    private final JRadioButton lineasRanking = new JRadioButton("Ranking ELO de jugadores", true), lineasAsistencia = new JRadioButton("Asistencia semanal de equipos");
    private final Selector<DisciplinaIndividual> lineasDisciplina = new Selector<>("una disciplina", Textos::disciplina);
    private final JList<Socio> lineasSocios = new JList<>();
    private final JList<Equipo> lineasEquipos = new JList<>();
    private final JTextField lineasDesde = Campos.fecha(null), lineasHasta = Campos.fecha(null);

    // Complementaria
    private final MapaCalor mapa = new MapaCalor();
    private final Selector<Object> mapaInstalaciones = new Selector<>("las instalaciones", o -> o instanceof DisciplinaIndividual ? Textos.disciplina((DisciplinaIndividual) o) : o.toString());
    private final JTextField mapaDesde = Campos.fecha(null), mapaHasta = Campos.fecha(null);
    private final JLabel mapaResumen = new JLabel(" ");

    public PanelAnalitica(VentanaPrincipal ventana) {
        super(ventana, "Analítica del club",
                "Gráficas generadas con los datos actuales del sistema. Cambie los filtros y la gráfica se actualiza; pase el mouse sobre la gráfica para ver los valores exactos.");
        LocalDate hoy = Reloj.ahora().toLocalDate();
        for (JTextField f : Arrays.asList(pastelDesde, barrasDesde, lineasDesde, mapaDesde)) f.setText(hoy.minusWeeks(9).toString());
        for (JTextField f : Arrays.asList(pastelHasta, barrasHasta, lineasHasta, mapaHasta)) f.setText(hoy.toString());
        ingresosInicio.setText(hoy.minusDays(5).toString());
        pestanas.addTab("Resultados (pastel)", pestana(filtrosPastel(), pastel));
        pestanas.addTab("Comparación (barras)", pestana(filtrosBarras(), barras));
        pestanas.addTab("Evolución (líneas)", pestana(filtrosLineas(), lineas));
        pestanas.addTab("Ocupación (complementaria)", pestana(filtrosMapa(), mapa));
        pestanas.addChangeListener(e -> actualizarVisible());
        add(pestanas, BorderLayout.CENTER);
        construido = true;
    }

    private JComponent pestana(JComponent filtros, JComponent grafica) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(Estilo.FONDO);
        p.setBorder(Estilo.margen(8));
        JPanel columna = new JPanel(new BorderLayout());
        columna.setOpaque(false);
        columna.add(filtros, BorderLayout.NORTH);
        columna.setPreferredSize(new Dimension(310, 10));
        p.add(columna, BorderLayout.WEST);
        grafica.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        p.add(grafica, BorderLayout.CENTER);
        return p;
    }

    private JButton botonActualizar() {
        JButton b = new JButton("Actualizar gráfica");
        b.addActionListener(e -> actualizarVisible());
        return b;
    }

    private void alCambiar(JComponent... componentes) {
        for (JComponent c : componentes) {
            if (c instanceof javax.swing.AbstractButton) ((javax.swing.AbstractButton) c).addActionListener(e -> actualizarVisible());
            else if (c instanceof javax.swing.JComboBox) ((javax.swing.JComboBox<?>) c).addActionListener(e -> actualizarVisible());
            else if (c instanceof JTextField) ((JTextField) c).addActionListener(e -> actualizarVisible());
            else if (c instanceof JList) ((JList<?>) c).addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) actualizarVisible(); });
        }
    }

    private static JPanel fila(JComponent... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        for (JComponent c : cs) p.add(c);
        return p;
    }

    // ================================================================ FILTROS
    private JComponent filtrosPastel() {
        ButtonGroup g = new ButtonGroup();
        g.add(pastelEquipo); g.add(pastelJugador);
        pastelTipo.setOpciones(Arrays.asList(TipoPartido.values()));
        pastelDisciplina.addActionListener(e -> cargarSociosDe(pastelDisciplina.getSeleccionOpcional(), pastelSocio));
        alCambiar(pastelEquipo, pastelJugador, pastelEquipoSel, pastelTipo, pastelSocio, pastelDesde, pastelHasta);
        return new Formulario().completo(Estilo.ayuda("Distribución de victorias, empates y derrotas en la temporada (rango de fechas)."))
                .completo(fila(pastelEquipo, pastelJugador))
                .campo("Equipo:", pastelEquipoSel).campo("Competencia:", pastelTipo)
                .campo("Disciplina:", pastelDisciplina).campo("Jugador:", pastelSocio)
                .campo("Desde:", pastelDesde).campo("Hasta:", pastelHasta)
                .botones(botonActualizar());
    }

    private JComponent filtrosBarras() {
        ButtonGroup g = new ButtonGroup();
        g.add(barrasJugadores); g.add(barrasIngresos);
        barrasTipo.setOpciones(Arrays.asList(TipoPartido.values()));
        barrasEquipo.addActionListener(e -> {
            Equipo eq = barrasEquipo.getSeleccionOpcional();
            barrasEstadistica.setOpciones(eq == null ? new ArrayList<>() : AnaliticaClub.estadisticasDisponibles(eq.getDeporte()));
        });
        alCambiar(barrasJugadores, barrasIngresos, barrasEstadistica, barrasTipo, barrasDesde, barrasHasta, ingresosInicio);
        for (JCheckBox c : rubros) alCambiar(c);
        return new Formulario().completo(fila(barrasJugadores)).campo("Equipo:", barrasEquipo).campo("Estadística:", barrasEstadistica)
                .campo("Competencia:", barrasTipo).campo("Desde:", barrasDesde).campo("Hasta:", barrasHasta)
                .completo(fila(barrasIngresos)).campo("Primer día:", ingresosInicio)
                .completo(fila(rubros))
                .completo(Estilo.ayuda("Ingresos netos: sin IVA, sin impuesto al consumo y sin propinas."))
                .botones(botonActualizar());
    }

    private JComponent filtrosLineas() {
        ButtonGroup g = new ButtonGroup();
        g.add(lineasRanking); g.add(lineasAsistencia);
        lineasSocios.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        lineasSocios.setCellRenderer((l, s, i, sel, foco) -> etiquetaLista(s.getNombre(), sel));
        lineasEquipos.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        lineasEquipos.setCellRenderer((l, e, i, sel, foco) -> etiquetaLista(e.getNombre(), sel));
        lineasDisciplina.addActionListener(e -> {
            List<Socio> socios = sociosDe(lineasDisciplina.getSeleccionOpcional());
            lineasSocios.setListData(socios.toArray(new Socio[0]));
            if (!socios.isEmpty()) lineasSocios.setSelectedIndex(0);
        });
        alCambiar(lineasRanking, lineasAsistencia, lineasSocios, lineasEquipos, lineasDesde, lineasHasta);
        JScrollPane s1 = new JScrollPane(lineasSocios), s2 = new JScrollPane(lineasEquipos);
        s1.setPreferredSize(new Dimension(200, 110));
        s2.setPreferredSize(new Dimension(200, 70));
        return new Formulario().completo(fila(lineasRanking)).campo("Disciplina:", lineasDisciplina).campo("Jugadores:", s1)
                .completo(fila(lineasAsistencia)).campo("Equipos:", s2)
                .campo("Desde:", lineasDesde).campo("Hasta:", lineasHasta)
                .completo(Estilo.ayuda("Use Ctrl+clic para comparar varios jugadores o equipos."))
                .botones(botonActualizar());
    }

    private JComponent filtrosMapa() {
        alCambiar(mapaInstalaciones, mapaDesde, mapaHasta);
        mapaResumen.setFont(Estilo.NORMAL);
        return new Formulario()
                .completo(Estilo.ayuda("¿Cuándo se usa más el club? Horas reservadas o en entrenamiento por día y franja horaria. "
                        + "Sirve para planear turnos, mantenimientos y nuevas academias."))
                .campo("Instalaciones:", mapaInstalaciones).campo("Desde:", mapaDesde).campo("Hasta:", mapaHasta)
                .botones(botonActualizar()).completo(mapaResumen);
    }

    private static JLabel etiquetaLista(String texto, boolean seleccionado) {
        JLabel l = new JLabel(texto);
        l.setOpaque(true);
        l.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        l.setBackground(seleccionado ? Estilo.PRIMARIO : Color.WHITE);
        l.setForeground(seleccionado ? Color.WHITE : Estilo.TEXTO);
        return l;
    }

    private static List<Socio> sociosDe(DisciplinaIndividual d) {
        List<Socio> socios = new ArrayList<>();
        if (d != null) for (InscripcionDisciplina i : d.getInscripciones()) if (i.isActiva()) socios.add(i.getSocio());
        return socios;
    }

    private void cargarSociosDe(DisciplinaIndividual d, Selector<Socio> selector) { selector.setOpciones(sociosDe(d)); }

    // ================================================================ ACTUALIZACIÓN
    @Override
    public void refrescar() {
        List<Equipo> equipos = sistema().getEquipos();
        pastelEquipoSel.setOpciones(equipos);
        barrasEquipo.setOpciones(equipos);
        lineasEquipos.setListData(equipos.toArray(new Equipo[0]));
        if (lineasEquipos.getSelectedIndex() < 0 && !equipos.isEmpty()) lineasEquipos.setSelectedIndex(0);
        pastelDisciplina.setOpciones(sistema().getDisciplinas());
        lineasDisciplina.setOpciones(sistema().getDisciplinas());
        List<Object> inst = new ArrayList<>();
        inst.add(TODAS);
        inst.addAll(sistema().getDisciplinas());
        mapaInstalaciones.setOpciones(inst);
        actualizarVisible();
    }

    private void actualizarVisible() {
        if (!construido) return;
        AnaliticaClub analitica = new AnaliticaClub(sistema());
        switch (pestanas.getSelectedIndex()) {
            case 0: consultar(() -> actualizarPastel(analitica)); break;
            case 1: consultar(() -> actualizarBarras(analitica)); break;
            case 2: consultar(() -> actualizarLineas(analitica)); break;
            default: consultar(() -> actualizarMapa(analitica)); break;
        }
    }

    private void actualizarPastel(AnaliticaClub analitica) {
        LocalDate desde = Campos.leerFechaOpcional(pastelDesde, "Desde"), hasta = Campos.leerFechaOpcional(pastelHasta, "Hasta");
        ConteoResultados c;
        String titulo;
        if (pastelEquipo.isSelected()) {
            Equipo e = pastelEquipoSel.getSeleccion();
            c = analitica.resultadosEquipo(e, pastelTipo.getSeleccion(), desde, hasta);
            titulo = "Resultados de " + e.getNombre();
        } else {
            Socio s = pastelSocio.getSeleccion();
            c = analitica.resultadosJugador(s, pastelDisciplina.getSeleccion(), desde, hasta);
            titulo = "Resultados de " + s.getNombre() + " en " + Textos.disciplina(pastelDisciplina.getSeleccion());
        }
        Map<String, Double> datos = new LinkedHashMap<>();
        datos.put("Victorias", (double) c.getVictorias());
        datos.put("Empates", (double) c.getEmpates());
        datos.put("Derrotas", (double) c.getDerrotas());
        pastel.setTitulo(titulo, c.getTotal() + " partidos con resultado" + rango(desde, hasta));
        pastel.setDatos(datos, Arrays.asList(Estilo.SERIES[0], Estilo.SERIES[2], Estilo.SERIES[1]));
    }

    private void actualizarBarras(AnaliticaClub analitica) {
        if (barrasJugadores.isSelected()) {
            Equipo e = barrasEquipo.getSeleccion();
            String est = barrasEstadistica.getSeleccion();
            LocalDate desde = Campos.leerFechaOpcional(barrasDesde, "Desde"), hasta = Campos.leerFechaOpcional(barrasHasta, "Hasta");
            Map<String, Integer> porJugador = analitica.estadisticaPorJugador(e, est, barrasTipo.getSeleccion(), desde, hasta);
            List<String> nombres = new ArrayList<>();
            double[] valores = new double[porJugador.size()];
            int i = 0;
            for (Map.Entry<String, Integer> x : porJugador.entrySet()) { nombres.add(primerNombre(x.getKey())); valores[i++] = x.getValue(); }
            Map<String, double[]> serie = new LinkedHashMap<>();
            serie.put(est, valores);
            barras.setTitulo(est + " por jugador · " + e.getNombre(), barrasTipo.getSeleccion() + rango(desde, hasta));
            barras.setDatos(nombres, serie, est.toLowerCase());
        } else {
            LocalDate inicio = Campos.leerFecha(ingresosInicio, "el primer día");
            Map<String, double[]> todos = analitica.ingresosPorRubro(inicio, 5);
            String[] nombres = { "Tienda", "Cafetería", "Mensualidades" };
            Map<String, double[]> series = new LinkedHashMap<>();
            int k = 0;
            for (double[] v : todos.values()) { if (rubros[k].isSelected()) series.put(nombres[k], v); k++; }
            if (series.isEmpty()) throw new IllegalArgumentException("Seleccione al menos un rubro.");
            List<String> dias = new ArrayList<>();
            for (int d = 0; d < 5; d++) {
                LocalDate f = inicio.plusDays(d);
                dias.add(f.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("es")) + " " + f.getDayOfMonth());
            }
            double total = 0;
            for (double[] v : series.values()) for (double x : v) total += x;
            barras.setTitulo("Ingresos netos por rubro", inicio + " a " + inicio.plusDays(4) + " · total " + Textos.pesos(total));
            barras.setDatos(dias, series, "pesos");
        }
    }

    private void actualizarLineas(AnaliticaClub analitica) {
        LocalDate desde = Campos.leerFechaOpcional(lineasDesde, "Desde"), hasta = Campos.leerFechaOpcional(lineasHasta, "Hasta");
        Map<String, List<Punto>> series = new LinkedHashMap<>();
        if (lineasRanking.isSelected()) {
            DisciplinaIndividual d = lineasDisciplina.getSeleccion();
            if (lineasSocios.getSelectedValuesList().isEmpty()) throw new IllegalArgumentException("Seleccione al menos un jugador.");
            for (Socio s : lineasSocios.getSelectedValuesList()) series.put(s.getNombre(), analitica.evolucionRanking(s, d, desde, hasta));
            lineas.setTitulo("Evolución del ranking ELO en " + Textos.disciplina(d), "Un punto por día con partidos" + rango(desde, hasta));
            lineas.setDatos(series, "ELO", false, null);
        } else {
            if (lineasEquipos.getSelectedValuesList().isEmpty()) throw new IllegalArgumentException("Seleccione al menos un equipo.");
            for (Equipo e : lineasEquipos.getSelectedValuesList()) series.put(e.getNombre(), analitica.asistenciaSemanal(e, desde, hasta));
            lineas.setTitulo("Asistencia semanal a entrenamientos", "Porcentaje de convocados que asistieron (semana desde el lunes)" + rango(desde, hasta));
            lineas.setDatos(series, "%", true, 100.0);
        }
    }

    private void actualizarMapa(AnaliticaClub analitica) {
        LocalDate desde = Campos.leerFechaOpcional(mapaDesde, "Desde"), hasta = Campos.leerFechaOpcional(mapaHasta, "Hasta");
        Object sel = mapaInstalaciones.getSeleccion();
        DisciplinaIndividual d = sel instanceof DisciplinaIndividual ? (DisciplinaIndividual) sel : null;
        int[][] porDiaHora = analitica.ocupacionInstalaciones(d, desde, hasta);
        // El mapa se dibuja con las franjas horarias como filas y los días como columnas.
        int horas = AnaliticaClub.HORA_CIERRE - AnaliticaClub.HORA_APERTURA;
        String[] filas = new String[horas];
        int[][] valores = new int[horas][6];
        int mejor = -1, mejorDia = 0, mejorHora = 0;
        for (int h = 0; h < horas; h++) {
            filas[h] = String.format("%02d:00", AnaliticaClub.HORA_APERTURA + h);
            for (int dia = 0; dia < 6; dia++) {
                valores[h][dia] = porDiaHora[dia][h];
                if (porDiaHora[dia][h] > mejor) { mejor = porDiaHora[dia][h]; mejorDia = dia; mejorHora = h; }
            }
        }
        String[] dias = new String[6];
        for (int k = 0; k < 6; k++) dias[k] = DayOfWeek.of(k + 1).getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("es"));
        mapa.setTitulo("Ocupación de " + (d == null ? "todas las instalaciones" : "las instalaciones de " + Textos.disciplina(d)),
                "Horas reservadas o en entrenamiento" + rango(desde, hasta));
        mapa.setDatos(filas, dias, valores, "h");
        mapaResumen.setText(mejor <= 0 ? " " : "<html>Franja más ocupada: <b>" + DayOfWeek.of(mejorDia + 1).getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"))
                + " " + filas[mejorHora] + "</b> (" + mejor + " h)</html>");
    }

    private static String primerNombre(String nombre) {
        String[] p = nombre.split(" ");
        return p.length > 1 ? p[0] + " " + p[1].charAt(0) + "." : nombre;
    }

    private static String rango(LocalDate desde, LocalDate hasta) {
        if (desde == null && hasta == null) return "";
        return " · " + (desde == null ? "inicio" : desde) + " a " + (hasta == null ? "hoy" : hasta);
    }
}
