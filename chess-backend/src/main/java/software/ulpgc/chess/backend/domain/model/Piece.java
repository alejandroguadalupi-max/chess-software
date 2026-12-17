package software.ulpgc.chess.backend.domain.model;

import java.util.Objects;
import java.util.Optional;

public record Piece(Color color, PieceType type) {
    private static final Piece[][] ALL = new Piece[Color.values().length][PieceType.values().length];

    static {
        for (Color color : Color.values()) {
            for (PieceType type : PieceType.values()) {
                ALL[color.ordinal()][type.ordinal()] = new Piece(color, type);
            }
        }
    }

    public Piece {
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(type, "type");
    }

    public static Piece of(Color color, PieceType type) {
        return ALL[color.ordinal()][type.ordinal()];
    }

    public static Optional<Piece> fromSymbol(char symbol) {
        Color color = Character.isUpperCase(symbol) ? Color.WHITE : Color.BLACK;
        return PieceType.fromSymbol(symbol).map(type -> of(color, type));
    }

    public char symbol() {
        return color == Color.WHITE ? Character.toUpperCase(type.symbol()) : type.symbol();
    }

    public boolean is(PieceType other) {
        return type == other;
    }

    public boolean belongsTo(Color other) {
        return color == other;
    }

    @Override
    public String toString() {
        return String.valueOf(symbol());
    }
}
