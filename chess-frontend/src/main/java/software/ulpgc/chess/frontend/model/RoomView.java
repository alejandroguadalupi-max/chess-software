package software.ulpgc.chess.frontend.model;

import java.util.List;

public record RoomView(String code, String visibility, String status, String createdAt,
                       String whitePlayer, String blackPlayer, String turn, boolean inCheck,
                       Result result, String fen, String board, Presence presence,
                       List<MoveView> moves, List<ChatLine> chat) {

    public static final String INITIAL_BOARD = "rnbqkbnrpppppppp................................PPPPPPPPRNBQKBNR";

    public record Result(String winner, String reason) {
    }

    public record Presence(boolean whiteOnline, boolean blackOnline, int spectators) {
    }

    public RoomView {
        moves = moves == null ? List.of() : List.copyOf(moves);
        chat = chat == null ? List.of() : List.copyOf(chat);
    }

    public char pieceAt(String square) {
        return pieceAt(board, square);
    }

    public static char pieceAt(String board, String square) {
        int file = square.charAt(0) - 'a';
        int rank = square.charAt(1) - '1';
        return board.charAt((7 - rank) * 8 + file);
    }

    public Side sideOf(String name) {
        if (name == null) return Side.SPECTATOR;
        if (name.equalsIgnoreCase(whitePlayer)) return Side.WHITE;
        if (name.equalsIgnoreCase(blackPlayer)) return Side.BLACK;
        return Side.SPECTATOR;
    }

    public boolean isInProgress() {
        return "IN_PROGRESS".equals(status);
    }

    public boolean isFinished() {
        return "FINISHED".equals(status);
    }

    public boolean isTurnOf(Side side) {
        return isInProgress() && side.name().equals(turn);
    }

    public MoveView lastMove() {
        return moves.isEmpty() ? null : moves.getLast();
    }
}
