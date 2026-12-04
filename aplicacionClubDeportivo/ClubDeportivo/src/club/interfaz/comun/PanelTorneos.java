package club.interfaz.comun;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesconjunto.InscripcionEquipo;
import club.modelo.torneos.EstadoInscripcionTorneo;
import club.modelo.torneos.EstadoTorneo;
import club.modelo.torneos.InscripcionTorneo;
import club.modelo.torneos.ModalidadTorneo;
import club.modelo.torneos.TorneoInterno;
import club.modelo.usuarios.Empleado;
import club.modelo.usuarios.Socio;
import club.modelo.usuarios.Usuario;

/**
 * Torneos internos para socios y empleados (HU-TOR-S01 a S04, HU-TOR-E01 y E02): consultar estado e historial,
 * inscribirse (solo, en pareja o con un equipo) y retirarse antes del inicio. Las reglas (nivel, turnos,
 * cupos preferenciales, lista de espera) las valida {@link TorneoInterno}.
 */
public class PanelTorneos extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final ModeloTabla<TorneoInterno> modelo = new ModeloTabla<TorneoInterno>()
            .columna("Torneo", TorneoInterno::getNombre)
            .columna("Tipo", t -> t.getTipo().toString().toLowerCase())
            .columna("Modalidad", t -> t.getModalidad().toString().toLowerCase())
            .columna("Deporte o disciplina", t -> t.getDisciplina() != null ? Textos.disciplina(t.getDisciplina()) + " · " + t.getNivel()
                    : t.getDeporte().getNombre() + " · " + t.getCategoria().getNombre())
            .columna("Fecha", TorneoInterno::getFechaEvento)
            .columna("Cupos", t -> t.getCuposOcupados() + "/" + t.getCupoMaximo())
            .columna("Estado", t -> t.getEstado().toString().replace('_', ' ').toLowerCase())
            .columna("Mi inscripción", t -> { InscripcionTorneo i = mia(t); return i == null ? "-" : i.getEstado() + (i.isPrioritaria() ? " (preferencial)" : ""); });
    private final JTable tabla = modelo.crearTabla();
    private final JTextArea detalle = new JTextArea();
    private final Selector<Usuario> pareja = new Selector<>("una pareja", Textos::persona);
    private final Selector<Equipo> equipo = new Selector<>("un equipo", Textos::equipo);

    public PanelTorneos(VentanaPrincipal ventana) {
        super(ventana, "Torneos internos", usuarioEsEmpleado(ventana)
                ? "Los empleados se inscriben en torneos individuales o de dobles si no tienen turno ese día; son gratuitos en los competitivos y no reciben premio en efectivo."
                : "Inscríbase solo, en pareja (dobles) o con su equipo (conjunto). El 20 % de los cupos se reserva a los mejores rankings; si no hay cupo queda en lista de espera.");
        detalle.setEditable(false);
        detalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        tabla.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) mostrarDetalle(); });
        JButton inscribir = Estilo.botonPrincipal("Inscribirme"), retirar = new JButton("Retirar mi inscripción");
        inscribir.addActionListener(e -> inscribir());
        retirar.addActionListener(e -> retirar());
        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 8));
        centro.setOpaque(false);
        centro.add(new JScrollPane(tabla));
        JScrollPane sd = new JScrollPane(detalle);
        sd.setBorder(Estilo.grupo("Estado e historial del torneo seleccionado"));
        centro.add(sd);
        add(centro, BorderLayout.CENTER);
        add(new Formulario().campo("Pareja (dobles):", pareja).campo("Equipo (conjunto):", equipo).botones(inscribir, retirar), BorderLayout.SOUTH);
    }

    private static boolean usuarioEsEmpleado(VentanaPrincipal v) { return v.getUsuario() instanceof Empleado; }

    private InscripcionTorneo mia(TorneoInterno t) {
        for (InscripcionTorneo i : t.getInscripciones())
            if (i.getEstado() != EstadoInscripcionTorneo.RETIRADA && i.incluye(usuario())) return i;
        return null;
    }

    @Override
    public void refrescar() {
        int sel = tabla.getSelectedRow();
        modelo.setFilas(sistema().getTorneosInternos());
        if (sel >= 0 && sel < modelo.getRowCount()) tabla.setRowSelectionInterval(sel, sel);
        List<Usuario> parejas = new ArrayList<>();
        for (Socio s : sistema().getSocios()) if (s != usuario()) parejas.add(s);
        pareja.setOpciones(parejas);
        List<Equipo> mios = new ArrayList<>();
        if (usuario() instanceof Socio)
            for (InscripcionEquipo i : ((Socio) usuario()).getInscripcionesEquipo())
                if (i.isActiva() && i.getEquipo().isActivo() && !mios.contains(i.getEquipo())) mios.add(i.getEquipo());
        equipo.setOpciones(mios);
        equipo.setEnabled(usuario() instanceof Socio);
        mostrarDetalle();
    }

    private void mostrarDetalle() {
        int i = tabla.getSelectedRow();
        detalle.setText(i < 0 ? "Seleccione un torneo para ver su estado, inscripciones, encuentros, posiciones y premios." : modelo.getFila(i).historialDetallado());
        detalle.setCaretPosition(0);
    }

    private void inscribir() {
        ejecutar(() -> {
            TorneoInterno t = modelo.seleccion(tabla, "un torneo");
            if (t.getEstado() != EstadoTorneo.INSCRIPCIONES_ABIERTAS) throw new IllegalStateException("El torneo ya no recibe inscripciones.");
            InscripcionTorneo i;
            Socio p = t.getModalidad() == ModalidadTorneo.DOBLES ? (Socio) pareja.getSeleccion() : null;
            if (usuario() instanceof Empleado) i = t.inscribirEmpleado((Empleado) usuario(), p);
            else if (t.getModalidad() == ModalidadTorneo.CONJUNTO) i = t.inscribirEquipo(equipo.getSeleccion());
            else i = t.inscribirSocio((Socio) usuario(), p);
            Dialogos.info(this, "Inscripción registrada: " + i.getEstado().toString().replace('_', ' ').toLowerCase()
                    + (i.isPrioritaria() ? " (cupo preferencial)" : "") + ".");
        }, null);
    }

    private void retirar() {
        TorneoInterno t;
        try {
            t = modelo.seleccion(tabla, "un torneo");
        } catch (IllegalArgumentException e) {
            Dialogos.error(this, e.getMessage());
            return;
        }
        InscripcionTorneo i = mia(t);
        if (i == null) { Dialogos.error(this, "No tiene una inscripción vigente en este torneo."); return; }
        if (!Dialogos.confirmar(this, "¿Retirar la inscripción de " + i.getNombre() + "? Se libera el cupo.")) return;
        ejecutar(() -> t.retirar(i), "Inscripción retirada; el cupo se liberó.");
    }
}
