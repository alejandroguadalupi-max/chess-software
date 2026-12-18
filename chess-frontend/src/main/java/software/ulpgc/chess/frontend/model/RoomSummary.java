package software.ulpgc.chess.frontend.model;

public record RoomSummary(String code, String whitePlayer, String blackPlayer, String status,
                          int moveCount, String createdAt) {

    public boolean isWaitingForOpponent() {
        return "WAITING_FOR_OPPONENT".equals(status);
    }
}
