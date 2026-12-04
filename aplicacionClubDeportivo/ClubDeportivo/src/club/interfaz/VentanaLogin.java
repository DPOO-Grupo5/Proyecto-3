package club.interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

import club.interfaz.administrador.VentanaAdministrador;
import club.interfaz.comun.Dialogos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.empleado.VentanaEmpleado;
import club.interfaz.socio.VentanaSocio;
import club.modelo.usuarios.Administrador;
import club.modelo.usuarios.Empleado;
import club.modelo.usuarios.Socio;
import club.modelo.usuarios.Usuario;

/**
 * Inicio de sesión único (HU-S01, HU-E01, HU-A01): autentica con la lógica y abre la ventana del rol del
 * usuario. Ante credenciales inválidas no se indica qué dato falló.
 */
public class VentanaLogin extends JFrame {
    private static final long serialVersionUID = 1L;
    private final ContextoClub contexto;
    private final JTextField login = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);

    public VentanaLogin(ContextoClub contexto) {
        super("Club Deportivo Séneca · Iniciar sesión");
        this.contexto = contexto;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel tarjeta = new JPanel(new BorderLayout(0, 12));
        tarjeta.setBackground(Estilo.FONDO);
        tarjeta.setBorder(Estilo.margen(24));
        JLabel titulo = Estilo.titulo("Club Deportivo Séneca");
        titulo.setHorizontalAlignment(JLabel.CENTER);
        tarjeta.add(titulo, BorderLayout.NORTH);
        JButton entrar = Estilo.botonPrincipal("Ingresar");
        entrar.addActionListener(e -> ingresar());
        password.addActionListener(e -> ingresar());
        JPanel botonEntrar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botonEntrar.setOpaque(false);
        botonEntrar.add(entrar);
        Formulario f = new Formulario().campo("Usuario:", login).campo("Contraseña:", password).completo(botonEntrar)
                .completo(Estilo.ayuda("<div style='width:260px; text-align:center'>Socios, empleados y administrador ingresan por aquí; se abre la ventana de su rol.<br>"
                        + "Datos en: " + contexto.getCarpeta() + "</div>"));
        tarjeta.add(f, BorderLayout.CENTER);
        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(Estilo.PRIMARIO_CLARO);
        fondo.add(tarjeta);
        setContentPane(fondo);
        getRootPane().setDefaultButton(entrar);
        pack();
        setSize(Math.max(getWidth() + 120, 520), getHeight() + 60);
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void ingresar() {
        Usuario u = contexto.getSistema().autenticar(login.getText().trim(), new String(password.getPassword()));
        if (u == null) {
            Dialogos.error(this, "Credenciales incorrectas.");
            password.setText("");
            return;
        }
        VentanaPrincipal v;
        if (u instanceof Socio) v = new VentanaSocio(contexto, (Socio) u);
        else if (u instanceof Administrador) v = new VentanaAdministrador(contexto, (Administrador) u);
        else if (u instanceof Empleado) v = new VentanaEmpleado(contexto, (Empleado) u);
        else { Dialogos.error(this, "Credenciales incorrectas."); return; }
        dispose();
        v.setVisible(true);
    }
}
