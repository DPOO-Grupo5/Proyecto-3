package club.interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Dialogos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.interfaz.comun.Textos;
import club.modelo.Reloj;
import club.modelo.deportesconjunto.Equipo;
import club.modelo.deportesconjunto.InscripcionEquipo;
import club.modelo.usuarios.Administrador;
import club.modelo.usuarios.Socio;

/** Crear equipos (HU-A03), darlos de baja (HU-A06), inscribir jugadores (HU-A04) y darlos de baja (HU-A05). */
public class PanelEquipos extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final ModeloTabla<Equipo> equipos = new ModeloTabla<Equipo>()
            .columna("Equipo", Equipo::getNombre).columna("Deporte", e -> e.getDeporte().getNombre()).columna("Categoría", e -> e.getCategoria().getNombre())
            .columna("Jugadores", e -> e.getInscripcionesActivas().size() + "/" + e.getCupoMaximo())
            .columna("Estado", e -> e.isActivo() ? "activo" : "inactivo");
    private final JTable tablaEquipos = equipos.crearTabla();
    private final ModeloTabla<InscripcionEquipo> jugadores = new ModeloTabla<InscripcionEquipo>()
            .columna("Camiseta", InscripcionEquipo::getNumeroCamiseta).columna("Jugador", i -> i.getSocio().getNombre())
            .columna("Posición", InscripcionEquipo::getPosicion)
            .columna("Sanción", i -> i.getSocio().tieneSancionVigente() ? "suspendido" : "");
    private final JTable tablaJugadores = jugadores.crearTabla();

    private final JTextField nombre = new JTextField(16);
    private final Selector<String> deporte = new Selector<>("un deporte", s -> s), categoria = new Selector<>("una categoría", s -> s);
    private final JSpinner cupo = Campos.entero(15, 1, 60);
    private final Selector<Socio> socio = new Selector<>("un socio", s -> s.getNombre() + " (" + s.getLogin() + ", " + s.calcularEdad(Reloj.ahora().toLocalDate()) + " años)");
    private final JTextField posicion = new JTextField(12);
    private final JSpinner camiseta = Campos.entero(10, 1, 99);

    public PanelEquipos(VentanaPrincipal ventana) {
        super(ventana, "Equipos", "Seleccione un equipo en la tabla para ver su nómina, inscribir o dar de baja jugadores. Un equipo con partidos pendientes o en una competencia en curso no se puede dar de baja.");
        deporte.setOpciones(Arrays.asList("Fútbol", "Baloncesto", "Voleibol"));
        categoria.setOpciones(Arrays.asList("Sub-13", "Sub-15", "Sub-17", "Mayores"));
        tablaEquipos.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) mostrarJugadores(); });
        Administrador admin = (Administrador) usuario();
        JButton crear = Estilo.botonPrincipal("Crear equipo");
        crear.addActionListener(e -> ejecutar(() -> admin.crearEquipo(Campos.leerTexto(nombre, "el nombre"), sistema().obtenerDeporte(deporte.getSeleccion()),
                sistema().obtenerCategoria(categoria.getSeleccion()), Campos.leerEntero(cupo), sistema()), "Equipo creado, activo y sin jugadores."));
        JButton baja = new JButton("Dar de baja el equipo");
        baja.addActionListener(e -> {
            Equipo eq = equipoSeleccionado();
            if (eq != null && Dialogos.confirmar(this, "¿Dar de baja " + eq.getNombre() + "? Se liberan sus integrantes."))
                ejecutar(() -> admin.darDeBajaEquipo(eq, sistema()), "Equipo dado de baja; el historial se conserva.");
        });
        JButton inscribir = Estilo.botonPrincipal("Inscribir jugador");
        inscribir.addActionListener(e -> ejecutar(() -> admin.inscribirJugadorEnEquipo(socio.getSeleccion(), equipos.seleccion(tablaEquipos, "un equipo"),
                Campos.leerTexto(posicion, "la posición"), Campos.leerEntero(camiseta)), "Jugador inscrito."));
        JButton bajaJugador = new JButton("Dar de baja al jugador seleccionado");
        bajaJugador.addActionListener(e -> ejecutar(() -> admin.darDeBajaJugador(sistema(), equipos.seleccion(tablaEquipos, "un equipo"),
                jugadores.seleccion(tablaJugadores, "un jugador").getSocio()), "Jugador dado de baja; su cupo y su camiseta quedan libres."));

        JPanel tablas = new JPanel(new GridLayout(1, 2, 10, 0));
        tablas.setOpaque(false);
        JScrollPane s1 = new JScrollPane(tablaEquipos), s2 = new JScrollPane(tablaJugadores);
        s1.setBorder(Estilo.grupo("Equipos del club"));
        s2.setBorder(Estilo.grupo("Nómina del equipo seleccionado"));
        tablas.add(s1);
        tablas.add(s2);
        add(tablas, BorderLayout.CENTER);
        JPanel abajo = new JPanel(new GridLayout(1, 2, 10, 0));
        abajo.setOpaque(false);
        Formulario f1 = new Formulario().campo("Nombre:", nombre).campo("Deporte:", deporte).campo("Categoría:", categoria).campo("Cupo máximo:", cupo).botones(crear, baja);
        f1.setBorder(Estilo.grupo("Nuevo equipo"));
        Formulario f2 = new Formulario().campo("Socio:", socio).campo("Posición:", posicion).campo("Camiseta:", camiseta).botones(inscribir, bajaJugador);
        f2.setBorder(Estilo.grupo("Jugadores del equipo seleccionado"));
        abajo.add(f1);
        abajo.add(f2);
        add(abajo, BorderLayout.SOUTH);
    }

    private Equipo equipoSeleccionado() {
        try {
            return equipos.seleccion(tablaEquipos, "un equipo");
        } catch (IllegalArgumentException e) {
            Dialogos.error(this, e.getMessage());
            return null;
        }
    }

    private void mostrarJugadores() {
        int i = tablaEquipos.getSelectedRow();
        jugadores.setFilas(i < 0 ? new java.util.ArrayList<>() : equipos.getFila(i).getInscripcionesActivas());
    }

    @Override
    public void refrescar() {
        int sel = tablaEquipos.getSelectedRow();
        equipos.setFilas(sistema().getEquipos());
        if (sel >= 0 && sel < equipos.getRowCount()) tablaEquipos.setRowSelectionInterval(sel, sel);
        socio.setOpciones(sistema().getSocios());
        mostrarJugadores();
    }
}
