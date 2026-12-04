package club.interfaz.empleado;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import club.interfaz.PanelSeccion;
import club.interfaz.VentanaPrincipal;
import club.interfaz.comun.Campos;
import club.interfaz.comun.Estilo;
import club.interfaz.comun.Formulario;
import club.interfaz.comun.ModeloTabla;
import club.interfaz.comun.Selector;
import club.modelo.cafeteria.Bebida;
import club.modelo.cafeteria.Snack;
import club.modelo.tienda.Producto;
import club.modelo.tienda.ProductoTienda;
import club.modelo.tienda.SugerenciaProducto;
import club.modelo.usuarios.Empleado;

/** Sugerir un artículo de tienda o un producto de cafetería (HU-E05) y ver la respuesta del administrador. */
public class PanelSugerencias extends PanelSeccion {
    private static final long serialVersionUID = 1L;
    private final ModeloTabla<SugerenciaProducto> sugerencias = new ModeloTabla<SugerenciaProducto>()
            .columna("Producto", s -> s.getProducto() == null ? "-" : s.getProducto().getNombre())
            .columna("Descripción", s -> s.getDescripcion() == null ? "" : s.getDescripcion())
            .columna("Estado", SugerenciaProducto::getEstado)
            .columna("Motivo del rechazo", s -> s.getMotivoRechazo() == null ? "" : s.getMotivoRechazo());
    private final Selector<String> tipo = new Selector<>("el tipo", s -> s);
    private final JTextField nombre = new JTextField(18), precio = new JTextField(8), categoria = new JTextField(12),
            alergenos = new JTextField(18), descripcion = new JTextField(24);
    private final JCheckBox caliente = new JCheckBox("Es una bebida caliente");

    public PanelSugerencias(VentanaPrincipal ventana) {
        super(ventana, "Sugerir productos", "El administrador aprueba o rechaza cada sugerencia; si la rechaza, aquí verá el motivo.");
        tipo.setOpciones(Arrays.asList("Artículo de tienda", "Bebida", "Snack"));
        JButton enviar = Estilo.botonPrincipal("Enviar sugerencia");
        enviar.addActionListener(e -> ejecutar(() -> ((Empleado) usuario()).sugerirProducto(producto(), Campos.leerTexto(descripcion, "la descripción")),
                "Sugerencia enviada al administrador."));
        Formulario f = new Formulario().campo("Tipo:", tipo).campo("Nombre:", nombre).campo("Precio:", precio)
                .campo("Categoría (tienda):", categoria).completo(caliente).campo("Alérgenos (snack, separados por coma):", alergenos)
                .campo("Descripción:", descripcion).botones(enviar);
        f.setBorder(Estilo.grupo("Nueva sugerencia"));
        add(f, BorderLayout.WEST);
        JScrollPane s = new JScrollPane(sugerencias.crearTabla());
        s.setBorder(Estilo.grupo("Mis sugerencias"));
        add(s, BorderLayout.CENTER);
    }

    private Producto producto() {
        String n = Campos.leerTexto(nombre, "el nombre");
        double p = Campos.leerDecimal(precio, "El precio");
        switch (tipo.getSeleccion()) {
            case "Artículo de tienda": return new ProductoTienda(n, p, Campos.leerTexto(categoria, "la categoría"));
            case "Bebida": return new Bebida(n, p, caliente.isSelected());
            default:
                List<String> lista = new ArrayList<>();
                for (String a : alergenos.getText().split(",")) if (!a.trim().isEmpty()) lista.add(a.trim());
                return new Snack(n, p, lista);
        }
    }

    @Override
    public void refrescar() { sugerencias.setFilas(((Empleado) usuario()).getSugerencias()); }
}
