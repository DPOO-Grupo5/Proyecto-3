package club.interfaz;

import club.modelo.SistemaClub;
import club.persistencia.ArchivoPlano;
import club.persistencia.DatosIniciales;

/**
 * Estado compartido por todas las ventanas: el sistema cargado desde la persistencia y el archivo donde se
 * guarda. La interfaz guarda después de cada operación exitosa, igual que las consolas del Proyecto 2.
 */
public class ContextoClub {
    /** Carpeta de datos predeterminada; se puede cambiar con -Dclub.datos=ruta en los argumentos de la VM. */
    public static final String CARPETA_DATOS = System.getProperty("club.datos", "datos_seneca");

    private final ArchivoPlano archivo;
    private final SistemaClub sistema;

    public ContextoClub(String carpeta) {
        this.archivo = new ArchivoPlano(carpeta);
        this.sistema = archivo.existeEstado() ? archivo.cargarEstado() : new SistemaClub();
        DatosIniciales.completar(sistema);
        sistema.completarDatosFaltantes();
        guardar();
    }

    public SistemaClub getSistema() { return sistema; }

    public String getCarpeta() { return archivo.getCarpeta().getPath(); }

    public void guardar() { archivo.guardarEstado(sistema); }
}
