package software.ulpgc.chess.backend.domain.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Disposición inmutable de las piezas. Solo responde "qué hay en cada casilla"; no conoce reglas. */
public final class Board {
    private final Piece[] squares;

    private Board(Piece[] squares) {
        this.squares = squares;
    }

    public static Board empty() {
        return new Board(new Piece[64]);
    }

    public static Builder builder() {
        return empty().toBuilder();
    }

    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(squares[square.index()]);
    }

    public boolean isEmpty(Square square) {
        return squares[square.index()] == null;
    }

    public boolean hasPieceOf(Square square, Color color) {
        Piece piece = squares[square.index()];
        return piece != null && piece.belongsTo(color);
    }

    public boolean has(Square square, Piece piece) {
        return piece.equals(squares[square.index()]);
    }

    public List<Square> squaresOf(Color color) {
        List<Square> result = new ArrayList<>(16);
        for (Square square : Square.all()) {
            if (hasPieceOf(square, color)) result.add(square);
        }
        return result;
    }

    /** Piezas ordenadas por casilla (a1, b1, ... h8). */
    public Map<Square, Piece> pieces() {
        Map<Square, Piece> result = new LinkedHashMap<>();
        for (Square square : Square.all()) {
            pieceAt(square).ifPresent(piece -> result.put(square, piece));
        }
        return Collections.unmodifiableMap(result);
    }

    public Square kingOf(Color color) {
        Piece king = Piece.of(color, PieceType.KING);
        for (Square square : Square.all()) {
            if (has(square, king)) return square;
        }
        throw new IllegalStateException("No hay rey " + color + " en el tablero.");
    }

    public Builder toBuilder() {
        return new Builder(squares.clone());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Board board && Arrays.equals(squares, board.squares);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(squares);
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            for (int file = 0; file < 8; file++) {
                text.append(pieceAt(Square.at(file, rank)).map(Piece::toString).orElse("."));
            }
            if (rank > 0) text.append('\n');
        }
        return text.toString();
    }

    /** Construcción paso a paso de un tablero nuevo sin modificar el original. */
    public static final class Builder {
        private final Piece[] squares;

        private Builder(Piece[] squares) {
            this.squares = squares;
        }

        public Builder put(Square square, Piece piece) {
            squares[square.index()] = piece;
            return this;
        }

        public Builder remove(Square square) {
            squares[square.index()] = null;
            return this;
        }

        public Board build() {
            return new Board(squares.clone());
        }
    }
}
