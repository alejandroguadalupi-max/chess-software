package software.ulpgc.chess.backend.adapter.in.http.dto;

public record MoveDto(int number, String player, String color, String from, String to, String promotion,
                      String piece, String captured, String notation, String fenAfter, String boardAfter,
                      String playedAt) {
}
