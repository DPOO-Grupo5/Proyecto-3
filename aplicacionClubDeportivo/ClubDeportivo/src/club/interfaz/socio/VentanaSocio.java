package club.interfaz.socio;

import club.interfaz.ContextoClub;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.PanelCompetencias;
import club.interfaz.comun.PanelCompra;
import club.interfaz.comun.PanelMisCompras;
import club.interfaz.comun.PanelTorneos;
import club.modelo.usuarios.Socio;

/** Ventana del socio: todas las historias del rol socio (HU-S02 a S17) y los torneos internos. */
public class VentanaSocio extends VentanaPrincipal {
    private static final long serialVersionUID = 1L;

    public VentanaSocio(ContextoClub contexto, Socio socio) {
        super(contexto, socio, "Socio");
    }

    @Override
    protected void construirSecciones() {
        grupo("Deportes");
        seccion("Mis equipos", new PanelMisEquipos(this));
        seccion("Disciplinas y ranking", new PanelDisciplinas(this));
        seccion("Reservas", new PanelReservas(this));
        seccion("Partidos de práctica", new PanelPracticas(this));
        seccion("Mi desempeño", new PanelDesempeno(this));
        seccion("Mis convocatorias", new PanelConvocatorias(this));
        seccion("Competencias", new PanelCompetencias(this));
        seccion("Torneos internos", new PanelTorneos(this));
        grupo("Tienda y cafetería");
        seccion("Comprar en la tienda", new PanelCompra(this, "tienda"));
        seccion("Comprar en la cafetería", new PanelCompra(this, "cafeteria"));
        seccion("Mis compras y puntos", new PanelMisCompras(this));
    }
}
