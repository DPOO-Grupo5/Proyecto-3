package club.interfaz.empleado;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.Selector;
import club.interfaz.comun.TablaEditable;
import club.interfaz.comun.Textos;
import club.modelo.deportesindividuales.EstadisticaIndividual;
import club.modelo.deportesindividuales.EstadisticaTenisMesa;
import club.modelo.deportesindividuales.EstadisticaTenisPadel;
import club.modelo.deportesindividuales.InscripcionDisciplina;
import club.modelo.deportesindividuales.PartidoPractica;
import club.modelo.deportesindividuales.TenisMesa;
import club.modelo.usuarios.Entrenador;
import club.modelo.usuarios.Socio;

/** Registrar el resultado y las estadísticas de un partido de práctica (HU-T10); la lógica actualiza el ELO. */
public class PanelPractica extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final Selector<PartidoPractica> partido = new Selector<>("un partido sin resultado",
            p -> p.getFechaHora().toString().replace('T', ' ') + " · " + Textos.disciplina(p.getDisciplina()) + " · " + Textos.participantes(p));
    private final JLabel lados = new JLabel(" ");
    private final JSpinner setsA = Campos.entero(0, 0, 5), setsB = Campos.entero(0, 0, 5);
    private final TablaEditable<InscripcionDisciplina> raquetas = new TablaEditable<>("Jugador",
            new String[] { "Games ganados", "Aces", "Errores no forzados" }, new boolean[3]);
    private final TablaEditable<InscripcionDisciplina> mesa = new TablaEditable<>("Jugador", new String[] { "Puntos totales" }, new boolean[1]);
    private final JScrollPane contenedorTabla = new JScrollPane();

    public PanelPractica(VentanaPrincipal ventana) {
        super(ventana, "Resultado de práctica", "Tenis y pádel se juegan al mejor de 3 sets; tenis de mesa, al mejor de 5. El ELO de cada jugador se calcula contra el promedio del lado rival.");
        partido.addActionListener(e -> mostrarPartido());
        JButton registrar = Estilo.botonPrincipal("Registrar resultado");
        registrar.addActionListener(e -> registrar());
        contenedorTabla.setBorder(Estilo.grupo("Estadísticas de cada participante"));
        javax.swing.JPanel centro = new javax.swing.JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        centro.add(new Formulario().campo("Partido:", partido).completo(lados).campo("Sets del lado A:", setsA).campo("Sets del lado B:", setsB), BorderLayout.NORTH);
        centro.add(contenedorTabla, BorderLayout.CENTER);
        centro.add(new Formulario().botones(registrar), BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);
    }

    private static String nombres(List<InscripcionDisciplina> lado) {
        List<String> n = new ArrayList<>();
        for (InscripcionDisciplina i : lado) n.add(i.getSocio().getNombre());
        return String.join(" y ", n);
    }

    private void mostrarPartido() {
        PartidoPractica p = partido.getSeleccionOpcional();
        if (p == null) { lados.setText("No hay partidos de práctica pendientes de resultado."); contenedorTabla.setViewportView(null); return; }
        lados.setText("<html>Lado A: <b>" + nombres(p.getLadoA()) + "</b> · Lado B: <b>" + nombres(p.getLadoB()) + "</b></html>");
        TablaEditable<InscripcionDisciplina> t = p.getDisciplina() instanceof TenisMesa ? mesa : raquetas;
        t.setFilas(p.getParticipantes(), i -> i.getSocio().getNombre() + (p.getLadoA().contains(i) ? " (A)" : " (B)"));
        contenedorTabla.setViewportView(t.getTabla());
    }

    private void registrar() {
        ejecutar(() -> {
            PartidoPractica p = partido.getSeleccion();
            int a = Campos.leerEntero(setsA), b = Campos.leerEntero(setsB);
            boolean esMesa = p.getDisciplina() instanceof TenisMesa;
            TablaEditable<InscripcionDisciplina> t = esMesa ? mesa : raquetas;
            t.terminarEdicion();
            List<EstadisticaIndividual> stats = new ArrayList<>();
            for (int k = 0; k < t.getFilas().size(); k++) {
                int sets = p.getLadoA().contains(t.getFilas().get(k)) ? a : b;
                stats.add(esMesa ? new EstadisticaTenisMesa(sets, t.entero(k, 1))
                        : new EstadisticaTenisPadel(sets, t.entero(k, 1), t.entero(k, 2), t.entero(k, 3)));
            }
            ((Entrenador) usuario()).registrarResultadoPractica(p, stats);
            StringBuilder elo = new StringBuilder("Resultado registrado. ELO actualizado:");
            for (InscripcionDisciplina i : p.getParticipantes()) elo.append("\n  ").append(i.getSocio().getNombre()).append(": ").append(i.getRanking());
            club.interfaz.comun.Dialogos.info(this, elo.toString());
        }, null);
    }

    @Override
    public void refrescar() {
        List<PartidoPractica> pendientes = new ArrayList<>();
        for (Socio s : sistema().getSocios())
            for (PartidoPractica p : s.getPartidosPractica())
                if (!p.isResultadoRegistrado() && !pendientes.contains(p)) pendientes.add(p);
        partido.setOpciones(pendientes);
        mostrarPartido();
    }
}
