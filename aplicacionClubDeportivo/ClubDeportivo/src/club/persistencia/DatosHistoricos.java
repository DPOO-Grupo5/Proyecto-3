package club.persistencia;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import club.modelo.Reloj;
import club.modelo.SistemaClub;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesconjunto.EstadisticaJugadorFutbol;
import club.modelo.deportesconjunto.EstadisticaJugadorPartido;
import club.modelo.deportesconjunto.PartidoInterno;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.EstadisticaIndividual;
import club.modelo.deportesindividuales.EstadisticaTenisPadel;
import club.modelo.deportesindividuales.InscripcionDisciplina;
import club.modelo.deportesindividuales.PartidoPractica;
import club.modelo.entrenamiento.SesionEntrenamiento;
import club.modelo.deportesindividuales.Tenis;
import club.modelo.instalaciones.CanchaConjunto;
import club.modelo.instalaciones.Instalacion;
import club.modelo.instalaciones.Reserva;
import club.modelo.tienda.Producto;
import club.modelo.cafeteria.ProductoCafeteria;
import club.modelo.tienda.ProductoTienda;
import club.modelo.tienda.Transaccion;
import club.modelo.usuarios.Administrador;
import club.modelo.usuarios.Entrenador;
import club.modelo.usuarios.Socio;

/**
 * Historial de demostración para las visualizaciones del Proyecto 3: las semanas anteriores a la fecha de
 * generación se recorren con el {@link Reloj} fijado en cada momento y se usan las mismas operaciones que la
 * interfaz (reservas, prácticas, partidos internos, sesiones, compras y mensualidades), de modo que los datos
 * respetan todas las reglas del club. La generación es determinista (semilla fija).
 */
public final class DatosHistoricos {
    private DatosHistoricos() { }

    /** Número de semanas de historia hacia atrás. */
    public static final int SEMANAS = 8;

    public static void generar(SistemaClub sistema) {
        LocalDateTime relojPrevio = Reloj.fijado();
        LocalDate hoy = Reloj.ahora().toLocalDate();
        Random azar = new Random(2026);
        try {
            LocalDate lunesInicial = inicioHistorial(hoy);
            for (int semana = 0; semana < SEMANAS; semana++) {
                LocalDate lunes = lunesInicial.plusWeeks(semana);
                practicasDeTenis(sistema, lunes, semana, azar);
                partidoInterno(sistema, lunes.plusDays(5), semana, azar);
                sesionesDeEquipo(sistema, lunes, semana, azar);
            }
            partidosOficialesJugados(sistema, hoy);
            compras(sistema, hoy.minusDays(21), hoy.minusDays(1), azar);
            mensualidades(sistema, hoy, azar);
            pendientesParaDemostrar(sistema, hoy);
        } finally {
            if (relojPrevio == null) Reloj.usarRelojDelSistema(); else Reloj.fijar(relojPrevio);
        }
    }

    /** Lunes en que empieza el historial de demostración. */
    public static LocalDate inicioHistorial(LocalDate hoy) {
        return hoy.with(DayOfWeek.MONDAY).minusWeeks(SEMANAS);
    }

    private static Socio socio(SistemaClub s, String login) { return (Socio) s.buscarUsuario(login); }
    private static Entrenador entrenador(SistemaClub s, String login) { return (Entrenador) s.buscarUsuario(login); }

    private static <T> T buscar(List<? extends T> lista, Class<?> tipo) {
        for (T x : lista) if (tipo.isInstance(x)) return x;
        return null;
    }

    /** Ana juega dos prácticas de tenis por semana (contra Juan el martes y contra Pablo el jueves). */
    private static void practicasDeTenis(SistemaClub sistema, LocalDate lunes, int semana, Random azar) {
        DisciplinaIndividual tenis = buscar(sistema.getDisciplinas(), Tenis.class);
        Instalacion cancha = tenis.getInstalaciones().get(0);
        Socio ana = socio(sistema, "socio.demo"), juan = socio(sistema, "socio.demo2"), pablo = socio(sistema, "jugador01");
        Entrenador entrenador = entrenador(sistema, "entrenador.demo");
        int hora = 6 + (semana * 5) % 14;
        practica(entrenador, ana, juan, cancha, lunes.plusDays(1).atTime(hora, 0), azar.nextInt(10) < 4);
        practica(entrenador, ana, pablo, cancha, lunes.plusDays(3).atTime(20 - (semana * 3) % 12, 0), azar.nextInt(10) < 7);
        // Juan y Pablo no tienen niveles adyacentes: juegan con un entrenador presente.
        if (semana % 2 == 0) practica(entrenador, pablo, juan, tenis.getInstalaciones().get(1), lunes.plusDays(4).atTime(9 + semana, 0), azar.nextInt(10) < 3, entrenador);
    }

