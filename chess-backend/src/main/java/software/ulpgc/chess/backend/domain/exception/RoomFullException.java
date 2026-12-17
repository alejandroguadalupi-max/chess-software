package software.ulpgc.chess.backend.domain.exception;

public final class RoomFullException extends ChessException {
    public RoomFullException(String roomCode) {
        super("La sala " + roomCode + " ya tiene dos jugadores. Puedes entrar como espectador.");
    }
}
