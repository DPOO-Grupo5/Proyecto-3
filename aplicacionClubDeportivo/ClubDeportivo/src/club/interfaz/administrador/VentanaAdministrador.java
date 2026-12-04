package club.interfaz.administrador;

import club.interfaz.ContextoClub;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.PanelCompetencias;
import club.interfaz.graficas.PanelAnalitica;
import club.modelo.usuarios.Administrador;

/**
 * Ventana del administrador: visualizaciones del Proyecto 3 y las historias HU-A02 a A20 y HU-TOR-A01 a A05.
 * No ofrece reservas ni inscripciones personales (HU-A20).
 */
public class VentanaAdministrador extends VentanaPrincipal {
    private static final long serialVersionUID = 1L;

    public VentanaAdministrador(ContextoClub contexto, Administrador administrador) {
        super(contexto, administrador, "Administrador");
    }

    @Override
    protected void construirSecciones() {
        grupo("Analítica");
        seccion("Gráficas del club", new PanelAnalitica(this));
        grupo("Personas y equipos");
        seccion("Usuarios", new PanelUsuarios(this));
        seccion("Equipos", new PanelEquipos(this));
        grupo("Competencias y torneos");
        seccion("Gestión de competencias", new PanelCompetenciasAdmin(this));
        seccion("Tablas y clasificaciones", new PanelCompetencias(this));
        seccion("Torneos internos", new PanelTorneosAdmin(this));
        grupo("Operación del club");
        seccion("Inventario y sugerencias", new PanelInventario(this));
        seccion("Turnos", new PanelTurnosAdmin(this));
        seccion("Pagos y reportes", new PanelPagosReportes(this));
    }
}