    private static void practica(Entrenador registra, Socio local, Socio rival, Instalacion cancha, LocalDateTime inicio, boolean ganaLocal) {
        practica(registra, local, rival, cancha, inicio, ganaLocal, null);
    }

    private static void practica(Entrenador registra, Socio local, Socio rival, Instalacion cancha, LocalDateTime inicio,
                                 boolean ganaLocal, Entrenador acompanante) {
        Reloj.fijar(inicio.minusHours(2));
        Reserva r = local.reservarInstalacion(cancha, inicio, inicio.plusHours(1), 2, "sencillos");
        PartidoPractica p = local.programarPartidoPractica(r, Arrays.asList(rival), acompanante);
        Reloj.fijar(inicio.plusMinutes(70));
        List<EstadisticaIndividual> stats = new ArrayList<>();
        for (InscripcionDisciplina i : p.getParticipantes()) {
            boolean gana = (i.getSocio() == local) == ganaLocal;
            stats.add(new EstadisticaTenisPadel(gana ? 2 : (inicio.getDayOfMonth() % 2), gana ? 12 : 7, gana ? 3 : 1, gana ? 4 : 9));
        }
        registra.registrarResultadoPractica(p, stats);
    }

    /** Un partido interno A vs B cada sábado, con goles y asistencias por jugador. */
    private static void partidoInterno(SistemaClub sistema, LocalDate sabado, int semana, Random azar) {
        Equipo a = sistema.getEquiposActivos().get(0), b = sistema.getEquiposActivos().get(1);
        Entrenador entrenador = entrenador(sistema, "entrenador2.demo");
        LocalDateTime hora = sabado.atTime(9, 0);
        Reloj.fijar(hora.minusDays(2));
        PartidoInterno p = entrenador.programarPartidoInterno(semana % 2 == 0 ? a : b, semana % 2 == 0 ? b : a, hora);
        p.definirAlineacion(a, jugadores(a));
        p.definirAlineacion(b, jugadores(b));
        int golesLocal = azar.nextInt(4), golesVisitante = azar.nextInt(4);
        List<EstadisticaJugadorPartido> stats = new ArrayList<>();
        repartirGoles(stats, p.getAlineacion(p.getEquipoLocal()), golesLocal, azar);
        repartirGoles(stats, p.getAlineacion(p.getEquipoVisitante()), golesVisitante, azar);
        Reloj.fijar(hora.plusHours(2));
        entrenador.registrarResultadoInterno(p, golesLocal, golesVisitante, stats);
    }

    private static List<Socio> jugadores(Equipo e) {
        List<Socio> lista = new ArrayList<>();
        e.getInscripcionesActivas().forEach(i -> lista.add(i.getSocio()));
        return lista;
    }

    /** Los goles se reparten entre los jugadores de campo (el portero no marca); cada gol puede tener asistencia. */
    private static void repartirGoles(List<EstadisticaJugadorPartido> stats, List<Socio> alineados, int goles, Random azar) {
        int n = alineados.size();
        int[] g = new int[n], as = new int[n];
        for (int k = 0; k < goles; k++) {
            int autor = 1 + azar.nextInt(n - 1);
            g[autor]++;
            int asistente = 1 + azar.nextInt(n - 1);
            if (asistente != autor) as[asistente]++;
        }
        for (int k = 0; k < n; k++)
            if (g[k] > 0 || as[k] > 0) stats.add(new EstadisticaJugadorFutbol(alineados.get(k), g[k], as[k], 0, 0));
    }

