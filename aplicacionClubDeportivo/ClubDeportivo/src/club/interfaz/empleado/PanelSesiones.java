package club.interfaz.empleado;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDateTime;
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
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.InscripcionDisciplina;
import club.modelo.entrenamiento.Asistencia;
import club.modelo.entrenamiento.SesionEntrenamiento;
import club.modelo.instalaciones.CanchaConjunto;
import club.modelo.instalaciones.Instalacion;
import club.modelo.usuarios.Entrenador;
import club.modelo.usuarios.Socio;

/**
 * Sesiones de entrenamiento del entrenador: planear una sesión de equipo o de academia (HU-T01), registrar la
 * asistencia de una sesión finalizada (HU-T02), evaluar el desempeño (HU-T03) y asignar el nivel de un socio.
 */
public class PanelSesiones extends PanelSeccion {
    private static final long serialVersionUID = 1L;

    // Planear
    private final JRadioButton deEquipo = new JRadioButton("Equipo", true), deAcademia = new JRadioButton("Academia individual");
    private final Selector<Equipo> equipo = new Selector<>("un equipo", Textos::equipo);
    private final Selector<DisciplinaIndividual> disciplina = new Selector<>("una disciplina", Textos::disciplina);
    private final Selector<Instalacion> instalacion = new Selector<>("una instalación", Instalacion::getNombre);
    private final JList<Socio> convocados = new JList<>();
    private final JTextField fecha = Campos.fecha(Reloj.ahora().toLocalDate().plusDays(1)), hora = Campos.hora("16:00");
    private final JSpinner duracion = Campos.entero(90, 15, 600);

    // Asistencia y evaluación
    private final Selector<SesionEntrenamiento> sesion = new Selector<>("una sesión finalizada",
            s -> s.getFechaHora().toString().replace('T', ' ') + " · " + s.getTipo() + " · " + s.getInstalacion().getNombre());
    private final ModeloTabla<Socio> convocadosSesion = new ModeloTabla<Socio>()
            .columna("Convocado", Socio::getNombre)
            .columna("Estado", s -> asistenciaDe(s) == null ? "sin registrar" : asistenciaDe(s).getEstado())
            .columna("Nota", s -> asistenciaDe(s) == null || asistenciaDe(s).getNotaDesempeno() == null ? "-" : asistenciaDe(s).getNotaDesempeno())
            .columna("Comentario", s -> asistenciaDe(s) == null || asistenciaDe(s).getComentario() == null ? "" : asistenciaDe(s).getComentario());
    private final JTable tablaConvocados = convocadosSesion.crearTabla();
    private final Selector<String> estado = new Selector<>("el estado", s -> s);
    private final JSpinner nota = Campos.entero(0, 0, 5);
    private final JTextField comentario = new JTextField(20);

    // Nivel
    private final Selector<DisciplinaIndividual> disciplinaNivel = new Selector<>("una disciplina", Textos::disciplina);
    private final Selector<Socio> socioNivel = new Selector<>("un socio", Textos::persona);
    private final Selector<String> nivel = new Selector<>("un nivel", s -> s);

    public PanelSesiones(VentanaPrincipal ventana) {
        super(ventana, "Sesiones de entrenamiento", "Planee sesiones de sus equipos o academias, registre asistencia y evalúe el desempeño de quienes asistieron.");
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Planear sesión", planear());
        pestanas.addTab("Asistencia y evaluación", asistencia());
        pestanas.addTab("Asignar nivel", asignarNivel());
        add(pestanas, BorderLayout.CENTER);
    }

    private Entrenador entrenador() { return (Entrenador) usuario(); }

    private JPanel planear() {
        ButtonGroup g = new ButtonGroup();
        g.add(deEquipo); g.add(deAcademia);
        deEquipo.addActionListener(e -> cargarInstalaciones());
        deAcademia.addActionListener(e -> cargarInstalaciones());
        disciplina.addActionListener(e -> cargarInstalaciones());
        convocados.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        convocados.setCellRenderer((l, s, i, sel, foco) -> {
            JLabel x = new JLabel(s.getNombre());
            x.setOpaque(true);
            x.setBackground(sel ? Estilo.PRIMARIO : java.awt.Color.WHITE);
            x.setForeground(sel ? java.awt.Color.WHITE : Estilo.TEXTO);
            return x;
        });
        JScrollPane sc = new JScrollPane(convocados);
        sc.setPreferredSize(new Dimension(240, 110));
        JButton planear = Estilo.botonPrincipal("Planear sesión");
        planear.addActionListener(e -> ejecutar(this::planearSesion, "Sesión planeada; los convocados ya la ven en sus convocatorias."));
        JPanel fila = new JPanel();
        fila.setOpaque(false);
        fila.add(deEquipo);
        fila.add(deAcademia);
        return envolver(new Formulario().completo(fila).campo("Equipo:", equipo).campo("Disciplina (academia):", disciplina)
                .campo("Convocados (academia):", sc).campo("Instalación:", instalacion).campo("Fecha (AAAA-MM-DD):", fecha)
                .campo("Hora (HH:mm):", hora).campo("Duración (minutos):", duracion)
                .completo(Estilo.ayuda("En las sesiones de equipo se convoca a todos los jugadores activos del equipo."))
                .botones(planear));
    }

