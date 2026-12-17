package software.ulpgc.chess.backend.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Los dos enroques descritos por datos (columnas), no por casillas fijas: así el mismo código
 * sirve para blancas y negras y no aparecen literales como "h1" o "a8" repartidos por las reglas.
 */
public enum CastlingSide {
    KING_SIDE(7, 6, 5),
    QUEEN_SIDE(0, 2, 3);

    private static final int KING_FILE = 4;

    private final int rookFile;
    private final int kingTargetFile;
    private final int rookTargetFile;

    CastlingSide(int rookFile, int kingTargetFile, int rookTargetFile) {
        this.rookFile = rookFile;
        this.kingTargetFile = kingTargetFile;
        this.rookTargetFile = rookTargetFile;
    }

    public Square kingFrom(Color color) {
        return Square.at(KING_FILE, color.backRank());
    }

    public Square kingTo(Color color) {
        return Square.at(kingTargetFile, color.backRank());
    }

    public Square rookFrom(Color color) {
        return Square.at(rookFile, color.backRank());
    }

    public Square rookTo(Color color) {
        return Square.at(rookTargetFile, color.backRank());
    }

    /** Casillas entre rey y torre: deben estar vacías. */
    public List<Square> squaresBetween(Color color) {
        List<Square> result = new ArrayList<>();
        int from = Math.min(KING_FILE, rookFile) + 1;
        int to = Math.max(KING_FILE, rookFile) - 1;
        for (int file = from; file <= to; file++) result.add(Square.at(file, color.backRank()));
        return result;
    }

    /** Casillas que cruza el rey (sin contar la de salida): no pueden estar atacadas. */
    public List<Square> kingPath(Color color) {
        List<Square> result = new ArrayList<>();
        int step = Integer.signum(kingTargetFile - KING_FILE);
        for (int file = KING_FILE + step; file != kingTargetFile + step; file += step) {
            result.add(Square.at(file, color.backRank()));
        }
        return result;
    }

    /** Un movimiento de rey de dos columnas desde su casilla inicial es un enroque. */
    public static Optional<CastlingSide> of(Piece piece, Move move) {
        if (!piece.is(PieceType.KING) || Math.abs(move.to().file() - move.from().file()) != 2) {
            return Optional.empty();
        }
        return Optional.of(move.to().file() > move.from().file() ? KING_SIDE : QUEEN_SIDE);
    }
}
