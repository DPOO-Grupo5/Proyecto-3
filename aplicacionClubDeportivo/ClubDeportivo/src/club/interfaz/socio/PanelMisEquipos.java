package club.interfaz.socio;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Textos;
import club.modelo.competencias.Competencia;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesconjunto.InscripcionEquipo;
import club.modelo.competencias.PartidoCompetencia;
import club.modelo.deportesconjunto.PartidoInterno;
import club.modelo.deportesconjunto.Sancion;
import club.modelo.usuarios.Socio;

/** Mis equipos con su resumen de resultados (HU-S10), calendario de partidos y sanciones vigentes. */
public class PanelMisEquipos extends PanelSeccion {
    private static final long serialVersionUID = 1L;

    private final ModeloTabla<InscripcionEquipo> equipos = new ModeloTabla<InscripcionEquipo>()
            .columna("Equipo", i -> i.getEquipo().getNombre())
            .columna("Deporte", i -> i.getEquipo().getDeporte().getNombre())
            .columna("Categoría", i -> i.getEquipo().getCategoria().getNombre())
            .columna("Posición", InscripcionEquipo::getPosicion)
            .columna("Camiseta", InscripcionEquipo::getNumeroCamiseta)
            .columna("PJ", i -> i.getEquipo().resumenResultados()[0])
            .columna("G", i -> i.getEquipo().resumenResultados()[1])
            .columna("E", i -> i.getEquipo().resumenResultados()[2])
            .columna("P", i -> i.getEquipo().resumenResultados()[3])
            .columna("GF", i -> i.getEquipo().resumenResultados()[4])
            .columna("GC", i -> i.getEquipo().resumenResultados()[5]);
    private final ModeloTabla<String[]> partidos = new ModeloTabla<String[]>()
            .columna("Tipo", f -> f[0]).columna("Fecha", f -> f[1]).columna("Partido", f -> f[2]).columna("Marcador", f -> f[3]);
    private final ModeloTabla<Sancion> sanciones = new ModeloTabla<Sancion>()
            .columna("Motivo", Sancion::getMotivo).columna("Partidos de suspensión", Sancion::getPartidosSuspension);

    public PanelMisEquipos(VentanaPrincipal ventana) {
        super(ventana, "Mis equipos", "Equipos a los que pertenece, resumen de resultados de partidos internos, calendario y sanciones vigentes.");
        JPanel centro = new JPanel(new GridLayout(3, 1, 0, 8));
        centro.setOpaque(false);
        centro.add(caja("Equipos", equipos));
        centro.add(caja("Calendario y resultados", partidos));
        centro.add(caja("Sanciones vigentes", sanciones));
        add(centro, BorderLayout.CENTER);
    }

    private static JScrollPane caja(String titulo, ModeloTabla<?> modelo) {
        JScrollPane s = new JScrollPane(modelo.crearTabla());
        s.setBorder(Estilo.grupo(titulo));
        return s;
    }

    @Override
    public void refrescar() {
        Socio socio = (Socio) usuario();
        List<InscripcionEquipo> activas = new ArrayList<>();
        List<String[]> filas = new ArrayList<>();
        for (InscripcionEquipo i : socio.getInscripcionesEquipo()) {
            if (!i.isActiva()) continue;
            activas.add(i);
            Equipo e = i.getEquipo();
            for (PartidoInterno p : e.getPartidosInternos())
                filas.add(new String[] { "Interno", p.getFechaHora().toLocalDate().toString(), p.getEquipoLocal().getNombre() + " vs " + p.getEquipoVisitante().getNombre(),
                        p.isFinalizado() ? p.getMarcadorFinal() : "pendiente" });
            for (Competencia c : sistema().getCompetencias())
                for (PartidoCompetencia p : c.getPartidos())
                    if (p.getEquipos().contains(e))
                        filas.add(new String[] { c.getNombre(), p.getFecha() == null ? "por programar" : p.getFecha().toString(), Textos.equiposDe(p), p.getMarcador() });
        }
        filas.sort((a, b) -> b[1].compareTo(a[1]));
        equipos.setFilas(activas);
        partidos.setFilas(filas);
        sanciones.setFilas(socio.getSancionesVigentes());
    }
}
