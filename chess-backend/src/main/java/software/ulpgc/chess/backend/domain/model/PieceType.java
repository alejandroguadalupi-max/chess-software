package software.ulpgc.chess.backend.domain.model;

import java.util.Optional;

/** Tipos de pieza con su símbolo en notación inglesa (la que usan FEN y UCI). */
public enum PieceType {
    PAWN('p'),
    KNIGHT('n'),
    BISHOP('b'),
    ROOK('r'),
    QUEEN('q'),
    KING('k');

    private final char symbol;

    PieceType(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    /** Un peón solo puede convertirse en dama, torre, alfil o caballo. */
    public boolean isPromotionChoice() {
        return this == QUEEN || this == ROOK || this == BISHOP || this == KNIGHT;
    }

    public static Optional<PieceType> fromSymbol(char symbol) {
        char lower = Character.toLowerCase(symbol);
        for (PieceType type : values()) {
            if (type.symbol == lower) return Optional.of(type);
        }
        return Optional.empty();
    }
}
