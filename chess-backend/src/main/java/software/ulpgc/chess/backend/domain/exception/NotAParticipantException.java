package software.ulpgc.chess.backend.domain.exception;

/** El usuario que realiza la acción no es uno de los dos jugadores de la sala. */
public final class NotAParticipantException extends ChessException {
    public NotAParticipantException(String playerName, String roomCode) {
        super(playerName + " no juega en la sala " + roomCode + ".");
    }
}
