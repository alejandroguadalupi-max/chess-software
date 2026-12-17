package software.ulpgc.chess.backend.domain.exception;

public final class NotAParticipantException extends ChessException {
    public NotAParticipantException(String playerName, String roomCode) {
        super(playerName + " no juega en la sala " + roomCode + ".");
    }
}
