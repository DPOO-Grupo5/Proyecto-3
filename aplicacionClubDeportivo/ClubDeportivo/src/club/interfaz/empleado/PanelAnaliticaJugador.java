package club.interfaz.empleado;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.Selector;
import club.interfaz.comun.Textos;
import club.modelo.usuarios.Entrenador;
import club.modelo.usuarios.Socio;

/** Reporte de analítica de un jugador para el entrenador (asistencia, evaluaciones, estadísticas y ranking). */
public class PanelAnaliticaJugador extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final Selector<Socio> socio = new Selector<>("un jugador", Textos::persona);
    private final JTextArea reporte = new JTextArea();

    public PanelAnaliticaJugador(VentanaPrincipal ventana) {
        super(ventana, "Reporte de un jugador", "Resumen del desempeño de un socio. Para comparar jugadores o equipos en gráficas, use «Analítica de jugadores».");
        reporte.setEditable(false);
        reporte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        socio.addActionListener(e -> consultar(this::mostrar));
        javax.swing.JPanel centro = new javax.swing.JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        centro.add(new Formulario().campo("Jugador:", socio), BorderLayout.NORTH);
        centro.add(new JScrollPane(reporte), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    private void mostrar() {
        Socio s = socio.getSeleccionOpcional();
        reporte.setText(s == null ? "" : ((Entrenador) usuario()).consultarAnalitica(s));
        reporte.setCaretPosition(0);
    }

    @Override
    public void refrescar() {
        socio.setOpciones(sistema().getSocios());
        mostrar();
    }
}
