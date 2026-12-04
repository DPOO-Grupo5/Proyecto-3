package club.interfaz.administrador;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JScrollPane;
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
import club.modelo.usuarios.Administrador;
import club.modelo.usuarios.Empleado;
import club.modelo.usuarios.Entrenador;
import club.modelo.usuarios.Fisioterapeuta;
import club.modelo.usuarios.Socio;
import club.modelo.usuarios.Usuario;

/** Registrar socios y empleados (HU-A02), listar usuarios y dar de baja un usuario. */
public class PanelUsuarios extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final ModeloTabla<Usuario> usuarios = new ModeloTabla<Usuario>()
            .columna("Login", Usuario::getLogin).columna("Nombre", Usuario::getNombre)
            .columna("Rol", PanelUsuarios::rol)
            .columna("Documento", u -> u instanceof Socio && ((Socio) u).getDocumento() != null ? ((Socio) u).getDocumento() : "");
    private final JTable tabla = usuarios.crearTabla();
    private final Selector<String> tipo = new Selector<>("el tipo de usuario", s -> s);
    private final JTextField login = new JTextField(14), nombre = new JTextField(20), password = new JTextField(12),
            documento = new JTextField(12), nacimiento = Campos.fecha(null), codigo = new JTextField(10);

    public PanelUsuarios(VentanaPrincipal ventana) {
        super(ventana, "Usuarios", "El login y el documento del socio deben ser únicos. Los empleados necesitan un código de descuento.");
        tipo.setOpciones(Arrays.asList("Socio", "Entrenador", "Fisioterapeuta", "Administrador"));
        JButton crear = Estilo.botonPrincipal("Registrar usuario");
        crear.addActionListener(e -> ejecutar(() -> ((Administrador) usuario()).crearUsuario(nuevo(), sistema()), "Usuario registrado y activo."));
        JButton baja = new JButton("Dar de baja al usuario seleccionado");
        baja.addActionListener(e -> {
            Usuario u;
            try { u = usuarios.seleccion(tabla, "un usuario"); } catch (IllegalArgumentException ex) { Dialogos.error(this, ex.getMessage()); return; }
            if (u == usuario()) { Dialogos.error(this, "No puede darse de baja a sí mismo."); return; }
            if (Dialogos.confirmar(this, "¿Dar de baja a " + u.getNombre() + "?")) ejecutar(() -> sistema().darDeBajaUsuario(u.getLogin()), "Usuario dado de baja.");
        });
        Formulario f = new Formulario().campo("Tipo:", tipo).campo("Login:", login).campo("Nombre:", nombre).campo("Contraseña:", password)
                .campo("Documento (socio):", documento).campo("Fecha de nacimiento (socio):", nacimiento)
                .campo("Código de descuento (empleado):", codigo).botones(crear);
        f.setBorder(Estilo.grupo("Nuevo usuario"));
        add(f, BorderLayout.WEST);
        javax.swing.JPanel derecha = new javax.swing.JPanel(new BorderLayout(0, 6));
        derecha.setOpaque(false);
        JScrollPane s = new JScrollPane(tabla);
        s.setBorder(Estilo.grupo("Usuarios del club"));
        derecha.add(s, BorderLayout.CENTER);
        derecha.add(new Formulario().botones(baja), BorderLayout.SOUTH);
        add(derecha, BorderLayout.CENTER);
    }

    static String rol(Usuario u) {
        return u instanceof Socio ? "socio" : u instanceof Entrenador ? "entrenador" : u instanceof Fisioterapeuta ? "fisioterapeuta"
                : u instanceof Administrador ? "administrador" : u instanceof Empleado ? "empleado" : "";
    }

    private Usuario nuevo() {
        String l = Campos.leerTexto(login, "el login"), n = Campos.leerTexto(nombre, "el nombre"), p = Campos.leerTexto(password, "la contraseña");
        switch (tipo.getSeleccion()) {
            case "Socio":
                Socio s = new Socio(l, p, n, Campos.leerFecha(nacimiento, "la fecha de nacimiento"));
                s.setDocumento(Campos.leerTexto(documento, "el documento"));
                return s;
            case "Entrenador": return new Entrenador(l, p, n, Campos.leerTexto(codigo, "el código de descuento"));
            case "Fisioterapeuta": return new Fisioterapeuta(l, p, n, Campos.leerTexto(codigo, "el código de descuento"));
            default: return new Administrador(l, p, n);
        }
    }

    @Override
    public void refrescar() {
        List<Usuario> lista = new ArrayList<>(sistema().getUsuarios().values());
        lista.sort((a, b) -> rol(a).compareTo(rol(b)) != 0 ? rol(a).compareTo(rol(b)) : a.getLogin().compareTo(b.getLogin()));
        usuarios.setFilas(lista);
    }
}
