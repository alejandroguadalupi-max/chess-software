package software.ulpgc.chess.backend.domain.model;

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

    public int backRank() {
        return backRank;
    }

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