    /** Los partidos oficiales con visto bueno cuya fecha ya pasó se registran con un marcador (lo hace el entrenador responsable). */
    private static void partidosOficialesJugados(SistemaClub sistema, LocalDate hoy) {
        int k = 0;
        for (club.modelo.competencias.Competencia c : sistema.getCompetencias())
            for (club.modelo.competencias.PartidoCompetencia p : c.getPartidos()) {
                if (!p.isProgramado() || p.isFinalizado() || p.getFecha() == null || !p.getFecha().isBefore(hoy)) continue;
                Reloj.fijar(p.getFecha().atTime(18, 0));
                p.getEntrenadorResponsable().registrarResultadoOficial(p, 2 + k % 2, 1);
                k++;
            }
        // El siguiente partido propuesto recibe el visto bueno para la próxima semana, para que el entrenador
        // responsable pueda registrar un resultado oficial desde la interfaz (HU-T09).
        Reloj.fijar(hoy.atTime(8, 0));
        Administrador admin = (Administrador) sistema.buscarUsuario("admin");
        for (club.modelo.competencias.Competencia c : sistema.getCompetencias())
            for (club.modelo.competencias.PartidoCompetencia p : c.getPartidos())
                if (!p.isProgramado()) {
                    admin.programarPartidoOficial(p, hoy.plusDays(7), "Estadio Séneca", entrenador(sistema, "entrenador.demo"));
                    return;
                }
    }

    /**
     * Deja operaciones a medio camino para poder demostrar desde la interfaz las historias que las completan:
     * una práctica jugada sin resultado (HU-T10), un partido interno disputado sin resultado (HU-T06), una sesión
     * finalizada sin asistencia (HU-T02), una sugerencia de producto (HU-A10) y una solicitud de cambio de turno (HU-A12).
     */
    private static void pendientesParaDemostrar(SistemaClub sistema, LocalDate hoy) {
        LocalDate ayer = hoy.minusDays(1).getDayOfWeek() == DayOfWeek.SUNDAY ? hoy.minusDays(2) : hoy.minusDays(1);
        DisciplinaIndividual tenis = buscar(sistema.getDisciplinas(), Tenis.class);
        Socio ana = socio(sistema, "socio.demo"), juan = socio(sistema, "socio.demo2");
        LocalDateTime inicio = ayer.atTime(19, 0);
        Reloj.fijar(inicio.minusHours(3));
        Reserva r = ana.reservarInstalacion(tenis.getInstalaciones().get(1), inicio, inicio.plusHours(1), 2, "sencillos");
        ana.programarPartidoPractica(r, Arrays.asList(juan), null);

        Equipo a = sistema.getEquiposActivos().get(0), b = sistema.getEquiposActivos().get(1);
        Entrenador entrenador = entrenador(sistema, "entrenador.demo");
        LocalDateTime hora = ayer.atTime(20, 0);
        Reloj.fijar(hora.minusDays(1));
        PartidoInterno p = entrenador.programarPartidoInterno(a, b, hora);
        p.definirAlineacion(a, jugadores(a));
        p.definirAlineacion(b, jugadores(b));
        Instalacion cancha = buscar(sistema.getInstalaciones(), CanchaConjunto.class);
        entrenador.planearSesionEquipo(ayer.atTime(7, 0), 60, cancha, a);

        Reloj.fijar(hoy.atTime(7, 0));
        ((club.modelo.usuarios.Empleado) sistema.buscarUsuario("fisio.demo")).sugerirProducto(
                new club.modelo.cafeteria.Bebida("Agua de coco", 6000, false), "Hidratación natural después de entrenar.");
        club.modelo.usuarios.Empleado e5 = (club.modelo.usuarios.Empleado) sistema.buscarUsuario("entrenador5.demo");
        e5.solicitarCambioTurno(e5.getTurnos().get(0), new club.modelo.administracion.Turno(DayOfWeek.TUESDAY,
                java.time.LocalTime.of(5, 0), java.time.LocalTime.of(14, 0)));
    }

