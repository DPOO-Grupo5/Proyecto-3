package club.interfaz.comun;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.modelo.tienda.Producto;
import club.modelo.cafeteria.ProductoCafeteria;
import club.modelo.tienda.ProductoTienda;
import club.modelo.tienda.Transaccion;
import club.modelo.usuarios.Empleado;
import club.modelo.usuarios.Socio;
import club.modelo.usuarios.Usuario;

/**
 * Compra en la tienda o en la cafetería (HU-S13, S14, S16, S17, E06 y bono de torneo). La comparten socios y
 * empleados. El carrito vive en la interfaz; al confirmar se crea la {@link Transaccion} y es la lógica la que
 * valida existencias, alérgenos, bebidas calientes y que solo se aplique una promoción. Si algo se rechaza,
 * la transacción se descarta y el sistema queda igual.
 */
public class PanelCompra extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final String rubro;

    private final ModeloTabla<Producto> catalogo = new ModeloTabla<Producto>()
            .columna("Producto", Producto::getNombre)
            .columna("Tipo", Textos::tipoProducto)
            .columna("Precio", p -> Textos.pesos(p.getPrecio()))
            .columna("Disponibles", Producto::getCantidadTotal);
    private final JTable tablaCatalogo = catalogo.crearTabla();
    private final JSpinner cantidad = Campos.entero(1, 1, 999);

    private final Map<Producto, Integer> carrito = new LinkedHashMap<>();
    private final ModeloTabla<Map.Entry<Producto, Integer>> modeloCarrito = new ModeloTabla<Map.Entry<Producto, Integer>>()
            .columna("Producto", e -> e.getKey().getNombre())
            .columna("Cantidad", Map.Entry::getValue)
            .columna("Subtotal", e -> Textos.pesos(e.getKey().getPrecio() * e.getValue()));
    private final JTable tablaCarrito = modeloCarrito.crearTabla();

    private final JRadioButton sinPromocion = new JRadioButton("Sin promoción", true);
    private final JRadioButton conCodigo = new JRadioButton("Código de empleado:");
    private final JRadioButton conPuntos = new JRadioButton("Redimir puntos:");
    private final JRadioButton conBono = new JRadioButton("Bono de torneo:");
    private final JTextField codigo = new JTextField(10);
    private final JSpinner puntos = Campos.entero(0, 0, Integer.MAX_VALUE);
    private final JTextField bono = new JTextField("0", 8);
    private final JTextField propina = new JTextField("10", 4);
    private final JLabel saldos = new JLabel(" ");

    public PanelCompra(VentanaPrincipal ventana, String rubro) {
        super(ventana, "tienda".equals(rubro) ? "Comprar en la tienda" : "Comprar en la cafetería",
                "tienda".equals(rubro) ? "IVA del 19 %. Se aplica una sola promoción por compra (código, puntos o bono)."
                        : "Impuesto al consumo del 8 % y propina sugerida del 10 % (modificable). Se avisa de los alérgenos antes de confirmar.");
        this.rubro = rubro;
        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.setOpaque(false);

        JPanel izquierda = new JPanel(new BorderLayout(0, 6));
        izquierda.setOpaque(false);
        izquierda.setBorder(Estilo.grupo("Productos disponibles"));
        izquierda.add(new JScrollPane(tablaCatalogo), BorderLayout.CENTER);
        JButton agregar = new JButton("Agregar al carrito");
        agregar.addActionListener(e -> consultar(this::agregar));
        izquierda.add(new Formulario().campo("Cantidad:", cantidad).botones(agregar), BorderLayout.SOUTH);

        JPanel derecha = new JPanel(new BorderLayout(0, 6));
        derecha.setOpaque(false);
        derecha.setBorder(Estilo.grupo("Carrito"));
        derecha.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        JButton quitar = new JButton("Quitar");
        quitar.addActionListener(e -> consultar(() -> { carrito.remove(modeloCarrito.seleccion(tablaCarrito, "un producto del carrito").getKey()); mostrarCarrito(); }));
        ButtonGroup promos = new ButtonGroup();
        promos.add(sinPromocion); promos.add(conCodigo); promos.add(conPuntos); promos.add(conBono);
        Formulario opciones = new Formulario().botones(quitar)
                .completo(sinPromocion).campo("", fila(conCodigo, codigo)).campo("", fila(conPuntos, puntos));
        if (usuario() instanceof Socio) opciones.campo("", fila(conBono, bono));
        if ("cafeteria".equals(rubro)) opciones.campo("Propina (%):", propina);
        JButton confirmar = Estilo.botonPrincipal("Revisar y confirmar compra");
        confirmar.addActionListener(e -> comprar());
        opciones.completo(saldos).botones(confirmar);
        derecha.add(opciones, BorderLayout.SOUTH);

        centro.add(izquierda);
        centro.add(derecha);
        add(centro, BorderLayout.CENTER);
    }

    private static JPanel fila(java.awt.Component... cs) {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        for (java.awt.Component c : cs) p.add(c);
        return p;
    }

    @Override
    public void refrescar() {
        List<Producto> disponibles = new ArrayList<>();
        for (Producto p : sistema().getProductos()) {
            boolean delRubro = "tienda".equals(rubro) ? p instanceof ProductoTienda : p instanceof ProductoCafeteria;
            if (delRubro && p.getCantidadTotal() > 0) disponibles.add(p);
        }
        catalogo.setFilas(disponibles);
        Usuario u = usuario();
        String predeterminado = u.getCodigoGuardado();
        if (u instanceof Empleado && ((Empleado) u).isCodigoActivo()) predeterminado = ((Empleado) u).getCodigoDescuento();
        if (codigo.getText().isEmpty() && predeterminado != null) codigo.setText(predeterminado);
        String texto = "Puntos disponibles: " + u.getPuntosFidelidad() + " (1 punto = $1)";
        if (u instanceof Socio) texto += " · Bono de torneo: " + Textos.pesos(((Socio) u).getSaldoBonosTorneo());
        saldos.setText(texto);
        mostrarCarrito();
    }

    private void agregar() {
        Producto p = catalogo.seleccion(tablaCatalogo, "un producto");
        int n = Campos.leerEntero(cantidad);
        carrito.merge(p, n, Integer::sum);
        mostrarCarrito();
    }

    private void mostrarCarrito() { modeloCarrito.setFilas(new ArrayList<>(carrito.entrySet())); }

    private void comprar() {
        Usuario u = usuario();
        boolean ok = ejecutar(() -> {
            if (carrito.isEmpty()) throw new IllegalStateException("El carrito está vacío.");
            Transaccion t = u.iniciarTransaccion(null, rubro);
            try {
                for (Map.Entry<Producto, Integer> e : carrito.entrySet()) t.agregarDetalle(e.getKey(), e.getValue());
                if ("cafeteria".equals(rubro)) {
                    List<String> alergenos = t.consultarAlergenos();
                    if (!alergenos.isEmpty() && !Dialogos.confirmar(this, "Su pedido contiene: " + String.join(", ", alergenos) + ".\n¿Desea continuar?"))
                        throw new IllegalStateException("Compra cancelada por alérgenos.");
                }
                if (conCodigo.isSelected()) t.aplicarCodigoDescuento(Campos.leerTexto(codigo, "el código"), sistema().getEmpleados());
                else if (conPuntos.isSelected()) t.redimirPuntos(Campos.leerEntero(puntos));
                else if (conBono.isSelected()) t.redimirBonoTorneo(Campos.leerDecimal(bono, "El valor del bono"));
                if ("cafeteria".equals(rubro)) t.calcularPropina(Campos.leerDecimal(propina, "La propina"));
                String resumen = String.format("Subtotal: %s%nDescuento por código: %s%nImpuesto: %s%nPuntos redimidos: -%s%nBono de torneo: -%s%nPropina: %s%n%nTOTAL: %s%n%n¿Confirmar la compra?",
                        Textos.pesos(t.calcularSubtotal()), Textos.pesos(t.getDescuento()), Textos.pesos(t.calcularImpuestos()),
                        Textos.pesos(t.getPuntosRedimidos()), Textos.pesos(t.getBonoTorneoRedimido()), Textos.pesos(t.getPropina()), Textos.pesos(t.getTotal()));
                if (!Dialogos.confirmar(this, resumen)) throw new IllegalStateException("Compra cancelada.");
                t.confirmar();
            } catch (RuntimeException e) {
                u.getTransacciones().remove(t);
                throw e;
            }
        }, null);
        if (ok) {
            Transaccion ultima = u.getTransacciones().get(u.getTransacciones().size() - 1);
            Dialogos.info(this, String.format("Compra confirmada. Total: %s. Puntos ganados: %d. Saldo de puntos: %d.",
                    Textos.pesos(ultima.getTotal()), ultima.getPuntosFidelidad(), u.getPuntosFidelidad()));
            carrito.clear();
            sinPromocion.setSelected(true);
            refrescar();
        }
    }
}
