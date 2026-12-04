package club.interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.DateTimeException;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;

import club.interfaz.comun.Accion;
import club.interfaz.comun.Dialogos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.modelo.usuarios.Usuario;

/**
 * Ventana principal de un rol: encabezado con el usuario, menú lateral por secciones y un área central con una
 * contenedora ({@link PanelSeccion}) por opción, administradas con CardLayout. Las subclases (una por tipo de
 * usuario) solo declaran sus secciones en {@link #construirSecciones()}.
 *
 * Toda operación pasa por {@link #ejecutar}: si la lógica la rechaza con una excepción, se muestra el motivo y el
 * estado no cambia; si tiene éxito, se guarda en la persistencia y se refresca la sección visible.
 */
public abstract class VentanaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    private final ContextoClub contexto;
    private final Usuario usuario;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel centro = new JPanel(tarjetas);
    private final JPanel menu = new JPanel();
    private final ButtonGroup grupoMenu = new ButtonGroup();
    private final Map<String, PanelSeccion> secciones = new LinkedHashMap<>();
    private PanelSeccion visible;

    protected VentanaPrincipal(ContextoClub contexto, Usuario usuario, String rol) {
        super("Club Deportivo Séneca · " + rol);
        this.contexto = contexto;
        this.usuario = usuario;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { salir(); }
        });
        setLayout(new BorderLayout());
        add(encabezado(rol), BorderLayout.NORTH);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Estilo.PRIMARIO_CLARO);
        menu.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scrollMenu = new JScrollPane(menu);
        scrollMenu.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Estilo.BORDE));
        scrollMenu.setPreferredSize(new Dimension(270, 600));
        add(scrollMenu, BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
        construirSecciones();
        setSize(1200, 760);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
    }

    /** Cada ventana declara aquí sus grupos y secciones con {@link #grupo} y {@link #seccion}. */
    protected abstract void construirSecciones();

    public ContextoClub getContexto() { return contexto; }

    public Usuario getUsuario() { return usuario; }

    // =============================================================== MENÚ LATERAL
    protected void grupo(String nombre) {
        JLabel l = new JLabel(nombre.toUpperCase());
        l.setFont(Estilo.PEQUENA.deriveFont(java.awt.Font.BOLD));
        l.setForeground(Estilo.TEXTO_SUAVE);
        l.setBorder(BorderFactory.createEmptyBorder(menu.getComponentCount() == 0 ? 0 : 12, 4, 4, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(l);
    }

    protected void seccion(String nombre, PanelSeccion panel) {
        secciones.put(nombre, panel);
        centro.add(new JScrollPane(panel), nombre);
        JToggleButton b = new JToggleButton(nombre);
        b.setHorizontalAlignment(JToggleButton.LEFT);
        b.setFont(Estilo.NORMAL);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        b.addActionListener(e -> mostrar(nombre));
        grupoMenu.add(b);
        menu.add(b);
        menu.add(Box.createVerticalStrut(2));
        if (visible == null) { b.setSelected(true); mostrar(nombre); }
    }

    public void mostrar(String nombre) {
        visible = secciones.get(nombre);
        tarjetas.show(centro, nombre);
        consultar(visible::refrescar);
    }

    // =============================================================== OPERACIONES
    /** Ejecuta una operación de la lógica; devuelve true si se completó. */
    public boolean ejecutar(Accion accion, String mensajeExito) {
        try {
            accion.ejecutar();
        } catch (IllegalArgumentException | IllegalStateException | DateTimeException | UnsupportedOperationException e) {
            Dialogos.error(this, e.getMessage());
            return false;
        }
        contexto.guardar();
        if (mensajeExito != null) Dialogos.info(this, mensajeExito);
        if (visible != null) consultar(visible::refrescar);
        return true;
    }

    /** Ejecuta una consulta: muestra el motivo si la lógica la rechaza, sin guardar. */
    public boolean consultar(Accion accion) {
        try {
            accion.ejecutar();
            return true;
        } catch (IllegalArgumentException | IllegalStateException | DateTimeException | UnsupportedOperationException e) {
            Dialogos.error(this, e.getMessage());
            return false;
        }
    }

    // =============================================================== ENCABEZADO Y SESIÓN
    private JPanel encabezado(String rol) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Estilo.PRIMARIO);
        p.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel nombre = new JLabel("Club Deportivo Séneca  ·  " + rol + "  ·  " + usuario.getNombre());
        nombre.setForeground(java.awt.Color.WHITE);
        nombre.setFont(Estilo.SUBTITULO);
        p.add(nombre, BorderLayout.WEST);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        JButton clave = new JButton("Cambiar contraseña");
        clave.addActionListener(e -> cambiarPassword());
        JButton cerrar = new JButton("Cerrar sesión");
        cerrar.addActionListener(e -> cerrarSesion());
        botones.add(clave);
        botones.add(cerrar);
        p.add(botones, BorderLayout.EAST);
        return p;
    }

    private void cambiarPassword() {
        JPasswordField actual = new JPasswordField(14), nueva = new JPasswordField(14);
        Formulario f = new Formulario().campo("Contraseña actual:", actual).campo("Nueva contraseña:", nueva);
        if (JOptionPane.showConfirmDialog(this, f, "Cambiar contraseña", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        ejecutar(() -> usuario.actualizarPassword(new String(actual.getPassword()), new String(nueva.getPassword())), "Contraseña actualizada.");
    }

    private void cerrarSesion() {
        contexto.guardar();
        dispose();
        new VentanaLogin(contexto).setVisible(true);
    }

    private void salir() {
        contexto.guardar();
        dispose();
        System.exit(0);
    }
}
