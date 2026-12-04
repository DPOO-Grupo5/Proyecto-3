package club.interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.interfaz.comun.Textos;
import club.modelo.Reloj;
import club.modelo.competencias.Competencia;
import club.modelo.competencias.EquipoCompetencia;
import club.modelo.competencias.FaseEliminacion;
import club.modelo.competencias.FaseGrupos;
import club.modelo.competencias.Formato;
import club.modelo.competencias.FormatoLiga;
import club.modelo.competencias.FormatoPorFases;
import club.modelo.competencias.Grupo;
import club.modelo.competencias.InstitucionRival;
import club.modelo.competencias.PartidoCompetencia;
import club.modelo.competencias.ReglaBaloncesto;
import club.modelo.competencias.ReglaFutbol;
import club.modelo.competencias.ReglaPuntuacion;
import club.modelo.competencias.ReglaVoleibol;
import club.modelo.deportesconjunto.Baloncesto;
import club.modelo.deportesconjunto.DeporteConjunto;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesconjunto.Futbol;
import club.modelo.deportesconjunto.InscripcionEquipo;
import club.modelo.usuarios.Administrador;
import club.modelo.usuarios.Entrenador;
import club.modelo.usuarios.Socio;

/**
 * Gestión de competencias externas: registrar una competencia (HU-A17), inscribir equipos del club con su nómina
 * o instituciones rivales (HU-A18), generar el calendario y la fase de eliminación, y dar el visto bueno a los
 * partidos oficiales con fecha, escenario y entrenador responsable (HU-A19).
 */
