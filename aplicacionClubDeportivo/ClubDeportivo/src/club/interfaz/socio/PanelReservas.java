package club.interfaz.socio;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.interfaz.comun.Textos;
import club.modelo.Reloj;
import club.modelo.instalaciones.Instalacion;
import club.modelo.instalaciones.Reserva;
import club.modelo.usuarios.Socio;

/** Reservar una instalación (HU-S03) e iniciar el uso de una reserva activa (HU-S05). */
public class PanelReservas extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final Selector<Instalacion> instalacion = new Selector<>("una instalación", Textos::instalacion);
    private final JTextField fecha = Campos.fecha(Reloj.ahora().toLocalDate().plusDays(1));
    private final JTextField inicio = Campos.hora("07:00"), fin = Campos.hora("08:00");
    private final JSpinner jugadores = Campos.entero(2, 1, 30);
    private final Selector<String> modalidad = new Selector<>("la modalidad", s -> s);
    private final ModeloTabla<Reserva> reservas = new ModeloTabla<Reserva>()
            .columna("Instalación", r -> r.getInstalacion().getNombre())
            .columna("Inicio", r -> r.getFechaHoraInicio().toString().replace('T', ' '))
            .columna("Fin", r -> r.getFechaHoraFin().toLocalTime())
            .columna("Jugadores", Reserva::getCantidadJugadores)
            .columna("Modalidad", Reserva::getModalidad)
            .columna("Estado", r -> r.estaActiva(Reloj.ahora()) ? "activa" : "terminada")
            .columna("Partido de práctica", r -> r.getPartidoPractica() == null ? "-" : "programado");
    private final JTable tabla = reservas.crearTabla();

    public PanelReservas(VentanaPrincipal ventana) {
        super(ventana, "Reservas", "Debe estar inscrito en la disciplina de la instalación. Horario del club: lunes a sábado, 05:00 a 23:00.");
        modalidad.setOpciones(Arrays.asList("sencillos", "dobles"));
        JButton reservar = Estilo.botonPrincipal("Reservar");
        reservar.addActionListener(e -> ejecutar(this::reservar, "Reserva creada."));
        JButton iniciar = new JButton("Iniciar el uso de la reserva seleccionada");
        iniciar.addActionListener(e -> ejecutar(() -> reservas.seleccion(tabla, "una reserva").iniciarUso((Socio) usuario(), Reloj.ahora()),
                "Uso de la reserva iniciado. ¡Buen juego!"));
        Formulario f = new Formulario().campo("Instalación:", instalacion).campo("Fecha (AAAA-MM-DD):", fecha)
                .campo("Hora de inicio (HH:mm):", inicio).campo("Hora de fin (HH:mm):", fin)
                .campo("Número de jugadores:", jugadores).campo("Modalidad:", modalidad).botones(reservar);
        f.setBorder(Estilo.grupo("Nueva reserva"));
        add(f, BorderLayout.WEST);
        JScrollPane s = new JScrollPane(tabla);
        s.setBorder(Estilo.grupo("Mis reservas"));
        javax.swing.JPanel derecha = new javax.swing.JPanel(new BorderLayout(0, 6));
        derecha.setOpaque(false);
        derecha.add(s, BorderLayout.CENTER);
        derecha.add(new Formulario().botones(iniciar)
                .completo(Estilo.ayuda("En pádel y en mesas techadas no se puede iniciar el uso si compró una bebida caliente en los últimos 30 minutos.")), BorderLayout.SOUTH);
        add(derecha, BorderLayout.CENTER);
    }

    private void reservar() {
        LocalDate dia = Campos.leerFecha(fecha, "la fecha");
        LocalDateTime ini = dia.atTime(Campos.leerHora(inicio, "La hora de inicio"));
        LocalDateTime hasta = dia.atTime(Campos.leerHora(fin, "La hora de fin"));
        ((Socio) usuario()).reservarInstalacion(instalacion.getSeleccion(), ini, hasta, Campos.leerEntero(jugadores), modalidad.getSeleccion());
    }

    @Override
    public void refrescar() {
        instalacion.setOpciones(sistema().getInstalaciones());
        List<Reserva> mias = new ArrayList<>(((Socio) usuario()).getReservas());
        mias.sort((a, b) -> b.getFechaHoraInicio().compareTo(a.getFechaHoraInicio()));
        reservas.setFilas(mias);
    }
}
