package club.analitica;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import club.modelo.Reloj;
import club.modelo.SistemaClub;
import club.modelo.analitica.AnaliticaClub;
import club.modelo.analitica.AnaliticaClub.ConteoResultados;
import club.modelo.analitica.AnaliticaClub.Punto;
import club.modelo.analitica.AnaliticaClub.TipoPartido;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesconjunto.PartidoInterno;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.Tenis;
import club.modelo.instalaciones.Instalacion;
import club.modelo.instalaciones.Reserva;
import club.modelo.tienda.Producto;
import club.modelo.tienda.Transaccion;
import club.modelo.usuarios.Administrador;
import club.modelo.usuarios.Socio;
import club.persistencia.DatosHistoricos;
import club.persistencia.DatosIniciales;

/**
 * Pruebas de las consultas que alimentan las gráficas del Proyecto 3. Se usan los datos de demostración (con
 * su historial de semanas) y cada resultado se contrasta con los datos del modelo calculados por otro camino.
 */
public class AnaliticaClubTest {
    private static final LocalDateTime HOY = LocalDateTime.of(2026, 12, 3, 10, 0);
    private SistemaClub sistema;
    private AnaliticaClub analitica;
    private Equipo equipoA;
    private Socio ana;
    private DisciplinaIndividual tenis;

    @Before
    public void preparar() {
        Reloj.fijar(HOY);
        sistema = new SistemaClub();
        DatosIniciales.completar(sistema);
        analitica = new AnaliticaClub(sistema);
        equipoA = sistema.getEquiposActivos().get(0);
        ana = (Socio) sistema.buscarUsuario("socio.demo");
        for (DisciplinaIndividual d : sistema.getDisciplinas()) if (d instanceof Tenis) tenis = d;
    }

    @After
    public void restaurar() { Reloj.usarRelojDelSistema(); }

    // ------------------------------------------------------------ Gráfica 1: pastel
    @Test
    public void pastel_resultadosDelEquipoCoincidenConSusPartidosFinalizados() {
        int v = 0, e = 0, d = 0;
        for (PartidoInterno p : equipoA.getPartidosInternos()) {
            if (!p.isFinalizado()) continue;
            int propios = p.getEquipoLocal() == equipoA ? p.getMarcadorLocal() : p.getMarcadorVisitante();
            int rival = p.getEquipoLocal() == equipoA ? p.getMarcadorVisitante() : p.getMarcadorLocal();
            if (propios > rival) v++; else if (propios == rival) e++; else d++;
        }
        ConteoResultados internos = analitica.resultadosEquipo(equipoA, TipoPartido.INTERNOS, null, null);
        assertEquals(v, internos.getVictorias());
        assertEquals(e, internos.getEmpates());
        assertEquals(d, internos.getDerrotas());
        assertEquals(DatosHistoricos.SEMANAS, internos.getTotal());
    }

    @Test
    public void pastel_elFiltroDeCompetenciaSeparaInternosYOficiales() {
        ConteoResultados todos = analitica.resultadosEquipo(equipoA, TipoPartido.TODOS, null, null);
        ConteoResultados internos = analitica.resultadosEquipo(equipoA, TipoPartido.INTERNOS, null, null);
        ConteoResultados oficiales = analitica.resultadosEquipo(equipoA, TipoPartido.OFICIALES, null, null);
        assertEquals(internos.getTotal() + oficiales.getTotal(), todos.getTotal());
        assertEquals(1, oficiales.getTotal());
    }

    @Test
    public void pastel_elRangoDeFechasFiltraYUnRangoInvertidoSeRechaza() {
        LocalDate hoy = HOY.toLocalDate();
        assertEquals(0, analitica.resultadosEquipo(equipoA, TipoPartido.TODOS, hoy, hoy).getTotal());
        assertThrows(IllegalArgumentException.class, () -> analitica.resultadosEquipo(equipoA, TipoPartido.TODOS, hoy, hoy.minusDays(1)));
    }

    @Test
    public void pastel_resultadosDeUnJugadorIndividualSumanSusPracticas() {
        ConteoResultados c = analitica.resultadosJugador(ana, tenis, null, null);
        assertEquals(ana.historialPracticas(tenis, null, null).size(), c.getTotal());
        assertEquals("En la práctica no hay empates (se juega por sets)", 0, c.getEmpates());
    }

    // ------------------------------------------------------------ Gráfica 2: barras
    @Test
    public void barras_losGolesPorJugadorSumanLosGolesDelEquipo() {
        int golesDelEquipo = 0;
        for (PartidoInterno p : equipoA.getPartidosInternos())
            if (p.isFinalizado()) golesDelEquipo += p.getEquipoLocal() == equipoA ? p.getMarcadorLocal() : p.getMarcadorVisitante();
        Map<String, Integer> goles = analitica.estadisticaPorJugador(equipoA, "Goles", TipoPartido.INTERNOS, null, null);
        assertEquals(equipoA.getInscripcionesActivas().size(), goles.size());
        assertEquals(golesDelEquipo, goles.values().stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    public void barras_unaEstadisticaDeOtroDeporteSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> analitica.estadisticaPorJugador(equipoA, "Aces", TipoPartido.TODOS, null, null));
    }