    /** Dos sesiones por semana para cada equipo; la asistencia varía según la semana. */
    private static void sesionesDeEquipo(SistemaClub sistema, LocalDate lunes, int semana, Random azar) {
        Instalacion cancha = buscar(sistema.getInstalaciones(), CanchaConjunto.class);
        Entrenador e1 = entrenador(sistema, "entrenador.demo"), e3 = entrenador(sistema, "entrenador3.demo");
        Equipo a = sistema.getEquiposActivos().get(0), b = sistema.getEquiposActivos().get(1);
        for (int k = 0; k < 2; k++) {
            LocalDate dia = lunes.plusDays(k == 0 ? 0 : 2);
            sesion(e1, cancha, a, dia.atTime(16, 0), 0.65 + 0.04 * semana, azar);
            sesion(e3, cancha, b, dia.atTime(18, 0), 0.9 - 0.03 * semana, azar);
        }
    }

    private static void sesion(Entrenador entrenador, Instalacion cancha, Equipo equipo, LocalDateTime inicio, double probAsistencia, Random azar) {
        Reloj.fijar(inicio.minusDays(1));
        SesionEntrenamiento s = entrenador.planearSesionEquipo(inicio, 90, cancha, equipo);
        Reloj.fijar(inicio.plusMinutes(100));
        for (Socio j : s.getConvocados()) {
            double x = azar.nextDouble();
            String estado = x < probAsistencia ? "asistió" : x < probAsistencia + 0.08 ? "llegó tarde" : "faltó";
            Integer nota = "faltó".equals(estado) ? null : 3 + azar.nextInt(3);
            entrenador.registrarAsistencia(s, j, estado, nota, null);
        }
    }

    /** Compras diarias en la tienda y la cafetería (sin promociones, con propina del 10 % en cafetería). */
    private static void compras(SistemaClub sistema, LocalDate desde, LocalDate hasta, Random azar) {
        Administrador admin = (Administrador) sistema.buscarUsuario("admin");
        List<Producto> tienda = new ArrayList<>(), cafeteria = new ArrayList<>();
        for (Producto p : sistema.getProductos()) {
            if (p instanceof ProductoTienda) tienda.add(p);
            else if (p instanceof ProductoCafeteria) cafeteria.add(p);
        }
        List<Socio> socios = sistema.getSocios();
        for (LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1)) {
            if (dia.getDayOfWeek() == DayOfWeek.SUNDAY) continue;
            int ventasCafe = 2 + azar.nextInt(4), ventasTienda = azar.nextInt(3);
            for (int k = 0; k < ventasCafe; k++)
                comprar(admin, socios.get(azar.nextInt(socios.size())), "cafeteria", cafeteria, dia.atTime(6 + k * 3, 10), azar);
            for (int k = 0; k < ventasTienda; k++)
                comprar(admin, socios.get(azar.nextInt(socios.size())), "tienda", tienda, dia.atTime(12 + k * 2, 30), azar);
        }
    }

    private static void comprar(Administrador admin, Socio socio, String rubro, List<Producto> catalogo, LocalDateTime cuando, Random azar) {
        Reloj.fijar(cuando);
        Producto p = catalogo.get(azar.nextInt(catalogo.size()));
        int cantidad = 1 + azar.nextInt(2);
        if (p.getCantidadTotal() < cantidad) admin.reabastecer(p, "cafeteria".equals(rubro) ? "cafeteria" : "tienda", 20);
        Transaccion t = socio.iniciarTransaccion(null, rubro);
        t.agregarDetalle(p, cantidad);
        if ("cafeteria".equals(rubro)) t.calcularPropina(10);
        t.confirmar();
    }

    /** Mensualidades del mes anterior y del actual, registradas en los primeros días hábiles de cada mes. */
    private static void mensualidades(SistemaClub sistema, LocalDate hoy, Random azar) {
        Administrador admin = (Administrador) sistema.buscarUsuario("admin");
        for (YearMonth mes : Arrays.asList(YearMonth.from(hoy).minusMonths(1), YearMonth.from(hoy))) {
            List<Socio> socios = sistema.getSocios();
            for (int k = 0; k < socios.size(); k++) {
                LocalDate dia = mes.atDay(1 + k % 5);
                if (!dia.isBefore(hoy)) continue;
                Reloj.fijar(dia.atTime(10, 0));
                admin.registrarPagoMensualidad(sistema, socios.get(k).getLogin(), mes, 120000);
            }
        }
    }
}
