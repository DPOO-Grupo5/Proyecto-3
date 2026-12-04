package club.interfaz.comun;

/** Operación de la interfaz que llama a la lógica; puede lanzar las excepciones con las que la lógica rechaza. */
@FunctionalInterface
public interface Accion {
    void ejecutar();
}
