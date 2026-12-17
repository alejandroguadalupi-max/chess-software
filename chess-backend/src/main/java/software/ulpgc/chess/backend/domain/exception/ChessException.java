package software.ulpgc.chess.backend.domain.exception;

/**
 * Raíz de los errores de negocio. Cada subclase expresa un motivo concreto para que los
 * adaptadores de entrada (HTTP) puedan traducirlo a una respuesta sin inspeccionar mensajes.
 */
public abstract class ChessException extends RuntimeException {
    protected ChessException(String message) {
        super(message);
    }
}
