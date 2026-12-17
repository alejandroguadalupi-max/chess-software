package software.ulpgc.chess.backend.adapter.in.http.dto;

public final class Requests {
    private Requests() {
    }

    public record CreateRoom(String playerName, Boolean privateRoom) {
    }

    public record PlayerAction(String playerName) {
    }

    public record PlayMove(String playerName, String from, String to, String promotion) {
    }

    public record SendMessage(String author, String text) {
    }
}
