package club.interfaz.empleado;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Dialogos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.Selector;
import club.interfaz.comun.TablaEditable;
import club.interfaz.comun.Textos;
import club.modelo.Reloj;
import club.modelo.competencias.Competencia;
import club.modelo.competencias.EquipoCompetencia;
import club.modelo.competencias.FormatoPorFases;
import club.modelo.competencias.PartidoCompetencia;
import club.modelo.deportesconjunto.Baloncesto;
import club.modelo.deportesconjunto.DeporteConjunto;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesconjunto.EstadisticaJugadorBaloncesto;
import club.modelo.deportesconjunto.EstadisticaJugadorFutbol;
import club.modelo.deportesconjunto.EstadisticaJugadorPartido;
import club.modelo.deportesconjunto.EstadisticaJugadorVoleibol;
import club.modelo.deportesconjunto.Futbol;
import club.modelo.deportesconjunto.InscripcionEquipo;
import club.modelo.deportesconjunto.PartidoInterno;
import club.modelo.usuarios.Entrenador;
import club.modelo.usuarios.Socio;

/**
 * Partidos de equipos para el entrenador: programar un partido interno (HU-T04), definir la alineación de un
 * partido interno u oficial (HU-T05), registrar el resultado de un interno con estadísticas y tarjetas
 * (HU-T06 a T08) y el resultado de un partido oficial a su cargo (HU-T09).
 */
public class PanelPartidos extends PanelSeccion {
    private static final long serialVersionUID = 1L;

    // Programar
    private final Selector<Equipo> local = new Selector<>("el equipo local", Textos::equipo);
    private final Selector<Equipo> visitante = new Selector<>("el equipo visitante", Textos::equipo);
    private final JTextField fecha = Campos.fecha(Reloj.ahora().toLocalDate().plusDays(3)), hora = Campos.hora("09:00");

    // Alineación (partido interno u oficial)
    private final Selector<Object> partidoAlineacion = new Selector<>("un partido", PanelPartidos::etiqueta);
    private final Selector<Equipo> equipoAlineacion = new Selector<>("un equipo", Equipo::getNombre);
    private final TablaEditable<Socio> alineacion = new TablaEditable<>("Jugador", new String[] { "Alinear" }, new boolean[] { true });

    // Resultado interno y oficial
    private final Selector<PartidoInterno> interno = new Selector<>("un partido interno disputado", PanelPartidos::etiqueta);
    private final JSpinner golesLocal = Campos.entero(0, 0, 999), golesVisitante = Campos.entero(0, 0, 999);
    private final JScrollPane statsInterno = new JScrollPane();
    private TablaEditable<Socio> tablaInterno;
    private final Selector<PartidoCompetencia> oficial = new Selector<>("un partido oficial a su cargo", PanelPartidos::etiqueta);
    private final JSpinner marcadorLocal = Campos.entero(0, 0, 999), marcadorVisitante = Campos.entero(0, 0, 999);
    private final Selector<EquipoCompetencia> avanza = new Selector<>("quién avanza", EquipoCompetencia::getNombre);
    private final JScrollPane statsOficial = new JScrollPane();
    private TablaEditable<Socio> tablaOficial;

    public PanelPartidos(VentanaPrincipal ventana) {
        super(ventana, "Partidos de equipos", "Los partidos internos se juegan entre equipos del club del mismo deporte y categoría. Las estadísticas solo se registran a jugadores alineados.");
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Programar partido interno", programar());
        pestanas.addTab("Alineación", alinear());
        pestanas.addTab("Resultado de partido interno", resultadoInterno());
        pestanas.addTab("Resultado de partido oficial", resultadoOficial());
        add(pestanas, BorderLayout.CENTER);
    }

    private Entrenador entrenador() { return (Entrenador) usuario(); }

    private static String etiqueta(Object x) {
        if (x instanceof PartidoInterno) {
            PartidoInterno p = (PartidoInterno) x;
            return "Interno · " + p.getEquipoLocal().getNombre() + " vs " + p.getEquipoVisitante().getNombre() + " · " + p.getFechaHora().toString().replace('T', ' ');
        }
        PartidoCompetencia p = (PartidoCompetencia) x;
        return p.getCompetencia().getNombre() + " · " + Textos.equiposDe(p) + " · " + p.getFecha() + (p.getEscenario() == null ? "" : " · " + p.getEscenario());
    }

