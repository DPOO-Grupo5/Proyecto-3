package club.interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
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
import club.modelo.competencias.PartidoCompetencia;
import club.modelo.deportesconjunto.PartidoInterno;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.PartidoPractica;
import club.modelo.entrenamiento.SesionEntrenamiento;
import club.modelo.instalaciones.Reserva;
import club.modelo.tienda.PagoMensualidad;
import club.modelo.usuarios.Administrador;
import club.modelo.usuarios.Entrenador;
import club.modelo.usuarios.Socio;

/**
 * Pagos y reportes: registrar mensualidades (HU-A16), historiales con rango y filtros (HU-A13), reporte de
 * ventas por rubro y periodo (HU-A14) y reporte deportivo (HU-A15).
 */
public class PanelPagosReportes extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private static final String NINGUNO = "(todos)";
    // Mensualidades
    private final Selector<Socio> socioPago = new Selector<>("un socio", Textos::persona);
    private final JSpinner anio = Campos.entero(Reloj.ahora().getYear(), 2000, 2100), mes = Campos.entero(Reloj.ahora().getMonthValue(), 1, 12);
    private final JTextField valor = new JTextField("120000", 10);
    private final ModeloTabla<PagoMensualidad> pagos = new ModeloTabla<PagoMensualidad>()
            .columna("Socio", p -> p.getSocio().getNombre()).columna("Mes", PagoMensualidad::getMes)
            .columna("Valor", p -> Textos.pesos(p.getValor())).columna("Registrado", p -> p.getFechaRegistro().toLocalDate());
    // Historiales
    private final Selector<String> tipoHistorial = new Selector<>("el historial", s -> s);
    private final JTextField desde = Campos.fecha(Reloj.ahora().toLocalDate().minusWeeks(4)), hasta = Campos.fecha(Reloj.ahora().toLocalDate());
    private final Selector<Object> filtroSocio = new Selector<>("un socio", o -> o instanceof Socio ? Textos.persona((Socio) o) : o.toString());
    private final Selector<Object> filtroEntrenador = new Selector<>("un entrenador", o -> o instanceof Entrenador ? Textos.persona((Entrenador) o) : o.toString());
    private final Selector<Object> filtroDisciplina = new Selector<>("una disciplina", o -> o instanceof DisciplinaIndividual ? Textos.disciplina((DisciplinaIndividual) o) : o.toString());
    private final ModeloTabla<String[]> historial = new ModeloTabla<String[]>()
            .columna("Fecha", f -> f[0]).columna("Detalle", f -> f[1]).columna("Responsable", f -> f[2]).columna("Resultado / estado", f -> f[3]);
    // Reportes
    private final Selector<String> rubro = new Selector<>("un rubro", s -> s), periodo = new Selector<>("un periodo", s -> s);
    private final JTextField referencia = Campos.fecha(Reloj.ahora().toLocalDate());
    private final JTextField desdeDeportivo = Campos.fecha(Reloj.ahora().toLocalDate().minusWeeks(8)), hastaDeportivo = Campos.fecha(Reloj.ahora().toLocalDate());
    private final JTextArea reporte = new JTextArea();

    public PanelPagosReportes(VentanaPrincipal ventana) {
        super(ventana, "Pagos y reportes", "Mensualidades, historiales del club y reportes de ventas y deportivos.");
        rubro.setOpciones(Arrays.asList("tienda", "cafeteria", "mensualidad"));
        periodo.setOpciones(Arrays.asList("diario", "semanal", "mensual"));
        tipoHistorial.setOpciones(Arrays.asList("Reservas", "Sesiones de entrenamiento", "Partidos internos y oficiales", "Partidos de práctica"));
        reporte.setEditable(false);
        reporte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Mensualidades", mensualidades());
        pestanas.addTab("Historiales", historiales());
        pestanas.addTab("Reportes de ventas y deportivos", reportes());
        add(pestanas, BorderLayout.CENTER);
    }

    private Administrador admin() { return (Administrador) usuario(); }

    private JPanel mensualidades() {
        JButton registrar = Estilo.botonPrincipal("Registrar pago");
        registrar.addActionListener(e -> ejecutar(() -> admin().registrarPagoMensualidad(sistema(), socioPago.getSeleccion().getLogin(),
                YearMonth.of(Campos.leerEntero(anio), Campos.leerEntero(mes)), Campos.leerDecimal(valor, "El valor")), "Pago registrado en el rubro mensualidades."));
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        p.add(new Formulario().campo("Socio:", socioPago).campo("Año:", anio).campo("Mes:", mes).campo("Valor:", valor).botones(registrar), BorderLayout.NORTH);
        p.add(new JScrollPane(pagos.crearTabla()), BorderLayout.CENTER);
        return p;
    }

    private JPanel historiales() {
        JButton consultar = Estilo.botonPrincipal("Consultar");
        consultar.addActionListener(e -> consultar(this::consultarHistorial));
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        p.add(new Formulario().campo("Historial:", tipoHistorial).campo("Desde:", desde).campo("Hasta:", hasta)
                .campo("Socio:", filtroSocio).campo("Entrenador:", filtroEntrenador).campo("Disciplina:", filtroDisciplina)
                .completo(Estilo.ayuda("Cada historial usa los filtros que le aplican; un rango invertido se rechaza.")).botones(consultar), BorderLayout.NORTH);
        p.add(new JScrollPane(historial.crearTabla()), BorderLayout.CENTER);
        return p;
    }

    private JPanel reportes() {
        JButton ventas = Estilo.botonPrincipal("Reporte de ventas");
        ventas.addActionListener(e -> consultar(() -> mostrar(admin().reporteVentasDetallado(sistema(), rubro.getSeleccion(), periodo.getSeleccion(),
                Campos.leerFecha(referencia, "la fecha de referencia")))));
        JButton deportivo = Estilo.botonPrincipal("Reporte deportivo");
        deportivo.addActionListener(e -> consultar(() -> mostrar(admin().reporteDeportivo(sistema(), Campos.leerFecha(desdeDeportivo, "Desde"),
                Campos.leerFecha(hastaDeportivo, "Hasta")))));
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setBorder(Estilo.margen(8));
        p.add(new Formulario().campo("Rubro:", rubro).campo("Periodo:", periodo).campo("Fecha de referencia:", referencia).botones(ventas)
                .campo("Desde (deportivo):", desdeDeportivo).campo("Hasta (deportivo):", hastaDeportivo).botones(deportivo), BorderLayout.NORTH);
        p.add(new JScrollPane(reporte), BorderLayout.CENTER);
        return p;
    }

    private void mostrar(String texto) {
        reporte.setText(texto);
        reporte.setCaretPosition(0);
    }

    private void consultarHistorial() {
        LocalDate d = Campos.leerFecha(desde, "Desde"), h = Campos.leerFecha(hasta, "Hasta");
        Socio socio = filtroSocio.getSeleccion() instanceof Socio ? (Socio) filtroSocio.getSeleccion() : null;
        Entrenador entrenador = filtroEntrenador.getSeleccion() instanceof Entrenador ? (Entrenador) filtroEntrenador.getSeleccion() : null;
        DisciplinaIndividual disciplina = filtroDisciplina.getSeleccion() instanceof DisciplinaIndividual ? (DisciplinaIndividual) filtroDisciplina.getSeleccion() : null;
        List<String[]> filas = new ArrayList<>();
        switch (tipoHistorial.getSeleccion()) {
            case "Reservas":
                for (Reserva r : admin().historialReservas(sistema(), d, h, socio, disciplina))
                    filas.add(new String[] { r.getFechaHoraInicio().toString().replace('T', ' '), r.getInstalacion().getNombre() + " · " + r.getCantidadJugadores() + " jugadores",
                            r.getSocioResponsable() == null ? "-" : r.getSocioResponsable().getNombre(), r.getPartidoPractica() == null ? "" : "con partido de práctica" });
                break;
            case "Sesiones de entrenamiento":
                for (SesionEntrenamiento s : admin().historialSesiones(sistema(), d, h, entrenador, disciplina))
                    filas.add(new String[] { s.getFechaHora().toString().replace('T', ' '), s.getTipo() + " · " + s.getInstalacion().getNombre(),
                            s.getEntrenador().getNombre(), s.getConvocados().size() + " convocados, " + s.getAsistencias().size() + " registros" });
                break;
            case "Partidos internos y oficiales":
                for (PartidoInterno p : admin().historialPartidosInternos(sistema(), d, h, entrenador))
                    filas.add(new String[] { p.getFechaHora().toString().replace('T', ' '), "Interno · " + p.getEquipoLocal().getNombre() + " vs " + p.getEquipoVisitante().getNombre(),
                            p.getEntrenador() == null ? "-" : p.getEntrenador().getNombre(), p.isFinalizado() ? p.getMarcadorFinal() : "pendiente" });
                for (PartidoCompetencia p : admin().historialPartidosCompetencia(sistema(), d, h, entrenador))
                    filas.add(new String[] { String.valueOf(p.getFecha()), p.getCompetencia().getNombre() + " · " + Textos.equiposDe(p),
                            p.getEntrenadorResponsable() == null ? "-" : p.getEntrenadorResponsable().getNombre(), p.getMarcador() });
                break;
            default:
                for (PartidoPractica p : admin().historialPracticas(sistema(), d, h, socio, disciplina))
                    filas.add(new String[] { p.getFechaHora().toString().replace('T', ' '), Textos.disciplina(p.getDisciplina()) + " · " + Textos.participantes(p),
                            p.getEntrenadorParticipante() == null ? "-" : p.getEntrenadorParticipante().getNombre(), p.isResultadoRegistrado() ? "con resultado" : "sin resultado" });
        }
        filas.sort((a, b) -> b[0].compareTo(a[0]));
        historial.setFilas(filas);
        if (filas.isEmpty()) club.interfaz.comun.Dialogos.info(this, "No hay registros en ese periodo con esos filtros.");
    }

    @Override
    public void refrescar() {
        socioPago.setOpciones(sistema().getSocios());
        List<PagoMensualidad> lista = new ArrayList<>(sistema().getPagosMensualidad());
        lista.sort((a, b) -> b.getFechaRegistro().compareTo(a.getFechaRegistro()));
        pagos.setFilas(lista);
        List<Object> s = new ArrayList<>(); s.add(NINGUNO); s.addAll(sistema().getSocios()); filtroSocio.setOpciones(s);
        List<Object> en = new ArrayList<>(); en.add(NINGUNO); en.addAll(sistema().getEntrenadores()); filtroEntrenador.setOpciones(en);
        List<Object> di = new ArrayList<>(); di.add(NINGUNO); di.addAll(sistema().getDisciplinas()); filtroDisciplina.setOpciones(di);
    }
}
