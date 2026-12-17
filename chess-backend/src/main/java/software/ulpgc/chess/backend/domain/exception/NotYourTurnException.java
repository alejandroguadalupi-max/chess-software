package software.ulpgc.chess.backend.domain.exception;

/** Un jugador intenta mover cuando le toca al rival. */
public final class NotYourTurnException extends ChessException {
    public NotYourTurnException(String playerName) {
        super("No es el turno de " + playerName + ".");
    }
}
