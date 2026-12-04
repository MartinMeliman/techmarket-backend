package cl.tienda.techmarket.exception;

/**
 * Se lanza cuando se pide un recurso que no existe, por ejemplo
 * el producto con id 999. El manejador global la traduce a un 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
