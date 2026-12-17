package software.ulpgc.chess.backend.domain.exception;

public final class NotYourTurnException extends ChessException {
    public NotYourTurnException(String playerName) {
        super("No es el turno de " + playerName + ".");
    }
}
