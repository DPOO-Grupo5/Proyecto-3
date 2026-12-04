package club.interfaz.empleado;

import club.interfaz.ContextoClub;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.PanelCompra;
import club.interfaz.comun.PanelMisCompras;
import club.interfaz.comun.PanelTorneos;
import club.interfaz.graficas.PanelAnalitica;
import club.modelo.usuarios.Empleado;
import club.modelo.usuarios.Entrenador;

/**
 * Ventana de empleados (entrenadores y fisioterapeutas): turnos y solicitudes (HU-E02 a E04), sugerencias
 * (HU-E05), compras con código (HU-E06) y torneos (HU-TOR-E01, E02). Los entrenadores ven además sus
 * secciones de sesiones, prácticas, partidos y analítica (HU-T01 a T10).
 */
public class VentanaEmpleado extends VentanaPrincipal {
    private static final long serialVersionUID = 1L;

    public VentanaEmpleado(ContextoClub contexto, Empleado empleado) {
        super(contexto, empleado, empleado instanceof Entrenador ? "Entrenador" : "Fisioterapeuta");
    }

    @Override
    protected void construirSecciones() {
        grupo("Mi trabajo");
        seccion("Turnos y solicitudes", new PanelTurnos(this));
        seccion("Sugerir productos", new PanelSugerencias(this));
        seccion("Torneos internos", new PanelTorneos(this));
        grupo("Tienda y cafetería");
        seccion("Comprar en la tienda", new PanelCompra(this, "tienda"));
        seccion("Comprar en la cafetería", new PanelCompra(this, "cafeteria"));
        seccion("Mis compras y puntos", new PanelMisCompras(this));
        if (getUsuario() instanceof Entrenador) {
            grupo("Entrenador");
            seccion("Sesiones de entrenamiento", new PanelSesiones(this));
            seccion("Resultado de práctica", new PanelPractica(this));
            seccion("Partidos de equipos", new PanelPartidos(this));
            seccion("Reporte de un jugador", new PanelAnaliticaJugador(this));
            seccion("Analítica de jugadores", new PanelAnalitica(this));
        }
    }
}
