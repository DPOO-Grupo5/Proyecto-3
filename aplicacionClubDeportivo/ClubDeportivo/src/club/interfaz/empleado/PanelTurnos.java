package club.interfaz.empleado;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.DayOfWeek;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.modelo.administracion.SolicitudCambioTurno;
import club.modelo.administracion.Turno;
import club.modelo.usuarios.Empleado;

/** Turnos semanales (HU-E02), solicitud de cambio (HU-E03) y estado de las solicitudes con su motivo (HU-E04). */
public class PanelTurnos extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final ModeloTabla<Turno> turnos = new ModeloTabla<Turno>()
            .columna("Día", t -> Turno.nombreDia(t.getDia())).columna("Inicio", Turno::getHoraInicio).columna("Fin", Turno::getHoraFin);
    private final ModeloTabla<SolicitudCambioTurno> solicitudes = new ModeloTabla<SolicitudCambioTurno>()
            .columna("Turno actual", s -> s.getTurnoActual().toString()).columna("Turno deseado", s -> s.getTurnoDeseado().toString())
            .columna("Estado", SolicitudCambioTurno::getEstado)
            .columna("Motivo del rechazo", s -> s.getMotivoRechazo() == null ? "" : s.getMotivoRechazo());
    private final Selector<Turno> actual = new Selector<>("el turno a cambiar", Turno::toString);
    private final Selector<DayOfWeek> dia = new Selector<>("el día", Turno::nombreDia);
    private final JTextField inicio = Campos.hora("05:00"), fin = Campos.hora("14:00");

    public PanelTurnos(VentanaPrincipal ventana) {
        super(ventana, "Turnos y solicitudes de cambio", "Horario de atención del club: " + Turno.descripcionHorarioDeAtencion()
                + ". Una solicitud queda pendiente hasta que el administrador la apruebe; mientras tanto el turno original sigue vigente.");
        dia.setOpciones(Turno.DIAS_DE_ATENCION);
        JButton solicitar = Estilo.botonPrincipal("Solicitar cambio");
        solicitar.addActionListener(e -> ejecutar(() -> ((Empleado) usuario()).solicitarCambioTurno(actual.getSeleccion(),
                new Turno(dia.getSeleccion(), Campos.leerHora(inicio, "La hora de inicio"), Campos.leerHora(fin, "La hora de fin"))),
                "Solicitud registrada. Queda pendiente de aprobación del administrador."));
        JPanel tablas = new JPanel(new GridLayout(1, 2, 10, 0));
        tablas.setOpaque(false);
        JScrollPane t1 = new JScrollPane(turnos.crearTabla()), t2 = new JScrollPane(solicitudes.crearTabla());
        t1.setBorder(Estilo.grupo("Mis turnos"));
        t2.setBorder(Estilo.grupo("Mis solicitudes de cambio"));
        tablas.add(t1);
        tablas.add(t2);
        add(tablas, BorderLayout.CENTER);
        Formulario f = new Formulario().campo("Turno a cambiar:", actual).campo("Nuevo día:", dia)
                .campo("Nueva hora de inicio (HH:mm):", inicio).campo("Nueva hora de fin (HH:mm):", fin).botones(solicitar);
        f.setBorder(Estilo.grupo("Solicitar un cambio de turno"));
        add(f, BorderLayout.SOUTH);
    }

    @Override
    public void refrescar() {
        Empleado e = (Empleado) usuario();
        turnos.setFilas(e.consultarTurnos());
        actual.setOpciones(e.getTurnos());
        solicitudes.setFilas(e.getSolicitudes());
    }
}
