package club.interfaz;

import java.awt.BorderLayout;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.Dimension;
import java.awt.Rectangle;

import club.interfaz.comun.Accion;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Refrescable;
import club.modelo.SistemaClub;
import club.modelo.usuarios.Usuario;

/**
 * Contenedora base de cada sección de una ventana (una o varias historias de usuario). Tiene un encabezado
 * con título y ayuda, y da acceso al sistema, al usuario autenticado y a {@link #ejecutar}, que es el único
 * camino por el que un panel cambia el estado del club.
 */
public abstract class PanelSeccion extends JPanel implements Refrescable, Scrollable {
    private static final long serialVersionUID = 1L;
    protected final VentanaPrincipal ventana;

    protected PanelSeccion(VentanaPrincipal ventana, String titulo, String ayuda) {
        super(new BorderLayout(0, 10));
        this.ventana = ventana;
        setBackground(Estilo.FONDO);
        setBorder(Estilo.margen(16));
        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.add(Estilo.titulo(titulo));
        if (ayuda != null) encabezado.add(Estilo.ayuda(ayuda));
        add(encabezado, BorderLayout.NORTH);
    }

    // La sección ocupa todo el ancho visible y solo se desplaza verticalmente cuando no cabe.
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getMinimumSize().height;
    }

    protected SistemaClub sistema() { return ventana.getContexto().getSistema(); }

    protected Usuario usuario() { return ventana.getUsuario(); }

    /** Ejecuta una operación de la lógica, guarda, muestra el mensaje de éxito y refresca; o muestra el motivo del rechazo. */
    protected boolean ejecutar(Accion accion, String mensajeExito) {
        return ventana.ejecutar(accion, mensajeExito);
    }

    /** Ejecuta una consulta que puede ser rechazada (filtros inválidos) sin guardar ni refrescar. */
    protected boolean consultar(Accion accion) {
        return ventana.consultar(accion);
    }
}
