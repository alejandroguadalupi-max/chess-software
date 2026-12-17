package software.ulpgc.chess.backend.domain.exception;

public final class GameOverException extends ChessException {
    public GameOverException() {
        super("La partida ya ha terminado.");
    }
}
