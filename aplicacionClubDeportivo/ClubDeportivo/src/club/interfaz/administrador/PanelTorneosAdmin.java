package club.interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Dialogos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.interfaz.comun.Textos;
import club.modelo.Reloj;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.torneos.EncuentroTorneo;
import club.modelo.torneos.EstadoInscripcionTorneo;
import club.modelo.torneos.InscripcionTorneo;
import club.modelo.torneos.ModalidadTorneo;
import club.modelo.torneos.TipoTorneo;
import club.modelo.torneos.TorneoInterno;

/**
 * Torneos internos para el administrador (HU-TOR-A01 a A05): crear torneos, inscribir equipos del club o
 * participantes externos y universitarios, retirarlos, iniciar, programar encuentros, registrar resultados y
 * finalizar con el orden final, que entrega el premio en efectivo o el bono.
 */
public class PanelTorneosAdmin extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    // Crear
    private final JTextField nombre = new JTextField(18), fecha = Campos.fecha(Reloj.ahora().toLocalDate().plusDays(14));
    private final Selector<TipoTorneo> tipo = new Selector<>("el tipo", t -> t == TipoTorneo.RECREATIVO ? "Recreativo (bono de descuento)" : "Competitivo (premio en efectivo)");
    private final JRadioButton conjunto = new JRadioButton("Deporte de conjunto", true), individual = new JRadioButton("Disciplina individual");
    private final Selector<String> deporte = new Selector<>("un deporte", s -> s), categoria = new Selector<>("una categoría", s -> s), nivel = new Selector<>("un nivel", s -> s);
    private final Selector<DisciplinaIndividual> disciplina = new Selector<>("una disciplina", Textos::disciplina);
    private final JCheckBox dobles = new JCheckBox("De dobles (parejas)");
    private final JSpinner cupos = Campos.entero(8, 2, 1000);
    private final JTextField tarifa = new JTextField("30000", 8), bono = new JTextField("20000", 8);

    // Gestionar
    private final ModeloTabla<TorneoInterno> torneos = new ModeloTabla<TorneoInterno>()
            .columna("Torneo", TorneoInterno::getNombre).columna("Tipo", t -> t.getTipo().toString().toLowerCase())
            .columna("Modalidad", t -> t.getModalidad().toString().toLowerCase()).columna("Fecha", TorneoInterno::getFechaEvento)
            .columna("Cupos", t -> t.getCuposOcupados() + "/" + t.getCupoMaximo() + " (pref. " + t.getCuposPreferenciales() + ")")
            .columna("Estado", t -> t.getEstado().toString().replace('_', ' ').toLowerCase());
    private final JTable tablaTorneos = torneos.crearTabla();
    private final JTextArea historial = new JTextArea();
    private final Selector<Equipo> equipo = new Selector<>("un equipo elegible", Textos::equipo);
    private final Selector<String> afiliacion = new Selector<>("el vínculo", s -> s);
    private final JTextField universidad = new JTextField(12), nombreExterno = new JTextField(14), integrantes = new JTextField(22);
    private final JSpinner puntaje = Campos.entero(0, 0, 100000);
    private final Selector<InscripcionTorneo> inscripcion = new Selector<>("una inscripción", i -> i.getNombre() + " (" + i.getEstado() + ")");
    private final Selector<InscripcionTorneo> partA = new Selector<>("el primer participante", InscripcionTorneo::getNombre), partB = new Selector<>("el segundo participante", InscripcionTorneo::getNombre);
    private final JTextField fechaEncuentro = Campos.fecha(Reloj.ahora().toLocalDate()), horaEncuentro = Campos.hora("08:00"), escenario = new JTextField(14);
    private final Selector<EncuentroTorneo> encuentro = new Selector<>("un encuentro pendiente",
            x -> x.getFechaHora().toString().replace('T', ' ') + " · " + x.getParticipanteA().getNombre() + " vs " + x.getParticipanteB().getNombre());
    private final JSpinner marcadorA = Campos.entero(0, 0, 999), marcadorB = Campos.entero(0, 0, 999);
    private final DefaultListModel<InscripcionTorneo> orden = new DefaultListModel<>();
    private final JList<InscripcionTorneo> listaOrden = new JList<>(orden);

    public PanelTorneosAdmin(VentanaPrincipal ventana) {
        super(ventana, "Torneos internos", "Recreativos con bono de descuento para los ganadores o competitivos con premio igual al total recaudado. El 20 % de los cupos (redondeado hacia arriba) se reserva a los mejores puntajes.");
        tipo.setOpciones(Arrays.asList(TipoTorneo.values()));
        deporte.setOpciones(Arrays.asList("Fútbol", "Baloncesto", "Voleibol"));
        categoria.setOpciones(Arrays.asList("Sub-13", "Sub-15", "Sub-17", "Mayores"));
        nivel.setOpciones(Arrays.asList("Principiante", "Intermedio", "Avanzado"));
        afiliacion.setOpciones(Arrays.asList("Estudiante universitario", "Externo"));
        historial.setEditable(false);
        historial.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        listaOrden.setCellRenderer((l, i, idx, sel, foco) -> {
            javax.swing.JLabel x = new javax.swing.JLabel((idx + 1) + ". " + i.getNombre());
            x.setOpaque(true);
            x.setBackground(sel ? Estilo.PRIMARIO : java.awt.Color.WHITE);
            x.setForeground(sel ? java.awt.Color.WHITE : Estilo.TEXTO);
            return x;
        });
        tablaTorneos.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) mostrarTorneo(); });
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Gestionar torneos", gestionar());
        pestanas.addTab("Crear torneo", crear());
        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel crear() {
        ButtonGroup g = new ButtonGroup();
        g.add(conjunto); g.add(individual);
        JButton b = Estilo.botonPrincipal("Crear torneo");
        b.addActionListener(e -> ejecutar(() -> {
            TipoTorneo t = tipo.getSeleccion();
            double tf = t == TipoTorneo.COMPETITIVO ? Campos.leerDecimal(tarifa, "La tarifa") : 0;
            double bn = t == TipoTorneo.RECREATIVO ? Campos.leerDecimal(bono, "El bono") : 0;
            String n = Campos.leerTexto(nombre, "el nombre");
            TorneoInterno nuevo = conjunto.isSelected()
                    ? new TorneoInterno(n, t, sistema().obtenerDeporte(deporte.getSeleccion()), sistema().obtenerCategoria(categoria.getSeleccion()),
                            Campos.leerEntero(cupos), Campos.leerFecha(fecha, "la fecha"), tf, bn)
                    : new TorneoInterno(n, t, disciplina.getSeleccion(), nivel.getSeleccion(), dobles.isSelected(), Campos.leerEntero(cupos),
                            Campos.leerFecha(fecha, "la fecha"), tf, bn);
            sistema().registrarTorneoInterno(nuevo);
        }, "Torneo creado con inscripciones abiertas."));
        JPanel modo = new JPanel();
        modo.setOpaque(false);
        modo.add(conjunto);
        modo.add(individual);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        p.add(new Formulario().campo("Nombre:", nombre).campo("Tipo:", tipo).campo("Fecha (AAAA-MM-DD):", fecha).campo("Cupos:", cupos)
                .campo("Tarifa por cupo (competitivo):", tarifa).campo("Bono por ganador (recreativo):", bono).completo(modo)
                .campo("Deporte (conjunto):", deporte).campo("Categoría (conjunto):", categoria)
                .campo("Disciplina (individual):", disciplina).campo("Nivel (individual):", nivel).completo(dobles).botones(b), BorderLayout.NORTH);
        return p;
    }

    private JPanel gestionar() {
        JButton inscribirEquipo = new JButton("Inscribir equipo");
        inscribirEquipo.addActionListener(e -> ejecutar(() -> informar(torneo().inscribirEquipo(equipo.getSeleccion())), null));
        JButton inscribirExterno = new JButton("Inscribir externo o universitario");
        inscribirExterno.addActionListener(e -> ejecutar(this::inscribirExterno, null));
        JButton retirar = new JButton("Retirar inscripción");
        retirar.addActionListener(e -> ejecutar(() -> torneo().retirar(inscripcion.getSeleccion()), "Inscripción retirada; el cupo se liberó."));
        JButton iniciar = Estilo.botonPrincipal("Iniciar torneo");
        iniciar.addActionListener(e -> ejecutar(() -> torneo().iniciar(), "Torneo en curso: se cerraron las inscripciones y se liberaron los cupos preferenciales vacíos."));
        JButton programar = new JButton("Programar encuentro");
        programar.addActionListener(e -> ejecutar(() -> torneo().programarEncuentro(partA.getSeleccion(), partB.getSeleccion(),
                Campos.leerFechaHora(fechaEncuentro, horaEncuentro, "el encuentro"), Campos.leerTexto(escenario, "el escenario")), "Encuentro programado."));
        JButton resultado = new JButton("Registrar resultado");
        resultado.addActionListener(e -> ejecutar(() -> torneo().registrarResultado(encuentro.getSeleccion(), Campos.leerEntero(marcadorA), Campos.leerEntero(marcadorB)),
                "Resultado registrado."));
        JButton subir = new JButton("Subir"), bajar = new JButton("Bajar");
        subir.addActionListener(e -> mover(-1));
        bajar.addActionListener(e -> mover(1));
        JButton finalizar = Estilo.botonPrincipal("Finalizar con este orden");
        finalizar.addActionListener(e -> ejecutar(() -> {
            List<InscripcionTorneo> o = new ArrayList<>();
            for (int i = 0; i < orden.size(); i++) o.add(orden.get(i));
            torneo().finalizar(o);
        }, "Torneo finalizado: premio o bonos entregados. Revise el historial."));

        JScrollPane so = new JScrollPane(listaOrden);
        so.setPreferredSize(new Dimension(220, 90));
        JTabbedPane acciones = new JTabbedPane();
        acciones.addTab("Inscripciones", new Formulario().campo("Equipo del club:", equipo).botones(inscribirEquipo)
                .campo("Vínculo:", afiliacion).campo("Universidad:", universidad).campo("Nombre (equipo externo):", nombreExterno)
                .campo("Integrantes (separados por coma):", integrantes).campo("Puntaje para cupo preferencial:", puntaje).botones(inscribirExterno)
                .campo("Inscripción vigente:", inscripcion).botones(retirar));
        acciones.addTab("Desarrollo", new Formulario().botones(iniciar).campo("Participante A:", partA).campo("Participante B:", partB)
                .campo("Fecha:", fechaEncuentro).campo("Hora:", horaEncuentro).campo("Escenario:", escenario).botones(programar)
                .campo("Encuentro:", encuentro).campo("Marcador A:", marcadorA).campo("Marcador B:", marcadorB).botones(resultado));
        acciones.addTab("Cierre", new Formulario().campo("Orden final:", so).botones(subir, bajar)
                .completo(Estilo.ayuda("Ordene a todos los inscritos (1 = ganador). Recreativo: bono a cada socio ganador. Competitivo: el total recaudado al mejor ubicado que no sea empleado."))
                .botones(finalizar));

        JPanel arriba = new JPanel(new GridLayout(1, 2, 10, 0));
        arriba.setOpaque(false);
        arriba.add(new JScrollPane(tablaTorneos));
        JScrollPane sh = new JScrollPane(historial);
        sh.setBorder(Estilo.grupo("Estado e historial del torneo seleccionado"));
        arriba.add(sh);
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        p.add(arriba, BorderLayout.CENTER);
        p.add(acciones, BorderLayout.SOUTH);
        return p;
    }

    private TorneoInterno torneo() { return torneos.seleccion(tablaTorneos, "un torneo"); }

    private void informar(InscripcionTorneo i) {
        Dialogos.info(this, i.getNombre() + ": " + i.getEstado().toString().replace('_', ' ').toLowerCase() + (i.isPrioritaria() ? " (cupo preferencial)" : "")
                + (i.getValorInscripcion() == 0 ? " · sin cobro" : " · cuota " + Textos.pesos(i.getValorInscripcion())));
    }

    private void inscribirExterno() {
        TorneoInterno t = torneo();
        String vinculo = afiliacion.getSeleccion();
        if ("Estudiante universitario".equals(vinculo)) vinculo += " - " + Campos.leerTexto(universidad, "la universidad");
        List<String> nombres = new ArrayList<>();
        for (String n : integrantes.getText().split(",")) if (!n.trim().isEmpty()) nombres.add(n.trim());
        String n = t.getModalidad() == ModalidadTorneo.CONJUNTO ? Campos.leerTexto(nombreExterno, "el nombre del equipo externo") : String.join(" / ", nombres);
        informar(t.inscribirExternos(n, vinculo, nombres, Campos.leerEntero(puntaje)));
    }

    private void mover(int delta) {
        int i = listaOrden.getSelectedIndex();
        int j = i + delta;
        if (i < 0 || j < 0 || j >= orden.size()) return;
        InscripcionTorneo x = orden.get(i);
        orden.set(i, orden.get(j));
        orden.set(j, x);
        listaOrden.setSelectedIndex(j);
    }

    private void mostrarTorneo() {
        int k = tablaTorneos.getSelectedRow();
        TorneoInterno t = k < 0 ? null : torneos.getFila(k);
        historial.setText(t == null ? "Seleccione un torneo." : t.historialDetallado());
        historial.setCaretPosition(0);
        List<Equipo> elegibles = new ArrayList<>();
        if (t != null) for (Equipo e : sistema().getEquiposActivos()) if (t.aceptaEquipo(e)) elegibles.add(e);
        equipo.setOpciones(elegibles);
        List<InscripcionTorneo> vigentes = new ArrayList<>();
        if (t != null) for (InscripcionTorneo i : t.getInscripciones()) if (i.getEstado() != EstadoInscripcionTorneo.RETIRADA) vigentes.add(i);
        inscripcion.setOpciones(vigentes);
        List<InscripcionTorneo> activas = t == null ? new ArrayList<>() : t.getInscripcionesActivas();
        partA.setOpciones(activas);
        partB.setOpciones(activas);
        encuentro.setOpciones(t == null ? new ArrayList<>() : t.getEncuentrosPendientes());
        orden.clear();
        for (InscripcionTorneo i : activas) orden.addElement(i);
    }

    @Override
    public void refrescar() {
        int sel = tablaTorneos.getSelectedRow();
        torneos.setFilas(sistema().getTorneosInternos());
        disciplina.setOpciones(sistema().getDisciplinas());
        if (sel >= 0 && sel < torneos.getRowCount()) tablaTorneos.setRowSelectionInterval(sel, sel);
        mostrarTorneo();
    }
}
