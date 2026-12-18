package software.ulpgc.chess.frontend.model;

public record MoveView(int number, String player, String color, String from, String to, String promotion,
                       String piece, String captured, String notation, String fenAfter, String boardAfter,
                       String playedAt) {
}