    @Test
    public void barras_losIngresosDescuentanImpuestosYPropinas() {
        LocalDate dia = LocalDate.of(2030, 3, 4);
        Producto balon = null, agua = null;
        for (Producto p : sistema.getProductos()) {
            if (p.getNombre().equals("Balón demo")) balon = p;
            if (p.getNombre().equals("Agua demo")) agua = p;
        }
        Reloj.fijar(dia.atTime(9, 0));
        Transaccion t = ana.iniciarTransaccion(null, "tienda");
        t.agregarDetalle(balon, 1);
        t.confirmar();
        Transaccion c = ana.iniciarTransaccion(null, "cafeteria");
        c.agregarDetalle(agua, 2);
        c.calcularPropina(10);
        c.confirmar();
        Reloj.fijar(dia.plusDays(2).atTime(9, 0));
        ((Administrador) sistema.buscarUsuario("admin")).registrarPagoMensualidad(sistema, "socio.demo", YearMonth.of(2030, 3), 120000);

        Map<String, double[]> ingresos = analitica.ingresosPorRubro(dia, 5);
        assertTrue("El total cobrado incluye IVA", t.getTotal() > balon.getPrecio());
        assertEquals(balon.getPrecio(), ingresos.get("tienda")[0], 0.5);
        assertEquals(2 * agua.getPrecio(), ingresos.get("cafeteria")[0], 0.5);
        assertEquals(120000, ingresos.get("mensualidad")[2], 0.5);
        assertEquals(0, ingresos.get("tienda")[1], 0.001);
    }

    @Test
    public void barras_elRangoDeIngresosEsDeCincoDiasDesdeElInicio() {
        Map<String, double[]> ingresos = analitica.ingresosPorRubro(HOY.toLocalDate().minusDays(7), 5);
        assertEquals(AnaliticaClub.RUBROS, new java.util.ArrayList<>(ingresos.keySet()));
        for (double[] v : ingresos.values()) assertEquals(5, v.length);
        assertThrows(IllegalArgumentException.class, () -> analitica.ingresosPorRubro(null, 5));
    }

    // ------------------------------------------------------------ Gráfica 3: líneas
    @Test
    public void lineas_laEvolucionDelEloTerminaEnElRankingActual() {
        List<Punto> puntos = analitica.evolucionRanking(ana, tenis, null, null);
        assertTrue("Hay varias semanas de partidos", puntos.size() >= DatosHistoricos.SEMANAS);
        assertEquals(1000, puntos.get(0).getValor(), 0.001);
        assertEquals(ana.inscripcionEn(tenis).getRanking(), puntos.get(puntos.size() - 1).getValor(), 0.001);
        for (int i = 1; i < puntos.size(); i++) assertTrue(puntos.get(i).getFecha().isAfter(puntos.get(i - 1).getFecha()));
    }

    @Test
    public void lineas_unSocioNoInscritoEnLaDisciplinaSeRechaza() {
        Socio sinTenis = (Socio) sistema.buscarUsuario("jugador10");
        assertThrows(IllegalStateException.class, () -> analitica.evolucionRanking(sinTenis, tenis, null, null));
    }

    @Test
    public void lineas_laAsistenciaSemanalEsUnPorcentajePorSemana() {
        List<Punto> semanas = analitica.asistenciaSemanal(equipoA, null, null);
        assertEquals(DatosHistoricos.SEMANAS, semanas.size());
        for (Punto p : semanas) {
            assertEquals(java.time.DayOfWeek.MONDAY, p.getFecha().getDayOfWeek());
            assertTrue(p.getValor() >= 0 && p.getValor() <= 100);
        }
    }

    // ------------------------------------------------------------ Gráfica complementaria
    @Test
    public void complementaria_laOcupacionSumaLasHorasReservadasDeLaDisciplina() {
        long horas = 0;
        for (Instalacion i : tenis.getInstalaciones())
            for (Reserva r : i.getReservas()) horas += ChronoUnit.HOURS.between(r.getFechaHoraInicio(), r.getFechaHoraFin());
        int[][] mapa = analitica.ocupacionInstalaciones(tenis, null, null);
        int suma = 0;
        for (int[] fila : mapa) for (int v : fila) suma += v;
        assertEquals(horas, suma);
        assertEquals(6, mapa.length);
        assertFalse(horas == 0);
    }
}
