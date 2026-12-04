package club.interfaz.comun;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.modelo.tienda.DetalleTransaccion;
import club.modelo.tienda.Transaccion;
import club.modelo.usuarios.Socio;
import club.modelo.usuarios.Usuario;

/** Historial de compras y saldo de puntos (HU-S15); el socio además guarda o quita el código de un empleado (HU-S17). */
public class PanelMisCompras extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final ModeloTabla<Transaccion> modelo = new ModeloTabla<Transaccion>()
            .columna("Fecha", t -> t.getFechaHora().toLocalDate() + " " + t.getFechaHora().toLocalTime().withNano(0))
            .columna("Rubro", Transaccion::getRubro)
            .columna("Productos", PanelMisCompras::productos)
            .columna("Total", t -> Textos.pesos(t.getTotal()))
            .columna("Puntos ganados", Transaccion::getPuntosFidelidad)
            .columna("Puntos usados", Transaccion::getPuntosRedimidos)
            .columna("Bono usado", t -> Textos.pesos(t.getBonoTorneoRedimido()));
    private final JTable tabla = modelo.crearTabla();
    private final JLabel saldos = new JLabel(" ");
    private final JTextField codigo = new JTextField(12);

    public PanelMisCompras(VentanaPrincipal ventana) {
        super(ventana, "Mis compras y puntos", "Compras confirmadas en la tienda y la cafetería. Cada compra suma el 2 % del total (sin propina) en puntos.");
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        Formulario abajo = new Formulario().completo(saldos);
        if (usuario() instanceof Socio) {
            JButton guardar = new JButton("Guardar código"), quitar = new JButton("Quitar código");
            guardar.addActionListener(e -> ejecutar(() -> usuario().guardarCodigo(Campos.leerTexto(codigo, "el código"), sistema().getEmpleados()),
                    "Código guardado: se ofrecerá en cada compra (8 % de descuento)."));
            quitar.addActionListener(e -> ejecutar(() -> usuario().olvidarCodigoGuardado(), "Código quitado."));
            abajo.campo("Código de un empleado:", codigo).botones(guardar, quitar);
        }
        add(abajo, BorderLayout.SOUTH);
    }

    private static String productos(Transaccion t) {
        List<String> p = new ArrayList<>();
        for (DetalleTransaccion d : t.getDetalles()) p.add(d.getCantidad() + " × " + d.getProducto().getNombre());
        return String.join(", ", p);
    }

    @Override
    public void refrescar() {
        Usuario u = usuario();
        List<Transaccion> confirmadas = new ArrayList<>();
        for (Transaccion t : u.consultarHistorialCompras()) if (t.isConfirmada()) confirmadas.add(0, t);
        modelo.setFilas(confirmadas);
        String texto = "<html>Saldo de puntos: <b>" + u.getPuntosFidelidad() + "</b> (1 punto = $1)";
        if (u instanceof Socio) {
            Socio s = (Socio) u;
            texto += " · Bono de torneos: <b>" + Textos.pesos(s.getSaldoBonosTorneo()) + "</b> · Código guardado: <b>"
                    + (s.getCodigoGuardado() == null ? "ninguno" : s.getCodigoGuardado()) + "</b>";
        }
        if (u instanceof club.modelo.usuarios.Empleado) {
            club.modelo.usuarios.Empleado e = (club.modelo.usuarios.Empleado) u;
            texto += " · Mi código de descuento: <b>" + e.getCodigoDescuento() + "</b> (" + (e.isCodigoActivo() ? "activo" : "inactivo")
                    + "; 15 % para usted, 8 % para quien lo use)";
        }
        saldos.setText(texto + "</html>");
    }
}
