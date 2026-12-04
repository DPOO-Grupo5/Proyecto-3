package club.interfaz.comun;

import club.modelo.deportesconjunto.Equipo;
import club.modelo.competencias.PartidoCompetencia;
import club.modelo.deportesindividuales.DisciplinaIndividual;
import club.modelo.deportesindividuales.EstadisticaIndividual;
import club.modelo.deportesindividuales.EstadisticaTenisMesa;
import club.modelo.deportesindividuales.EstadisticaTenisPadel;
import club.modelo.deportesindividuales.PartidoPractica;
import club.modelo.instalaciones.Instalacion;
import club.modelo.cafeteria.Bebida;
import club.modelo.tienda.Producto;
import club.modelo.tienda.ProductoTienda;
import club.modelo.cafeteria.Snack;
import club.modelo.usuarios.Usuario;

/** Etiquetas legibles de los objetos del dominio para listas, tablas y mensajes. */
public final class Textos {
    private Textos() { }

    public static String persona(Usuario u) { return u == null ? "-" : u.getNombre() + " (" + u.getLogin() + ")"; }

    public static String disciplina(DisciplinaIndividual d) {
        if (d == null) return "-";
        String n = d.getClass().getSimpleName();
        return "TenisMesa".equals(n) ? "Tenis de mesa" : "Padel".equals(n) ? "Pádel" : n;
    }

    public static String equipo(Equipo e) {
        return e.getNombre() + " (" + e.getDeporte().getNombre() + ", " + e.getCategoria().getNombre() + ")";
    }

    public static String instalacion(Instalacion i) {
        return i.getNombre() + (i.isTechada() ? " · techada" : "") + " · " + i.getJugadoresMin() + "–" + i.getJugadoresMax() + " jugadores";
    }

    public static String equiposDe(PartidoCompetencia p) {
        if (p.getEquipos().size() < 2) return "partido sin definir";
        return p.getEquipos().get(0).getNombre() + " vs " + p.getEquipos().get(1).getNombre();
    }

    public static String participantes(PartidoPractica p) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.getParticipantes().size(); i++) {
            if (i > 0) sb.append(" · ");
            sb.append(p.getParticipantes().get(i).getSocio().getNombre());
        }
        return sb.toString();
    }

    public static String estadistica(EstadisticaIndividual e) {
        if (e instanceof EstadisticaTenisPadel) {
            EstadisticaTenisPadel t = (EstadisticaTenisPadel) e;
            return "games " + t.getGamesGanados() + ", aces " + t.getAces() + ", errores " + t.getErroresNoForzados();
        }
        if (e instanceof EstadisticaTenisMesa) return "puntos " + ((EstadisticaTenisMesa) e).getPuntosTotales();
        return "";
    }

    public static String tipoProducto(Producto p) {
        if (p instanceof ProductoTienda) return ((ProductoTienda) p).getCategoria();
        if (p instanceof Bebida) return ((Bebida) p).esCaliente() ? "bebida caliente" : "bebida fría";
        if (p instanceof Snack) return "snack (alérgenos: " + String.join(", ", ((Snack) p).getAlergenos()) + ")";
        return "";
    }

    public static String pesos(double valor) { return String.format("$%,.0f", valor); }
}
