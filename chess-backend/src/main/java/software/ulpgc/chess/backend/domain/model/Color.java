package software.ulpgc.chess.backend.domain.model;

/** Bando de una pieza o de un jugador. Conoce su geometría: fila inicial y sentido de avance. */
public enum Color {
    WHITE('w', 0, 1),
    BLACK('b', 7, -1);

    private final char fenSymbol;
    private final int backRank;
    private final int forward;

    Color(char fenSymbol, int backRank, int forward) {
        this.fenSymbol = fenSymbol;
        this.backRank = backRank;
        this.forward = forward;
    }

    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /** Fila (0-7) en la que empiezan las piezas mayores de este bando. */
    public int backRank() {
        return backRank;
    }

    /** +1 si avanza hacia filas mayores (blancas), -1 en caso contrario (negras). */
    public int forward() {
        return forward;
    }

    public int pawnStartRank() {
        return backRank + forward;
    }

    public int promotionRank() {
        return opposite().backRank();
    }

    public char fenSymbol() {
        return fenSymbol;
    }

    public static Color fromFenSymbol(char symbol) {
        for (Color color : values()) {
            if (color.fenSymbol == symbol) return color;
        }
        throw new IllegalArgumentException("Bando desconocido: " + symbol);
    }
}