    private JPanel asistencia() {
        estado.setOpciones(Arrays.asList("asistió", "llegó tarde", "faltó"));
        sesion.addActionListener(e -> convocadosSesion.setFilas(sesion.getSeleccionOpcional() == null ? new ArrayList<>() : sesion.getSeleccionOpcional().getConvocados()));
        JButton registrar = Estilo.botonPrincipal("Registrar asistencia");
        registrar.addActionListener(e -> ejecutar(() -> {
            Integer n = Campos.leerEntero(nota) == 0 ? null : Campos.leerEntero(nota);
            entrenador().registrarAsistencia(sesion.getSeleccion(), convocadosSesion.seleccion(tablaConvocados, "un convocado"), estado.getSeleccion(), n,
                    comentario.getText().trim().isEmpty() ? null : comentario.getText().trim());
        }, "Asistencia registrada."));
        JButton evaluar = new JButton("Evaluar (o corregir la nota)");
        evaluar.addActionListener(e -> ejecutar(() -> {
            if (Campos.leerEntero(nota) == 0) throw new IllegalArgumentException("Elija una nota de 1 a 5.");
            entrenador().evaluar(sesion.getSeleccion(), convocadosSesion.seleccion(tablaConvocados, "un convocado"), Campos.leerEntero(nota),
                    comentario.getText().trim().isEmpty() ? null : comentario.getText().trim());
        }, "Evaluación registrada."));
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        p.add(new Formulario().campo("Sesión finalizada:", sesion), BorderLayout.NORTH);
        p.add(new JScrollPane(tablaConvocados), BorderLayout.CENTER);
        p.add(new Formulario().campo("Estado:", estado).campo("Nota (0 = sin nota):", nota).campo("Comentario:", comentario)
                .completo(Estilo.ayuda("Seleccione un convocado en la tabla. Quien faltó no recibe nota.")).botones(registrar, evaluar), BorderLayout.SOUTH);
        return p;
    }

    private JPanel asignarNivel() {
        nivel.setOpciones(Arrays.asList("Principiante", "Intermedio", "Avanzado"));
        disciplinaNivel.addActionListener(e -> {
            List<Socio> inscritos = new ArrayList<>();
            DisciplinaIndividual d = disciplinaNivel.getSeleccionOpcional();
            if (d != null) for (InscripcionDisciplina i : d.getInscripciones()) if (i.isActiva()) inscritos.add(i.getSocio());
            socioNivel.setOpciones(inscritos);
        });
        JButton asignar = Estilo.botonPrincipal("Asignar nivel");
        asignar.addActionListener(e -> ejecutar(() -> entrenador().asignarNivel(socioNivel.getSeleccion(), disciplinaNivel.getSeleccion(), nivel.getSeleccion()),
                "Nivel actualizado."));
        return envolver(new Formulario().campo("Disciplina:", disciplinaNivel).campo("Socio:", socioNivel).campo("Nivel:", nivel).botones(asignar));
    }

    private static JPanel envolver(Formulario f) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        p.add(f, BorderLayout.NORTH);
        return p;
    }

    private Asistencia asistenciaDe(Socio s) {
        SesionEntrenamiento x = sesion.getSeleccionOpcional();
        if (x != null) for (Asistencia a : x.getAsistencias()) if (a.getSocio() == s) return a;
        return null;
    }

    private void cargarInstalaciones() {
        List<Instalacion> lista = new ArrayList<>();
        if (deEquipo.isSelected()) {
            for (Instalacion i : sistema().getInstalaciones()) if (i instanceof CanchaConjunto) lista.add(i);
        } else if (disciplina.getSeleccionOpcional() != null) {
            lista.addAll(disciplina.getSeleccionOpcional().getInstalaciones());
        }
        instalacion.setOpciones(lista);
        List<Socio> inscritos = new ArrayList<>();
        DisciplinaIndividual d = disciplina.getSeleccionOpcional();
        if (d != null) for (InscripcionDisciplina i : d.getInscripciones()) if (i.isActiva()) inscritos.add(i.getSocio());
        convocados.setListData(inscritos.toArray(new Socio[0]));
        equipo.setEnabled(deEquipo.isSelected());
        disciplina.setEnabled(deAcademia.isSelected());
        convocados.setEnabled(deAcademia.isSelected());
    }

    private void planearSesion() {
        LocalDateTime inicio = Campos.leerFechaHora(fecha, hora, "la sesión");
        int minutos = Campos.leerEntero(duracion);
        if (deEquipo.isSelected()) entrenador().planearSesionEquipo(inicio, minutos, instalacion.getSeleccion(), equipo.getSeleccion());
        else {
            if (convocados.getSelectedValuesList().isEmpty()) throw new IllegalArgumentException("Seleccione al menos un convocado.");
            entrenador().planearSesionAcademia(inicio, minutos, instalacion.getSeleccion(), disciplina.getSeleccion(), convocados.getSelectedValuesList());
        }
    }

    @Override
    public void refrescar() {
        equipo.setOpciones(sistema().getEquiposActivos());
        disciplina.setOpciones(sistema().getDisciplinas());
        disciplinaNivel.setOpciones(sistema().getDisciplinas());
        cargarInstalaciones();
        List<SesionEntrenamiento> finalizadas = new ArrayList<>();
        for (SesionEntrenamiento s : entrenador().getSesiones()) if (s.haFinalizado(Reloj.ahora())) finalizadas.add(0, s);
        sesion.setOpciones(finalizadas);
        convocadosSesion.setFilas(sesion.getSeleccionOpcional() == null ? new ArrayList<>() : sesion.getSeleccionOpcional().getConvocados());
    }
}