    private static JPanel envolver(java.awt.Component arriba, java.awt.Component centro, java.awt.Component abajo) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        if (arriba != null) p.add(arriba, BorderLayout.NORTH);
        if (centro != null) p.add(centro, BorderLayout.CENTER);
        if (abajo != null) p.add(abajo, BorderLayout.SOUTH);
        return p;
    }

    private JPanel programar() {
        local.addActionListener(e -> cargarRivales());
        JButton b = Estilo.botonPrincipal("Programar partido");
        b.addActionListener(e -> ejecutar(() -> entrenador().programarPartidoInterno(local.getSeleccion(), visitante.getSeleccion(),
                Campos.leerFechaHora(fecha, hora, "el partido")), "Partido interno programado. Ahora defina la alineación de cada equipo."));
        return envolver(new Formulario().campo("Equipo local:", local).campo("Equipo visitante:", visitante)
                .campo("Fecha (AAAA-MM-DD):", fecha).campo("Hora (HH:mm):", hora).botones(b), null, null);
    }

    private JPanel alinear() {
        partidoAlineacion.addActionListener(e -> cargarEquiposAlineacion());
        equipoAlineacion.addActionListener(e -> cargarJugadoresAlineacion());
        JButton b = Estilo.botonPrincipal("Guardar alineación");
        b.addActionListener(e -> ejecutar(this::guardarAlineacion, "Alineación registrada."));
        return envolver(new Formulario().campo("Partido:", partidoAlineacion).campo("Equipo del club:", equipoAlineacion),
                new JScrollPane(alineacion.getTabla()),
                new Formulario().completo(Estilo.ayuda("Marque los jugadores que juegan. Los suspendidos aparecen marcados con [suspendido] y la lógica los rechaza.")).botones(b));
    }

    private JPanel resultadoInterno() {
        interno.addActionListener(e -> {
            PartidoInterno p = interno.getSeleccionOpcional();
            List<Socio> alineados = new ArrayList<>();
            if (p != null) { alineados.addAll(p.getAlineacion(p.getEquipoLocal())); alineados.addAll(p.getAlineacion(p.getEquipoVisitante())); }
            tablaInterno = tablaEstadisticas(p == null ? null : p.getEquipoLocal().getDeporte(), alineados);
            statsInterno.setViewportView(tablaInterno == null ? null : tablaInterno.getTabla());
        });
        statsInterno.setBorder(Estilo.grupo("Estadísticas de los jugadores alineados (deje en 0 a quien no registró nada)"));
        JButton b = Estilo.botonPrincipal("Registrar resultado");
        b.addActionListener(e -> ejecutar(() -> {
            PartidoInterno p = interno.getSeleccion();
            DeporteConjunto deporte = p.getEquipoLocal().getDeporte();
            entrenador().registrarResultadoInterno(p, Campos.leerEntero(golesLocal), Campos.leerEntero(golesVisitante), leerEstadisticas(tablaInterno, deporte));
            List<String> suspendidos = new ArrayList<>();
            for (Socio s : tablaInterno.getFilas()) if (s.tieneSancionVigente()) suspendidos.add(s.getNombre());
            Dialogos.info(this, "Partido registrado: " + p.getMarcadorFinal() + (suspendidos.isEmpty() ? "" : "\nQuedan suspendidos: " + String.join(", ", suspendidos)));
        }, null));
        return envolver(new Formulario().campo("Partido (ya disputado, programado por usted):", interno)
                .campo("Marcador local:", golesLocal).campo("Marcador visitante:", golesVisitante), statsInterno, new Formulario().botones(b));
    }

    private JPanel resultadoOficial() {
        oficial.addActionListener(e -> {
            PartidoCompetencia p = oficial.getSeleccionOpcional();
            List<Socio> jugadores = new ArrayList<>();
            if (p != null) for (EquipoCompetencia eq : p.getEquipos()) jugadores.addAll(p.getAlineacion(eq));
            tablaOficial = tablaEstadisticas(p == null ? null : p.getCompetencia().getDeporte(), jugadores);
            statsOficial.setViewportView(tablaOficial == null ? null : tablaOficial.getTabla());
            avanza.setOpciones(p == null ? new ArrayList<>() : p.getEquipos());
        });
        statsOficial.setBorder(Estilo.grupo("Estadísticas de los jugadores alineados"));
        JButton b = Estilo.botonPrincipal("Registrar resultado oficial");
        b.addActionListener(e -> ejecutar(() -> {
            PartidoCompetencia p = oficial.getSeleccion();
            Competencia c = p.getCompetencia();
            List<EstadisticaJugadorPartido> stats = leerEstadisticas(tablaOficial, c.getDeporte());
            int l = Campos.leerEntero(marcadorLocal), v = Campos.leerEntero(marcadorVisitante);
            entrenador().registrarResultadoOficial(p, l, v);
            for (EstadisticaJugadorPartido s : stats) p.agregarEstadistica(s);
            if (l == v && p.getGrupo() == null && c.getFormato() instanceof FormatoPorFases) p.resolverEmpate(avanza.getSeleccion());
        }, "Resultado oficial registrado; la tabla de posiciones se actualizó."));
        return envolver(new Formulario().campo("Partido a su cargo:", oficial).campo("Marcador local:", marcadorLocal)
                .campo("Marcador visitante:", marcadorVisitante).campo("Si empatan en eliminación, avanza:", avanza), statsOficial, new Formulario().botones(b));
    }

    /** Columnas de estadísticas según el deporte (en fútbol incluye las tarjetas, HU-T08). */
    private static TablaEditable<Socio> tablaEstadisticas(DeporteConjunto deporte, List<Socio> jugadores) {
        if (deporte == null) return null;
        String[] cols = deporte instanceof Futbol ? new String[] { "Goles", "Asistencias", "Amarillas", "Rojas" }
                : deporte instanceof Baloncesto ? new String[] { "Puntos", "Rebotes" } : new String[] { "Aces", "Bloqueos" };
        TablaEditable<Socio> t = new TablaEditable<>("Jugador", cols, new boolean[cols.length]);
        t.setFilas(jugadores, Socio::getNombre);
        return t;
    }

    private static List<EstadisticaJugadorPartido> leerEstadisticas(TablaEditable<Socio> t, DeporteConjunto deporte) {
        List<EstadisticaJugadorPartido> stats = new ArrayList<>();
        if (t == null) return stats;
        t.terminarEdicion();
        for (int k = 0; k < t.getFilas().size(); k++) {
            Socio s = t.getFilas().get(k);
            if (deporte instanceof Futbol) {
                int g = t.entero(k, 1), a = t.entero(k, 2), am = t.entero(k, 3), r = t.entero(k, 4);
                if (g + a + am + r > 0) stats.add(new EstadisticaJugadorFutbol(s, g, a, am, r));
            } else if (deporte instanceof Baloncesto) {
                int p = t.entero(k, 1), r = t.entero(k, 2);
                if (p + r > 0) stats.add(new EstadisticaJugadorBaloncesto(s, p, r));
            } else {
                int a = t.entero(k, 1), b = t.entero(k, 2);
                if (a + b > 0) stats.add(new EstadisticaJugadorVoleibol(s, a, b));
            }
        }
        return stats;
    }

    private void cargarRivales() {
        Equipo a = local.getSeleccionOpcional();
        List<Equipo> rivales = new ArrayList<>();
        if (a != null)
            for (Equipo e : sistema().getEquiposActivos())
                if (e != a && e.getDeporte() == a.getDeporte() && e.getCategoria() == a.getCategoria()) rivales.add(e);
        visitante.setOpciones(rivales);
    }

    private void cargarEquiposAlineacion() {
        Object p = partidoAlineacion.getSeleccionOpcional();
        List<Equipo> equipos = new ArrayList<>();
        if (p instanceof PartidoInterno) { equipos.add(((PartidoInterno) p).getEquipoLocal()); equipos.add(((PartidoInterno) p).getEquipoVisitante()); }
        else if (p instanceof PartidoCompetencia) for (EquipoCompetencia e : ((PartidoCompetencia) p).getEquipos()) if (e instanceof Equipo) equipos.add((Equipo) e);
        equipoAlineacion.setOpciones(equipos);
        cargarJugadoresAlineacion();
    }

    private void cargarJugadoresAlineacion() {
        Equipo e = equipoAlineacion.getSeleccionOpcional();
        List<Socio> jugadores = new ArrayList<>();
        if (e != null) for (InscripcionEquipo i : e.getInscripcionesActivas()) jugadores.add(i.getSocio());
        alineacion.setFilas(jugadores, s -> s.getNombre() + (s.tieneSancionVigente() ? " [suspendido]" : ""));
        Object p = partidoAlineacion.getSeleccionOpcional();
        List<Socio> actual = new ArrayList<>();
        if (e != null && p instanceof PartidoInterno) actual = ((PartidoInterno) p).getAlineacion(e);
        else if (e != null && p instanceof PartidoCompetencia) actual = ((PartidoCompetencia) p).getAlineacion(e);
        for (int k = 0; k < jugadores.size(); k++) alineacion.marcar(k, 1, actual.contains(jugadores.get(k)));
    }

    private void guardarAlineacion() {
        alineacion.terminarEdicion();
        List<Socio> elegidos = new ArrayList<>();
        for (int k = 0; k < alineacion.getFilas().size(); k++) if (alineacion.marcada(k, 1)) elegidos.add(alineacion.getFilas().get(k));
        Object p = partidoAlineacion.getSeleccion();
        Equipo e = equipoAlineacion.getSeleccion();
        if (p instanceof PartidoInterno) ((PartidoInterno) p).definirAlineacion(e, elegidos);
        else ((PartidoCompetencia) p).definirAlineacion(e, elegidos);
    }

    @Override
    public void refrescar() {
        local.setOpciones(sistema().getEquiposActivos());
        cargarRivales();
        List<Object> pendientes = new ArrayList<>();
        List<PartidoInterno> disputados = new ArrayList<>();
        for (Equipo e : sistema().getEquiposActivos())
            for (PartidoInterno p : e.getPartidosInternos())
                if (!p.isFinalizado() && !pendientes.contains(p)) {
                    pendientes.add(p);
                    if (p.getEntrenador() == entrenador() && !p.getFechaHora().isAfter(Reloj.ahora())) disputados.add(p);
                }
        List<PartidoCompetencia> aCargo = new ArrayList<>();
        for (Competencia c : sistema().getCompetencias())
            for (PartidoCompetencia p : c.getPartidos())
                if (p.isProgramado() && !p.isFinalizado()) {
                    pendientes.add(p);
                    if (p.getEntrenadorResponsable() == entrenador()) aCargo.add(p);
                }
        partidoAlineacion.setOpciones(pendientes);
        cargarEquiposAlineacion();
        interno.setOpciones(disputados);
        oficial.setOpciones(aCargo);
    }
}
