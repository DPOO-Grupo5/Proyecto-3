package club.modelo.analitica;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import club.modelo.SistemaClub;
import club.modelo.deportesconjunto.Baloncesto;
import club.modelo.competencias.Competencia;
import club.modelo.deportesconjunto.DeporteConjunto;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.competencias.EquipoCompetencia;
import club.modelo.deportesconjunto.EstadisticaJugadorBaloncesto;
import club.modelo.deportesconjunto.EstadisticaJugadorFutbol;
import club.modelo.deportesconjunto.EstadisticaJugadorPartido;
import club.modelo.deportesconjunto.EstadisticaJugadorVoleibol;
import club.modelo.deportesconjunto.Futbol;
import club.modelo.competencias.PartidoCompetencia;
import club.modelo.deportesconjunto.PartidoInterno;
import club.modelo.deportesconjunto.Voleibol;
import club.modelo.entrenamiento.Asistencia;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.InscripcionDisciplina;
import club.modelo.deportesindividuales.PartidoPractica;
import club.modelo.entrenamiento.SesionEntrenamiento;
import club.modelo.instalaciones.Instalacion;
import club.modelo.instalaciones.Reserva;
import club.modelo.tienda.PagoMensualidad;
import club.modelo.tienda.Transaccion;
import club.modelo.usuarios.Socio;
import club.modelo.usuarios.Usuario;

/**
 * Consultas que alimentan las visualizaciones del Proyecto 3. Solo leen el estado del sistema: no cambian nada
 * y no saben nada de Swing, por lo que se prueban con JUnit y la interfaz solo dibuja lo que devuelven.
 */
public class AnaliticaClub {

    /** Filtro por tipo de competencia para los partidos de un equipo. */
    public enum TipoPartido {
        TODOS("Todos"), INTERNOS("Partidos internos"), OFICIALES("Competencias oficiales");
        private final String etiqueta;
        TipoPartido(String etiqueta) { this.etiqueta = etiqueta; }
        @Override public String toString() { return etiqueta; }
    }

    /** Conteo de victorias, derrotas y empates. */
    public static final class ConteoResultados {
        private int victorias, derrotas, empates;
        public int getVictorias() { return victorias; }
        public int getDerrotas() { return derrotas; }
        public int getEmpates() { return empates; }
        public int getTotal() { return victorias + derrotas + empates; }
        void sumar(int propios, int rival) {
            if (propios > rival) victorias++; else if (propios < rival) derrotas++; else empates++;
        }
    }

    /** Un punto de una serie temporal (fecha y valor). */
    public static final class Punto {
        private final LocalDate fecha;
        private final double valor;
        public Punto(LocalDate fecha, double valor) { this.fecha = fecha; this.valor = valor; }
        public LocalDate getFecha() { return fecha; }
        public double getValor() { return valor; }
    }

    public static final List<String> RUBROS = Collections.unmodifiableList(Arrays.asList("tienda", "cafeteria", "mensualidad"));
    /** Horario de atención (lunes a sábado, 05:00–23:00): filas y columnas del mapa de ocupación. */
    public static final int HORA_APERTURA = 5, HORA_CIERRE = 23;

    private final SistemaClub sistema;

    public AnaliticaClub(SistemaClub sistema) {
        if (sistema == null) throw new IllegalArgumentException("El sistema es obligatorio.");
        this.sistema = sistema;
    }

