package software.ulpgc.chess.backend.domain.exception;

/** El movimiento está bien escrito, pero las reglas del ajedrez no lo permiten en la posición actual. */
public final class IllegalMoveException extends ChessException {
    public IllegalMoveException(String message) {
        super(message);
    }
}
