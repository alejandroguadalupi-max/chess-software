package software.ulpgc.chess.backend.domain.model;

import java.util.Objects;
import java.util.Optional;

/**
 * Estado completo de una posición de ajedrez (lo mismo que guarda una cadena FEN).
 * Es un valor inmutable: las reglas producen posiciones nuevas en lugar de modificar esta.
 */
public record Position(Board board, Color sideToMove, CastlingRights castlingRights,
                       Square enPassantTarget, int halfmoveClock, int fullmoveNumber) {

    private static final PieceType[] BACK_RANK = {
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
    };

    public Position {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(sideToMove, "sideToMove");
        Objects.requireNonNull(castlingRights, "castlingRights");
        if (halfmoveClock < 0) throw new IllegalArgumentException("El contador de medio movimiento no puede ser negativo.");
        if (fullmoveNumber < 1) throw new IllegalArgumentException("El número de jugada empieza en 1.");
    }

    public static Position initial() {
        Board.Builder board = Board.builder();
        for (Color color : Color.values()) {
            for (int file = 0; file < 8; file++) {
                board.put(Square.at(file, color.backRank()), Piece.of(color, BACK_RANK[file]));
                board.put(Square.at(file, color.pawnStartRank()), Piece.of(color, PieceType.PAWN));
            }
        }
        return new Position(board.build(), Color.WHITE, CastlingRights.ALL, null, 0, 1);
    }

    public Optional<Square> enPassant() {
        return Optional.ofNullable(enPassantTarget);
    }

    /** Lo que cuenta para la regla de repetición: todo salvo los contadores. */
    public Key repetitionKey() {
        return new Key(board, sideToMove, castlingRights, enPassantTarget);
    }

    public record Key(Board board, Color sideToMove, CastlingRights castlingRights, Square enPassantTarget) {
    }
}
