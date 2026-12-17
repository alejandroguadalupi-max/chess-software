package software.ulpgc.chess.backend.domain.exception;

public final class GameNotStartedException extends ChessException {
    public GameNotStartedException(String roomCode) {
        super("La partida de la sala " + roomCode + " todavía espera a un rival.");
    }
}
