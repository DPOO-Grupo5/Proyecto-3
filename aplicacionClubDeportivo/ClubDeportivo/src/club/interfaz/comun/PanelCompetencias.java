package club.interfaz.comun;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.modelo.deportesconjunto.Baloncesto;
import club.modelo.competencias.Competencia;
import club.modelo.competencias.FormatoLiga;
import club.modelo.competencias.FormatoPorFases;
import club.modelo.deportesconjunto.Futbol;
import club.modelo.competencias.Grupo;
import club.modelo.competencias.PartidoCompetencia;
import club.modelo.competencias.PosicionEquipo;
import club.modelo.usuarios.Socio;

/** Tabla de posiciones, calendario, goleadores y destacados de una competencia (HU-S11, HU-S12). */
public class PanelCompetencias extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final Selector<Competencia> competencia = new Selector<>("una competencia",
            c -> c.getNombre() + " " + c.getTemporada() + " (" + c.getDeporte().getNombre() + ", " + c.getCategoria().getNombre() + ")");
    private final ModeloTabla<PosicionEquipo> posiciones = new ModeloTabla<PosicionEquipo>()
            .columna("Pos", PosicionEquipo::getPosicion).columna("Equipo", p -> p.getEquipo().getNombre())
            .columna("PJ", PosicionEquipo::getPartidosJugados).columna("G", PosicionEquipo::getVictorias)
            .columna("E", PosicionEquipo::getEmpates).columna("P", PosicionEquipo::getDerrotas)
            .columna("GF", PosicionEquipo::getTantosFavor).columna("GC", PosicionEquipo::getTantosContra)
            .columna("Dif", p -> p.getTantosFavor() - p.getTantosContra()).columna("Pts", PosicionEquipo::getPuntuacion);
    private final ModeloTabla<PartidoCompetencia> calendario = new ModeloTabla<PartidoCompetencia>()
            .columna("Fecha", p -> p.getFecha() == null ? "por programar" : p.getFecha().toString())
            .columna("Partido", Textos::equiposDe).columna("Marcador", PartidoCompetencia::getMarcador)
            .columna("Escenario", p -> p.getEscenario() == null ? "-" : p.getEscenario())
            .columna("Estado", p -> p.isFinalizado() ? "finalizado" : p.isProgramado() ? "programado" : "propuesto");
    private final ModeloTabla<Map.Entry<Socio, Integer>> goleadores = new ModeloTabla<Map.Entry<Socio, Integer>>()
            .columna("Jugador", e -> e.getKey().getNombre()).columna("Goles", Map.Entry::getValue);
    private final ModeloTabla<Map.Entry<Socio, Integer>> destacados = new ModeloTabla<Map.Entry<Socio, Integer>>()
            .columna("Jugador", e -> e.getKey().getNombre()).columna("Valor", Map.Entry::getValue);
    private final JTabbedPane pestanas = new JTabbedPane();

    public PanelCompetencias(VentanaPrincipal ventana) {
        super(ventana, "Competencias", "Tabla de posiciones (desempate por enfrentamiento directo), calendario, goleadores y jugadores destacados.");
        competencia.addActionListener(e -> consultar(this::mostrar));
        pestanas.addTab("Tabla de posiciones", new JScrollPane(posiciones.crearTabla()));
        pestanas.addTab("Calendario y resultados", new JScrollPane(calendario.crearTabla()));
        pestanas.addTab("Goleadores", new JScrollPane(goleadores.crearTabla()));
        pestanas.addTab("Destacados", new JScrollPane(destacados.crearTabla()));
        javax.swing.JPanel centro = new javax.swing.JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(new Formulario().campo("Competencia:", competencia), BorderLayout.NORTH);
        centro.add(pestanas, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        competencia.setOpciones(sistema().getCompetencias());
        mostrar();
    }

    private void mostrar() {
        Competencia c = competencia.getSeleccionOpcional();
        if (c == null) return;
        List<PosicionEquipo> tabla = new ArrayList<>();
        if (c.getFormato() instanceof FormatoLiga) {
            ((FormatoLiga) c.getFormato()).actualizarPosiciones();
            tabla.addAll(((FormatoLiga) c.getFormato()).getPosiciones());
        } else if (c.getFormato() instanceof FormatoPorFases && ((FormatoPorFases) c.getFormato()).getFaseGrupos() != null) {
            for (Grupo g : ((FormatoPorFases) c.getFormato()).getFaseGrupos().getGrupos()) {
                g.actualizarPosiciones();
                tabla.addAll(g.getPosiciones());
            }
        }
        posiciones.setFilas(c.tieneResultados() ? tabla : new ArrayList<>());
        calendario.setFilas(c.getPartidos());
        goleadores.setFilas(c.clasificacionGoleadores());
        destacados.setFilas(c.clasificacionDestacados());
        String criterio = c.getDeporte() instanceof Futbol ? "asistencias" : c.getDeporte() instanceof Baloncesto ? "puntos" : "aces";
        pestanas.setTitleAt(3, "Destacados (" + criterio + ")");
    }
}
