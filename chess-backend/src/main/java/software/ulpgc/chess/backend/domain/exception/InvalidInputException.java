package software.ulpgc.chess.backend.domain.exception;

public final class InvalidInputException extends ChessException {
    public InvalidInputException(String message) {
        super(message);
    }
}
