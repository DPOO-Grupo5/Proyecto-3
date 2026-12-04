package club.interfaz.socio;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.EstadisticaIndividual;
import club.modelo.deportesindividuales.InscripcionDisciplina;
import club.modelo.deportesindividuales.PartidoPractica;
import club.modelo.instalaciones.Reserva;
import club.modelo.usuarios.Entrenador;
import club.modelo.usuarios.Socio;

/** Programar un partido de práctica sobre una reserva propia (HU-S04) y consultar el historial (HU-S07). */
public class PanelPracticas extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final Selector<Reserva> reserva = new Selector<>("una reserva activa sin partido",
            r -> r.getInstalacion().getNombre() + " · " + r.getFechaHoraInicio().toString().replace('T', ' ') + " · " + r.getModalidad() + " · " + r.getCantidadJugadores() + " jugadores");
    private final JList<Socio> participantes = new JList<>();
    private final JCheckBox conEntrenador = new JCheckBox("Participa un entrenador (permite niveles no adyacentes)");
    private final Selector<Entrenador> entrenador = new Selector<>("un entrenador", Textos::persona);

    private final Selector<DisciplinaIndividual> disciplina = new Selector<>("una disciplina", Textos::disciplina);
    private final JTextField desde = Campos.fecha(null), hasta = Campos.fecha(null);
    private final JLabel elo = new JLabel(" ");
    private final ModeloTabla<PartidoPractica> historial = new ModeloTabla<PartidoPractica>()
            .columna("Fecha", p -> p.getFechaHora().toLocalDate())
            .columna("Modalidad", PartidoPractica::getModalidad)
            .columna("Oponentes", p -> { List<String> n = new ArrayList<>(); for (Socio s : p.oponentesDe((Socio) usuario())) n.add(s.getNombre()); return String.join(" y ", n); })
            .columna("Resultado", p -> p.resultadoPara((Socio) usuario()))
            .columna("Mis estadísticas", this::misEstadisticas);

    public PanelPracticas(VentanaPrincipal ventana) {
        super(ventana, "Partidos de práctica", "El partido se juega sobre una reserva suya. En dobles, el primer participante elegido es su pareja. El resultado lo registra un entrenador.");
        participantes.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        participantes.setCellRenderer((l, s, i, sel, foco) -> {
            JLabel x = new JLabel(s.getNombre() + " (" + nivelEn(s) + ")");
            x.setOpaque(true);
            x.setBackground(sel ? Estilo.PRIMARIO : java.awt.Color.WHITE);
            x.setForeground(sel ? java.awt.Color.WHITE : Estilo.TEXTO);
            return x;
        });
        reserva.addActionListener(e -> cargarParticipantes());
        JButton programar = Estilo.botonPrincipal("Programar partido");
        programar.addActionListener(e -> ejecutar(this::programar, "Partido de práctica programado. El resultado lo registra un entrenador."));
        JScrollPane sp = new JScrollPane(participantes);
        sp.setPreferredSize(new Dimension(260, 110));
        Formulario f = new Formulario().campo("Reserva:", reserva).campo("Otros participantes:", sp)
                .completo(conEntrenador).campo("Entrenador:", entrenador).botones(programar);
        f.setBorder(Estilo.grupo("Programar partido"));

        JButton consultar = new JButton("Consultar historial");
        consultar.addActionListener(e -> consultar(this::mostrarHistorial));
        disciplina.addActionListener(e -> consultar(this::mostrarHistorial));
        JPanel h = new JPanel(new BorderLayout(0, 6));
        h.setOpaque(false);
        h.setBorder(Estilo.grupo("Historial de partidos con resultado"));
        h.add(new Formulario().campo("Disciplina:", disciplina).campo("Desde (opcional):", desde).campo("Hasta (opcional):", hasta)
                .botones(consultar).completo(elo), BorderLayout.NORTH);
        h.add(new JScrollPane(historial.crearTabla()), BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.setOpaque(false);
        centro.add(f);
        centro.add(h);
        add(centro, BorderLayout.CENTER);
    }

    private String nivelEn(Socio s) {
        Reserva r = reserva.getSeleccionOpcional();
        if (r == null || r.getInstalacion().getDisciplina() == null) return "";
        InscripcionDisciplina i = s.inscripcionEn(r.getInstalacion().getDisciplina());
        return i == null ? "" : i.getNivel();
    }

    private String misEstadisticas(PartidoPractica p) {
        for (EstadisticaIndividual e : p.getEstadisticas()) if (e.getInscripcion().getSocio() == usuario()) return Textos.estadistica(e);
        return "";
    }

    private void cargarParticipantes() {
        Reserva r = reserva.getSeleccionOpcional();
        List<Socio> candidatos = new ArrayList<>();
        if (r != null && r.getInstalacion().getDisciplina() != null)
            for (InscripcionDisciplina i : r.getInstalacion().getDisciplina().getInscripciones())
                if (i.isActiva() && i.getSocio() != usuario()) candidatos.add(i.getSocio());
        participantes.setListData(candidatos.toArray(new Socio[0]));
    }

    private void programar() {
        Reserva r = reserva.getSeleccion();
        List<Socio> otros = participantes.getSelectedValuesList();
        if (otros.size() != r.getCantidadJugadores() - 1)
            throw new IllegalArgumentException("La reserva es para " + r.getCantidadJugadores() + " jugadores: elija " + (r.getCantidadJugadores() - 1) + " participante(s).");
        ((Socio) usuario()).programarPartidoPractica(r, otros, conEntrenador.isSelected() ? entrenador.getSeleccion() : null);
    }

    private void mostrarHistorial() {
        DisciplinaIndividual d = disciplina.getSeleccionOpcional();
        if (d == null) { historial.setFilas(new ArrayList<>()); elo.setText("No está inscrito en ninguna disciplina."); return; }
        Socio s = (Socio) usuario();
        historial.setFilas(s.historialPracticas(d, Campos.leerFechaOpcional(desde, "Desde"), Campos.leerFechaOpcional(hasta, "Hasta")));
        elo.setText("<html>ELO actual en " + Textos.disciplina(d) + ": <b>" + s.inscripcionEn(d).getRanking() + "</b>"
                + (historial.getRowCount() == 0 ? " · no hay partidos con resultado en ese periodo" : "") + "</html>");
    }

    @Override
    public void refrescar() {
        Socio s = (Socio) usuario();
        List<Reserva> disponibles = new ArrayList<>();
        for (Reserva r : s.getReservas())
            if (r.getSocioResponsable() == s && r.estaActiva(Reloj.ahora()) && r.getPartidoPractica() == null && r.getInstalacion().getDisciplina() != null)
                disponibles.add(r);
        reserva.setOpciones(disponibles);
        cargarParticipantes();
        entrenador.setOpciones(sistema().getEntrenadores());
        List<DisciplinaIndividual> mias = new ArrayList<>();
        for (InscripcionDisciplina i : s.getInscripcionesDisciplina()) if (i.isActiva()) mias.add(i.getDisciplina());
        disciplina.setOpciones(mias);
        mostrarHistorial();
    }
}