public class PanelCompetenciasAdmin extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    // Registrar
    private final JTextField nombre = new JTextField(16), organizador = new JTextField(16), temporada = new JTextField(6);
    private final Selector<String> deporte = new Selector<>("un deporte", s -> s), categoria = new Selector<>("una categoría", s -> s);
    private final JRadioButton liga = new JRadioButton("Liga (todos contra todos)", true), fases = new JRadioButton("Grupos + eliminación directa");
    private final JSpinner grupos = Campos.entero(2, 1, 16), porGrupo = Campos.entero(4, 2, 16);
    // Inscribir
    private final Selector<Competencia> competencia = new Selector<>("una competencia", c -> c.getNombre() + " " + c.getTemporada() + " (" + c.getDeporte().getNombre() + ", " + c.getCategoria().getNombre() + ")");
    private final Selector<Equipo> equipo = new Selector<>("un equipo elegible", Textos::equipo);
    private final JList<Socio> nomina = new JList<>();
    private final JTextField rival = new JTextField(16);
    // Calendario y visto bueno
    private final Selector<Competencia> competenciaCal = new Selector<>("una competencia", c -> c.getNombre() + " " + c.getTemporada());
    private final ModeloTabla<PartidoCompetencia> partidos = new ModeloTabla<PartidoCompetencia>()
            .columna("Partido", Textos::equiposDe)
            .columna("Estado", p -> p.isFinalizado() ? "finalizado " + p.getMarcador() : p.isProgramado() ? "programado" : "propuesto")
            .columna("Fecha", p -> p.getFecha() == null ? "-" : p.getFecha().toString())
            .columna("Escenario", p -> p.getEscenario() == null ? "-" : p.getEscenario())
            .columna("Responsable", p -> p.getEntrenadorResponsable() == null ? "-" : p.getEntrenadorResponsable().getNombre());
    private final JTable tablaPartidos = partidos.crearTabla();
    private final JTextField fecha = Campos.fecha(Reloj.ahora().toLocalDate().plusDays(7)), escenario = new JTextField(16);
    private final Selector<Entrenador> responsable = new Selector<>("un entrenador responsable", Textos::persona);
    private final JSpinner clasificados = Campos.entero(2, 1, 8);

    public PanelCompetenciasAdmin(VentanaPrincipal ventana) {
        super(ventana, "Gestión de competencias", "Competencias externas (ASCUN, Torneo de los Cerros…). El calendario se genera automáticamente; cada partido necesita su visto bueno.");
        deporte.setOpciones(Arrays.asList("Fútbol", "Baloncesto", "Voleibol"));
        categoria.setOpciones(Arrays.asList("Sub-13", "Sub-15", "Sub-17", "Mayores"));
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Registrar competencia", registrar());
        pestanas.addTab("Inscribir equipos", inscribir());
        pestanas.addTab("Calendario y visto bueno", calendario());
        add(pestanas, BorderLayout.CENTER);
    }

    private Administrador admin() { return (Administrador) usuario(); }

    private static JPanel arriba(java.awt.Component c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        p.add(c, BorderLayout.NORTH);
        return p;
    }

    private JPanel registrar() {
        ButtonGroup g = new ButtonGroup();
        g.add(liga); g.add(fases);
        JButton b = Estilo.botonPrincipal("Registrar competencia");
        b.addActionListener(e -> ejecutar(() -> {
            DeporteConjunto d = sistema().obtenerDeporte(deporte.getSeleccion());
            String n = Campos.leerTexto(nombre, "el nombre");
            admin().crearCompetencia(n, Campos.leerTexto(organizador, "el organizador"), Campos.leerTexto(temporada, "la temporada"), d,
                    sistema().obtenerCategoria(categoria.getSeleccion()), formato(n, d), sistema());
        }, "Competencia registrada. Ahora inscriba los equipos."));
        JPanel formato = new JPanel();
        formato.setOpaque(false);
        formato.add(liga);
        formato.add(fases);
        return arriba(new Formulario().campo("Nombre:", nombre).campo("Organizador:", organizador).campo("Temporada:", temporada)
                .campo("Deporte:", deporte).campo("Categoría:", categoria).campo("Formato:", formato)
                .campo("Número de grupos (fases):", grupos).campo("Equipos por grupo (fases):", porGrupo).botones(b));
    }

    private Formato formato(String n, DeporteConjunto d) {
        ReglaPuntuacion regla = d instanceof Futbol ? new ReglaFutbol(3, 0) : d instanceof Baloncesto ? new ReglaBaloncesto(2, 0) : new ReglaVoleibol(2, 0);
        if (liga.isSelected()) return new FormatoLiga(n, regla);
        FormatoPorFases f = new FormatoPorFases(n);
        FaseGrupos fg = new FaseGrupos(regla);
        for (int i = 0; i < Campos.leerEntero(grupos); i++) fg.getGrupos().add(new Grupo("Grupo " + (char) ('A' + i), Campos.leerEntero(porGrupo)));
        f.setFaseGrupos(fg);
        f.setFaseEliminacion(new FaseEliminacion());
        return f;
    }

    private JPanel inscribir() {
        competencia.addActionListener(e -> cargarElegibles());
        equipo.addActionListener(e -> cargarNomina());
        nomina.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        nomina.setCellRenderer((l, s, i, sel, foco) -> {
            JLabel x = new JLabel(s.getNombre() + (s.tieneSancionVigente() ? " [suspendido]" : ""));
            x.setOpaque(true);
            x.setBackground(sel ? Estilo.PRIMARIO : java.awt.Color.WHITE);
            x.setForeground(sel ? java.awt.Color.WHITE : Estilo.TEXTO);
            return x;
        });
        JScrollPane sc = new JScrollPane(nomina);
        sc.setPreferredSize(new Dimension(260, 150));
        JButton b = Estilo.botonPrincipal("Inscribir equipo con la nómina seleccionada");
        b.addActionListener(e -> ejecutar(() -> competencia.getSeleccion().inscribirEquipoConNomina(equipo.getSeleccion(), nomina.getSelectedValuesList()),
                "Equipo inscrito con su nómina."));
        JButton r = new JButton("Agregar institución rival");
        r.addActionListener(e -> ejecutar(() -> {
            Competencia c = competencia.getSeleccion();
            String n = Campos.leerTexto(rival, "el nombre de la institución");
            EquipoCompetencia existente = null;
            for (EquipoCompetencia x : c.getEquipos()) if (x instanceof InstitucionRival && x.getNombre().equalsIgnoreCase(n)) existente = x;
            c.agregarEquipo(existente != null ? existente : new InstitucionRival(n));
        }, "Institución agregada a la competencia."));
        return arriba(new Formulario().campo("Competencia:", competencia).campo("Equipo del club:", equipo).campo("Nómina (Ctrl+clic):", sc)
                .completo(Estilo.ayuda("El mínimo de jugadores habilitados descuenta a los suspendidos; si faltan, la lógica indica cuántos.")).botones(b)
                .campo("Institución rival:", rival).botones(r));
    }

    private JPanel calendario() {
        competenciaCal.addActionListener(e -> mostrarPartidos());
        JButton generar = new JButton("Generar calendario");
        generar.addActionListener(e -> ejecutar(() -> competenciaCal.getSeleccion().generarCalendario(), "Calendario generado: los partidos quedan propuestos."));
        JButton eliminacion = new JButton("Generar fase de eliminación");
        eliminacion.addActionListener(e -> ejecutar(() -> competenciaCal.getSeleccion().generarFaseEliminacion(Campos.leerEntero(clasificados)), "Fase de eliminación generada."));
        JButton avanzar = new JButton("Avanzar ronda de eliminación");
        avanzar.addActionListener(e -> ejecutar(() -> competenciaCal.getSeleccion().avanzarFaseEliminacion(), "Siguiente ronda generada."));
        JButton visto = Estilo.botonPrincipal("Dar visto bueno al partido seleccionado");
        visto.addActionListener(e -> ejecutar(() -> admin().programarPartidoOficial(partidos.seleccion(tablaPartidos, "un partido"),
                Campos.leerFecha(fecha, "la fecha"), Campos.leerTexto(escenario, "el escenario"), responsable.getSeleccion()),
                "Partido programado; el entrenador responsable podrá registrar el resultado."));
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        p.add(new Formulario().campo("Competencia:", competenciaCal).campo("Clasificados por grupo:", clasificados).botones(generar, eliminacion, avanzar), BorderLayout.NORTH);
        p.add(new JScrollPane(tablaPartidos), BorderLayout.CENTER);
        p.add(new Formulario().campo("Fecha (AAAA-MM-DD):", fecha).campo("Escenario:", escenario).campo("Entrenador responsable:", responsable).botones(visto), BorderLayout.SOUTH);
        return p;
    }

    private void cargarElegibles() {
        Competencia c = competencia.getSeleccionOpcional();
        List<Equipo> elegibles = new ArrayList<>();
        if (c != null)
            for (Equipo e : sistema().getEquiposActivos())
                if (e.getDeporte() == c.getDeporte() && e.getCategoria() == c.getCategoria() && !c.getEquipos().contains(e)) elegibles.add(e);
        equipo.setOpciones(elegibles);
        cargarNomina();
    }

    private void cargarNomina() {
        Equipo e = equipo.getSeleccionOpcional();
        List<Socio> jugadores = new ArrayList<>();
        if (e != null) for (InscripcionEquipo i : e.getInscripcionesActivas()) jugadores.add(i.getSocio());
        nomina.setListData(jugadores.toArray(new Socio[0]));
        if (!jugadores.isEmpty()) nomina.setSelectionInterval(0, jugadores.size() - 1);
    }

    private void mostrarPartidos() {
        Competencia c = competenciaCal.getSeleccionOpcional();
        partidos.setFilas(c == null ? new ArrayList<>() : c.getPartidos());
    }

    @Override
    public void refrescar() {
        competencia.setOpciones(sistema().getCompetencias());
        competenciaCal.setOpciones(sistema().getCompetencias());
        responsable.setOpciones(sistema().getEntrenadores());
        cargarElegibles();
        mostrarPartidos();
    }
}
