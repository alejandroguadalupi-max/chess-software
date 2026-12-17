package software.ulpgc.chess.backend.domain.exception;

public final class IllegalMoveException extends ChessException {
    public IllegalMoveException(String message) {
        super(message);
    }
}
