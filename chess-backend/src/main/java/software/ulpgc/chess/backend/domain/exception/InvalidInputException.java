package software.ulpgc.chess.backend.domain.exception;

/** Datos incompletos o con formato incorrecto: nombre vacío, casilla inexistente, código mal escrito... */
public final class InvalidInputException extends ChessException {
    public InvalidInputException(String message) {
        super(message);
    }
}
