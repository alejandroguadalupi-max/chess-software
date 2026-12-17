package software.ulpgc.chess.backend.domain.exception;

public abstract class ChessException extends RuntimeException {
    protected ChessException(String message) {
        super(message);
    }
}
