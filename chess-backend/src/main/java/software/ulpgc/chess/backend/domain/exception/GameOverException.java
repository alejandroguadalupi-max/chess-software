package software.ulpgc.chess.backend.domain.exception;

/** La partida ya terminó y no admite más jugadas. */
public final class GameOverException extends ChessException {
    public GameOverException() {
        super("La partida ya ha terminado.");
    }
}
