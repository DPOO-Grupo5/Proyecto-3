package club.interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.interfaz.comun.Textos;
import club.modelo.tienda.Producto;
import club.modelo.tienda.SugerenciaProducto;
import club.modelo.usuarios.Administrador;
import club.modelo.usuarios.Empleado;

/** Estado del inventario (HU-A07), mover (HU-A08), reabastecer (HU-A09) y resolver sugerencias (HU-A10). */
public class PanelInventario extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private static final String TODAS = "todas";
    private final Selector<String> filtro = new Selector<>("una ubicación", s -> s);
    private final JTextArea estado = new JTextArea();
    private final Selector<Producto> producto = new Selector<>("un producto", p -> p.getNombre() + " (total " + p.getCantidadTotal() + ")");
    private final Selector<String> origen = new Selector<>("el origen", s -> s), destino = new Selector<>("el destino", s -> s);
    private final JSpinner cantidad = Campos.entero(1, 1, 9999);
    private final ModeloTabla<SugerenciaProducto> sugerencias = new ModeloTabla<SugerenciaProducto>()
            .columna("Producto", s -> s.getProducto().getNombre()).columna("Tipo", s -> Textos.tipoProducto(s.getProducto()))
            .columna("Precio", s -> Textos.pesos(s.getProducto().getPrecio())).columna("Autor", s -> s.getAutor() == null ? "" : s.getAutor())
            .columna("Descripción", s -> s.getDescripcion() == null ? "" : s.getDescripcion());
    private final JTable tablaSugerencias = sugerencias.crearTabla();
    private final JTextField motivo = new JTextField(24);

    public PanelInventario(VentanaPrincipal ventana) {
        super(ventana, "Inventario y sugerencias", "Existencias por ubicación (tienda, cafetería, bodega). Mover o reabastecer valida ubicaciones y cantidades.");
        estado.setEditable(false);
        estado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        List<String> ubicaciones = Arrays.asList("tienda", "cafeteria", "bodega");
        List<String> conTodas = new ArrayList<>();
        conTodas.add(TODAS);
        conTodas.addAll(ubicaciones);
        filtro.setOpciones(conTodas);
        origen.setOpciones(ubicaciones);
        destino.setOpciones(ubicaciones);
        filtro.addActionListener(e -> consultar(this::mostrarEstado));
        Administrador admin = (Administrador) usuario();
        JButton mover = new JButton("Mover");
        mover.addActionListener(e -> ejecutar(() -> admin.moverInventario(producto.getSeleccion(), origen.getSeleccion(), destino.getSeleccion(), Campos.leerEntero(cantidad)), "Existencias movidas."));
        JButton reabastecer = Estilo.botonPrincipal("Reabastecer en el destino");
        reabastecer.addActionListener(e -> ejecutar(() -> admin.reabastecer(producto.getSeleccion(), destino.getSeleccion(), Campos.leerEntero(cantidad)), "Existencia aumentada."));
        JButton aprobar = Estilo.botonPrincipal("Aprobar");
        aprobar.addActionListener(e -> ejecutar(() -> admin.resolverSugerencia(sugerencias.seleccion(tablaSugerencias, "una sugerencia"), true, sistema()),
                "Sugerencia aprobada: el producto entra al catálogo con cantidad 0 (reabastézcalo para venderlo)."));
        JButton rechazar = new JButton("Rechazar con motivo");
        rechazar.addActionListener(e -> ejecutar(() -> admin.rechazarSugerencia(sugerencias.seleccion(tablaSugerencias, "una sugerencia"), Campos.leerTexto(motivo, "el motivo")),
                "Sugerencia rechazada; el empleado verá el motivo."));

        JPanel izquierda = new JPanel(new BorderLayout(0, 6));
        izquierda.setOpaque(false);
        izquierda.setBorder(Estilo.grupo("Estado del inventario"));
        izquierda.add(new Formulario().campo("Ubicación:", filtro), BorderLayout.NORTH);
        izquierda.add(new JScrollPane(estado), BorderLayout.CENTER);
        Formulario mov = new Formulario().campo("Producto:", producto).campo("Origen (mover):", origen).campo("Destino:", destino).campo("Cantidad:", cantidad).botones(mover, reabastecer);
        mov.setBorder(Estilo.grupo("Mover o reabastecer"));
        izquierda.add(mov, BorderLayout.SOUTH);
        JPanel derecha = new JPanel(new BorderLayout(0, 6));
        derecha.setOpaque(false);
        derecha.setBorder(Estilo.grupo("Sugerencias pendientes de los empleados"));
        derecha.add(new JScrollPane(tablaSugerencias), BorderLayout.CENTER);
        derecha.add(new Formulario().campo("Motivo (si rechaza):", motivo).botones(aprobar, rechazar), BorderLayout.SOUTH);
        JPanel centro = new JPanel(new GridLayout(1, 2, 10, 0));
        centro.setOpaque(false);
        centro.add(izquierda);
        centro.add(derecha);
        add(centro, BorderLayout.CENTER);
    }

    private void mostrarEstado() {
        String f = filtro.getSeleccionOpcional();
        estado.setText(((Administrador) usuario()).estadoInventario(sistema(), f == null || TODAS.equals(f) ? null : f));
        estado.setCaretPosition(0);
    }

    @Override
    public void refrescar() {
        producto.setOpciones(sistema().getProductos());
        List<SugerenciaProducto> pendientes = new ArrayList<>();
        for (Empleado e : sistema().getEmpleados())
            for (SugerenciaProducto s : e.getSugerencias()) if ("Pendiente".equalsIgnoreCase(s.getEstado())) pendientes.add(s);
        sugerencias.setFilas(pendientes);
        mostrarEstado();
    }
}
