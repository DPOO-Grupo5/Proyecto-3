package club.interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Dialogos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.modelo.administracion.ProgramacionSemanal;
import club.modelo.administracion.SolicitudCambioTurno;
import club.modelo.administracion.Turno;
import club.modelo.usuarios.Administrador;
import club.modelo.usuarios.Empleado;
import club.modelo.usuarios.Entrenador;

/**
 * Programación semanal de turnos (HU-A11) sobre un borrador que solo se publica si cumple la cobertura mínima,
 * y resolución de solicitudes de cambio de turno (HU-A12).
 */
public class PanelTurnosAdmin extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private ProgramacionSemanal borrador;
    private final ModeloTabla<Map.Entry<Empleado, List<Turno>>> modeloBorrador = new ModeloTabla<Map.Entry<Empleado, List<Turno>>>()
            .columna("Empleado", e -> e.getKey().getNombre()).columna("Rol", e -> e.getKey() instanceof Entrenador ? "entrenador" : "fisioterapeuta")
            .columna("Turnos", e -> { List<String> t = new ArrayList<>(); for (Turno x : e.getValue()) t.add(x.toString()); return String.join(" · ", t); });
    private final JTable tablaBorrador = modeloBorrador.crearTabla();
    private final JLabel cobertura = new JLabel(" ");
    private final Selector<DayOfWeek> dia = new Selector<>("el día", Turno::nombreDia);
    private final JTextField inicio = Campos.hora("05:00"), fin = Campos.hora("14:00");
    private final ModeloTabla<SolicitudCambioTurno> solicitudes = new ModeloTabla<SolicitudCambioTurno>()
            .columna("Empleado", s -> s.getSolicitante().getNombre()).columna("Turno actual", s -> s.getTurnoActual().toString())
            .columna("Turno deseado", s -> s.getTurnoDeseado().toString());
    private final JTable tablaSolicitudes = solicitudes.crearTabla();
    private final JTextField motivo = new JTextField(22);

    public PanelTurnosAdmin(VentanaPrincipal ventana) {
        super(ventana, "Turnos", "La programación exige al menos " + ProgramacionSemanal.MIN_ENTRENADORES + " entrenadores y "
                + ProgramacionSemanal.MIN_FISIOTERAPEUTAS + " fisioterapeuta en todo el horario: " + Turno.descripcionHorarioDeAtencion() + ".");
        dia.setOpciones(Turno.DIAS_DE_ATENCION);
        JButton asignar = new JButton("Asignar turno");
        asignar.addActionListener(e -> consultar(() -> { borrador.asignar(empleadoSeleccionado(), turno()); mostrarBorrador(); }));
        JButton quitar = new JButton("Quitar turno");
        quitar.addActionListener(e -> consultar(() -> { borrador.quitar(empleadoSeleccionado(), turno()); mostrarBorrador(); }));
        JButton descartar = new JButton("Descartar cambios");
        descartar.addActionListener(e -> { borrador = null; refrescar(); });
        JButton publicar = Estilo.botonPrincipal("Publicar programación");
        publicar.addActionListener(e -> {
            if (ejecutar(() -> ((Administrador) usuario()).publicarProgramacion(borrador), "Programación publicada.")) { borrador = null; refrescar(); }
        });
        JButton aprobar = Estilo.botonPrincipal("Aprobar");
        aprobar.addActionListener(e -> resolver(true));
        JButton rechazar = new JButton("Rechazar con motivo");
        rechazar.addActionListener(e -> resolver(false));

        JPanel izquierda = new JPanel(new BorderLayout(0, 6));
        izquierda.setOpaque(false);
        izquierda.setBorder(Estilo.grupo("Borrador de la programación semanal"));
        izquierda.add(new JScrollPane(tablaBorrador), BorderLayout.CENTER);
        izquierda.add(new Formulario().completo(cobertura).campo("Día:", dia).campo("Inicio (HH:mm):", inicio).campo("Fin (HH:mm):", fin)
                .completo(Estilo.ayuda("Seleccione un empleado en la tabla. Los cambios quedan en el borrador hasta publicarlo."))
                .botones(asignar, quitar).botones(publicar, descartar), BorderLayout.SOUTH);
        JPanel derecha = new JPanel(new BorderLayout(0, 6));
        derecha.setOpaque(false);
        derecha.setBorder(Estilo.grupo("Solicitudes de cambio pendientes"));
        derecha.add(new JScrollPane(tablaSolicitudes), BorderLayout.CENTER);
        derecha.add(new Formulario().campo("Motivo (si rechaza):", motivo).botones(aprobar, rechazar)
                .completo(Estilo.ayuda("Una aprobación que deje sin cobertura algún bloque se rechaza automáticamente con ese motivo.")), BorderLayout.SOUTH);
        JPanel centro = new JPanel(new GridLayout(1, 2, 10, 0));
        centro.setOpaque(false);
        centro.add(izquierda);
        centro.add(derecha);
        add(centro, BorderLayout.CENTER);
    }

    private Empleado empleadoSeleccionado() { return modeloBorrador.seleccion(tablaBorrador, "un empleado").getKey(); }

    private Turno turno() {
        return new Turno(dia.getSeleccion(), Campos.leerHora(inicio, "La hora de inicio"), Campos.leerHora(fin, "La hora de fin"));
    }

    private void resolver(boolean aprobar) {
        Administrador admin = (Administrador) usuario();
        ejecutar(() -> {
            SolicitudCambioTurno s = solicitudes.seleccion(tablaSolicitudes, "una solicitud");
            admin.resolverCambioTurno(s, admin.listarEmpleados(sistema()), aprobar, aprobar ? null : Campos.leerTexto(motivo, "el motivo"));
            Dialogos.info(this, "Solicitud " + s.getEstado().toLowerCase() + (s.getMotivoRechazo() == null ? "." : ": " + s.getMotivoRechazo()));
        }, null);
        borrador = null;
        refrescar();
    }

    private void mostrarBorrador() {
        int sel = tablaBorrador.getSelectedRow();
        modeloBorrador.setFilas(new ArrayList<>(borrador.getBorrador().entrySet()));
        if (sel >= 0 && sel < modeloBorrador.getRowCount()) tablaBorrador.setRowSelectionInterval(sel, sel);
        List<String> faltantes = borrador.bloquesSinCobertura();
        cobertura.setText(faltantes.isEmpty() ? "<html><b style='color:#2E7D32'>Cobertura completa: se puede publicar.</b></html>"
                : "<html><b style='color:#C62828'>Bloques sin cobertura (" + faltantes.size() + "):</b> "
                        + String.join(", ", faltantes.subList(0, Math.min(4, faltantes.size()))) + (faltantes.size() > 4 ? "…" : "") + "</html>");
    }

    @Override
    public void refrescar() {
        if (borrador == null) borrador = new ProgramacionSemanal(sistema().getEmpleados());
        mostrarBorrador();
        Administrador admin = (Administrador) usuario();
        solicitudes.setFilas(admin.consultarSolicitudesPendientes(admin.listarEmpleados(sistema())));
    }
}