    private static void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde))
            throw new IllegalArgumentException("La fecha final es anterior a la inicial.");
    }

    private static boolean enRango(LocalDate dia, LocalDate desde, LocalDate hasta) {
        return dia != null && (desde == null || !dia.isBefore(desde)) && (hasta == null || !dia.isAfter(hasta));
    }

    // ================================================================ GRÁFICA 1: pastel de resultados
    /** Victorias, derrotas y empates de un equipo en partidos internos y oficiales finalizados del rango. */
    public ConteoResultados resultadosEquipo(Equipo equipo, TipoPartido tipo, LocalDate desde, LocalDate hasta) {
        if (equipo == null) throw new IllegalArgumentException("Seleccione un equipo.");
        validarRango(desde, hasta);
        ConteoResultados c = new ConteoResultados();
        if (tipo != TipoPartido.OFICIALES) {
            for (PartidoInterno p : equipo.getPartidosInternos()) {
                if (!p.isFinalizado() || !enRango(p.getFechaHora().toLocalDate(), desde, hasta)) continue;
                boolean local = p.getEquipoLocal() == equipo;
                c.sumar(local ? p.getMarcadorLocal() : p.getMarcadorVisitante(), local ? p.getMarcadorVisitante() : p.getMarcadorLocal());
            }
        }
        if (tipo != TipoPartido.INTERNOS) {
            for (PartidoCompetencia p : partidosOficiales(equipo)) {
                if (!p.isFinalizado() || !enRango(p.getFecha(), desde, hasta)) continue;
                boolean local = p.getEquipos().indexOf(equipo) == 0;
                c.sumar(local ? p.getMarcadorLocal() : p.getMarcadorVisitante(), local ? p.getMarcadorVisitante() : p.getMarcadorLocal());
            }
        }
        return c;
    }

    /** Victorias y derrotas de un socio en sus partidos de práctica de una disciplina (no hay empates en sets). */
    public ConteoResultados resultadosJugador(Socio socio, DisciplinaIndividual disciplina, LocalDate desde, LocalDate hasta) {
        if (socio == null || disciplina == null) throw new IllegalArgumentException("Seleccione un jugador y una disciplina.");
        ConteoResultados c = new ConteoResultados();
        for (PartidoPractica p : socio.historialPracticas(disciplina, desde, hasta)) {
            boolean ladoA = false;
            for (InscripcionDisciplina i : p.getLadoA()) if (i.getSocio() == socio) ladoA = true;
            c.sumar(ladoA ? p.getSetsLadoA() : p.getSetsLadoB(), ladoA ? p.getSetsLadoB() : p.getSetsLadoA());
        }
        return c;
    }

    private List<PartidoCompetencia> partidosOficiales(EquipoCompetencia equipo) {
        List<PartidoCompetencia> lista = new ArrayList<>();
        for (Competencia c : sistema.getCompetencias())
            for (PartidoCompetencia p : c.getPartidos()) if (p.getEquipos().contains(equipo)) lista.add(p);
        return lista;
    }

    // ================================================================ GRÁFICA 2a: barras de desempeño por jugador
    /** Estadísticas que se pueden comparar según el deporte del equipo. */
    public static List<String> estadisticasDisponibles(DeporteConjunto deporte) {
        if (deporte instanceof Futbol) return Arrays.asList("Goles", "Asistencias", "Tarjetas amarillas");
        if (deporte instanceof Baloncesto) return Arrays.asList("Puntos", "Rebotes");
        if (deporte instanceof Voleibol) return Arrays.asList("Aces", "Bloqueos");
        return Collections.emptyList();
    }

    /**
     * Total de una estadística por jugador del equipo (incluye a los jugadores activos sin registros, con 0),
     * sumando los partidos internos y oficiales finalizados del rango.
     */
    public Map<String, Integer> estadisticaPorJugador(Equipo equipo, String estadistica, TipoPartido tipo, LocalDate desde, LocalDate hasta) {
        if (equipo == null) throw new IllegalArgumentException("Seleccione un equipo.");
        if (!estadisticasDisponibles(equipo.getDeporte()).contains(estadistica))
            throw new IllegalArgumentException("La estadística no corresponde al deporte del equipo.");
        validarRango(desde, hasta);
        Map<String, Integer> totales = new LinkedHashMap<>();
        equipo.getInscripcionesActivas().forEach(i -> totales.put(i.getSocio().getNombre(), 0));
        List<EstadisticaJugadorPartido> registros = new ArrayList<>();
        if (tipo != TipoPartido.OFICIALES)
            for (PartidoInterno p : equipo.getPartidosInternos())
                if (p.isFinalizado() && enRango(p.getFechaHora().toLocalDate(), desde, hasta)) registros.addAll(p.getEstadisticas());
        if (tipo != TipoPartido.INTERNOS)
            for (PartidoCompetencia p : partidosOficiales(equipo))
                if (p.isFinalizado() && enRango(p.getFecha(), desde, hasta)) registros.addAll(p.getEstadisticas());
        for (EstadisticaJugadorPartido e : registros) {
            if (e.getJugador() == null || !totales.containsKey(e.getJugador().getNombre())) continue;
            totales.merge(e.getJugador().getNombre(), valor(e, estadistica), Integer::sum);
        }
        return totales;
    }

    private static int valor(EstadisticaJugadorPartido e, String estadistica) {
        switch (estadistica) {
            case "Goles": return e instanceof EstadisticaJugadorFutbol ? ((EstadisticaJugadorFutbol) e).getGoles() : 0;
            case "Asistencias": return e instanceof EstadisticaJugadorFutbol ? ((EstadisticaJugadorFutbol) e).getAsistencias() : 0;
            case "Tarjetas amarillas": return e instanceof EstadisticaJugadorFutbol ? ((EstadisticaJugadorFutbol) e).getTarjetasAmarillas() : 0;
            case "Puntos": return e instanceof EstadisticaJugadorBaloncesto ? ((EstadisticaJugadorBaloncesto) e).getPuntos() : 0;
            case "Rebotes": return e instanceof EstadisticaJugadorBaloncesto ? ((EstadisticaJugadorBaloncesto) e).getRebotes() : 0;
            case "Aces": return e instanceof EstadisticaJugadorVoleibol ? ((EstadisticaJugadorVoleibol) e).getAces() : 0;
            case "Bloqueos": return e instanceof EstadisticaJugadorVoleibol ? ((EstadisticaJugadorVoleibol) e).getBloqueos() : 0;
            default: return 0;
        }
    }

    // ================================================================ GRÁFICA 2b: barras de ingresos sin impuestos
    /**
     * Ingresos netos por rubro en cada uno de los {@code dias} días desde {@code inicio}. Para tienda y cafetería
     * se descuentan los impuestos (IVA o impuesto al consumo) y la propina, que no es ingreso del club; las
     * mensualidades no tienen impuestos. Devuelve rubro → arreglo con un valor por día.
     */
    public Map<String, double[]> ingresosPorRubro(LocalDate inicio, int dias) {
        if (inicio == null) throw new IllegalArgumentException("La fecha inicial es obligatoria.");
        if (dias <= 0) throw new IllegalArgumentException("El número de días debe ser positivo.");
        Map<String, double[]> r = new LinkedHashMap<>();
        for (String rubro : RUBROS) r.put(rubro, new double[dias]);
        for (Usuario u : sistema.getUsuarios().values()) {
            for (Transaccion t : u.consultarHistorialCompras()) {
                if (t == null || !t.isConfirmada() || t.getFechaHora() == null || !r.containsKey(t.getRubro())) continue;
                long k = ChronoUnit.DAYS.between(inicio, t.getFechaHora().toLocalDate());
                if (k >= 0 && k < dias) r.get(t.getRubro())[(int) k] += t.getTotal() - t.getImpuestos() - t.getPropina();
            }
        }
        for (PagoMensualidad p : sistema.getPagosMensualidad()) {
            long k = ChronoUnit.DAYS.between(inicio, p.getFechaRegistro().toLocalDate());
            if (k >= 0 && k < dias) r.get("mensualidad")[(int) k] += p.getValor();
        }
        return r;
    }

    // ================================================================ GRÁFICA 3a: líneas de evolución del ranking
    /**
     * Evolución del ELO de un socio en una disciplina: un punto por día con cambio (el último valor del día),
     * a partir del historial de ranking que guarda la inscripción.
     */
    public List<Punto> evolucionRanking(Socio socio, DisciplinaIndividual disciplina, LocalDate desde, LocalDate hasta) {
        if (socio == null || disciplina == null) throw new IllegalArgumentException("Seleccione un jugador y una disciplina.");
        validarRango(desde, hasta);
        InscripcionDisciplina i = socio.inscripcionEn(disciplina);
        if (i == null) throw new IllegalStateException(socio.getNombre() + " no está inscrito en " + disciplina.getClass().getSimpleName() + ".");
        TreeMap<LocalDate, Double> porDia = new TreeMap<>();
        for (String registro : i.getHistorialRanking()) {
            int sep = registro.lastIndexOf(':');
            if (sep < 0) continue;
            try {
                LocalDate dia = LocalDate.parse(registro.substring(0, sep).trim());
                double elo = Double.parseDouble(registro.substring(sep + 1).trim());
                if (enRango(dia, desde, hasta)) porDia.put(dia, elo);
            } catch (RuntimeException e) {
                // Registro con formato inválido: se ignora.
            }
        }
        List<Punto> puntos = new ArrayList<>();
        porDia.forEach((dia, elo) -> puntos.add(new Punto(dia, elo)));
        return puntos;
    }

    // ================================================================ GRÁFICA 3b: líneas de asistencia semanal
    /**
     * Porcentaje de asistencia del equipo a sus sesiones de entrenamiento por semana (lunes a domingo), entre los
     * registros de asistencia de esas sesiones. «Llegó tarde» cuenta como asistencia. Las semanas sin registros
     * no aparecen.
     */
    public List<Punto> asistenciaSemanal(Equipo equipo, LocalDate desde, LocalDate hasta) {
        if (equipo == null) throw new IllegalArgumentException("Seleccione un equipo.");
        validarRango(desde, hasta);
        String tipo = "equipo " + equipo.getNombre();
        TreeMap<LocalDate, int[]> semanas = new TreeMap<>();
        for (Instalacion inst : sistema.getInstalaciones()) {
            for (SesionEntrenamiento s : inst.getSesiones()) {
                if (!tipo.equals(s.getTipo()) || !enRango(s.getFechaHora().toLocalDate(), desde, hasta)) continue;
                LocalDate lunes = s.getFechaHora().toLocalDate().with(DayOfWeek.MONDAY);
                int[] c = semanas.computeIfAbsent(lunes, k -> new int[2]);
                for (Asistencia a : s.getAsistencias()) {
                    c[1]++;
                    if (!"faltó".equals(a.getEstado())) c[0]++;
                }
            }
        }
        List<Punto> puntos = new ArrayList<>();
        semanas.forEach((lunes, c) -> { if (c[1] > 0) puntos.add(new Punto(lunes, 100.0 * c[0] / c[1])); });
        return puntos;
    }

    // ================================================================ GRÁFICA COMPLEMENTARIA: ocupación
    /**
     * Mapa de ocupación de las instalaciones: horas reservadas o en entrenamiento por día de la semana (lunes a
     * sábado) y franja horaria (05:00 a 23:00), en el rango. {@code disciplina} null incluye todas las
     * instalaciones (también las canchas de conjunto). Resultado [día 0..5][hora 0..17].
     */
    public int[][] ocupacionInstalaciones(DisciplinaIndividual disciplina, LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        int[][] mapa = new int[6][HORA_CIERRE - HORA_APERTURA];
        for (Instalacion inst : sistema.getInstalaciones()) {
            if (disciplina != null && inst.getDisciplina() != disciplina) continue;
            for (Reserva r : inst.getReservas()) marcar(mapa, r.getFechaHoraInicio(), r.getFechaHoraFin(), desde, hasta);
            for (SesionEntrenamiento s : inst.getSesiones())
                marcar(mapa, s.getFechaHora(), s.getFechaHora().plusMinutes(s.getDuracionMinutos()), desde, hasta);
        }
        return mapa;
    }

    private static void marcar(int[][] mapa, LocalDateTime ini, LocalDateTime fin, LocalDate desde, LocalDate hasta) {
        if (ini == null || fin == null || !enRango(ini.toLocalDate(), desde, hasta)) return;
        int dia = ini.getDayOfWeek().getValue() - 1;
        if (dia > 5) return;
        for (LocalDateTime h = ini.withMinute(0); h.isBefore(fin); h = h.plusHours(1)) {
            int fila = h.getHour() - HORA_APERTURA;
            if (fila >= 0 && fila < mapa[dia].length && h.toLocalDate().equals(ini.toLocalDate())) mapa[dia][fila]++;
        }
    }
}
