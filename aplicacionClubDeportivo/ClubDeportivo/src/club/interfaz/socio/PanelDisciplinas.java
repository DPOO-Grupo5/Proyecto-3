package club.interfaz.socio;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JScrollPane;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.interfaz.comun.Textos;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.InscripcionDisciplina;
import club.modelo.usuarios.Socio;

/** Inscripción en academias individuales (HU-S02) y ranking ELO con posición por disciplina (HU-S06). */
public class PanelDisciplinas extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final Selector<DisciplinaIndividual> disciplina = new Selector<>("una disciplina", Textos::disciplina);
    private final Selector<String> nivel = new Selector<>("un nivel", s -> s);
    private final ModeloTabla<InscripcionDisciplina> inscripciones = new ModeloTabla<InscripcionDisciplina>()
            .columna("Disciplina", i -> Textos.disciplina(i.getDisciplina()))
            .columna("Nivel", InscripcionDisciplina::getNivel)
            .columna("ELO", InscripcionDisciplina::getRanking)
            .columna("Posición en el ranking", i -> sistema().posicionRanking(i.getDisciplina(), i.getSocio()))
            .columna("Partidos", i -> i.getSocio().tienePartidosEn(i.getDisciplina()) ? "con partidos" : "sin partidos (ELO inicial 1000)")
            .columna("Inscrito desde", InscripcionDisciplina::getFechaInscripcion);

    public PanelDisciplinas(VentanaPrincipal ventana) {
        super(ventana, "Disciplinas y ranking", "Inscríbase en tenis, pádel o tenis de mesa con su nivel inicial. Todos empiezan con ELO 1000.");
        nivel.setOpciones(Arrays.asList("Principiante", "Intermedio", "Avanzado"));
        JButton inscribir = Estilo.botonPrincipal("Inscribirme");
        inscribir.addActionListener(e -> ejecutar(() -> ((Socio) usuario()).inscribirseEnDisciplina(disciplina.getSeleccion(), nivel.getSeleccion()),
                "Inscripción registrada."));
        Formulario f = new Formulario().campo("Disciplina:", disciplina).campo("Nivel inicial:", nivel).botones(inscribir);
        f.setBorder(Estilo.grupo("Nueva inscripción"));
        add(f, BorderLayout.SOUTH);
        JScrollPane tabla = new JScrollPane(inscripciones.crearTabla());
        tabla.setBorder(Estilo.grupo("Mis inscripciones y ranking"));
        add(tabla, BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        disciplina.setOpciones(sistema().getDisciplinas());
        List<InscripcionDisciplina> activas = new ArrayList<>();
        for (InscripcionDisciplina i : ((Socio) usuario()).getInscripcionesDisciplina()) if (i.isActiva()) activas.add(i);
        inscripciones.setFilas(activas);
    }
}
