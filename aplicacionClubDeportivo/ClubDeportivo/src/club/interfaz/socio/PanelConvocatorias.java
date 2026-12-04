package club.interfaz.socio;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JScrollPane;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.ModeloTabla;
import club.modelo.Reloj;
import club.modelo.entrenamiento.SesionEntrenamiento;
import club.modelo.usuarios.Socio;

/** Convocatorias a sesiones de entrenamiento, próximas y pasadas (HU-S08). */
public class PanelConvocatorias extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final ModeloTabla<SesionEntrenamiento> modelo = new ModeloTabla<SesionEntrenamiento>()
            .columna("", s -> s.getFechaHora().isAfter(Reloj.ahora()) ? "próxima" : "pasada")
            .columna("Fecha", s -> s.getFechaHora().toLocalDate())
            .columna("Hora", s -> s.getFechaHora().toLocalTime())
            .columna("Duración (min)", SesionEntrenamiento::getDuracionMinutos)
            .columna("Sesión", SesionEntrenamiento::getTipo)
            .columna("Instalación", s -> s.getInstalacion().getNombre())
            .columna("Entrenador", s -> s.getEntrenador().getNombre());

    public PanelConvocatorias(VentanaPrincipal ventana) {
        super(ventana, "Mis convocatorias", "Sesiones de entrenamiento de sus equipos y academias a las que fue convocado.");
        add(new JScrollPane(modelo.crearTabla()), BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        List<SesionEntrenamiento> sesiones = new ArrayList<>(((Socio) usuario()).consultarConvocatorias());
        sesiones.sort((a, b) -> b.getFechaHora().compareTo(a.getFechaHora()));
        modelo.setFilas(sesiones);
    }
}
