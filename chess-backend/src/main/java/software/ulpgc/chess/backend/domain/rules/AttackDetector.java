package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.Board;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.Optional;

/**
 * Responde si una casilla está atacada por un bando. Se mira "hacia fuera" desde la casilla objetivo,
 * buscando la pieza que podría atacarla en cada dirección, en lugar de recorrer todas las piezas.
 */
public final class AttackDetector {

    public boolean isAttacked(Board board, Square target, Color attacker) {
        return attackedByPawn(board, target, attacker)
                || attackedByStep(board, target, Piece.of(attacker, PieceType.KNIGHT), Directions.KNIGHT_JUMPS)
                || attackedByStep(board, target, Piece.of(attacker, PieceType.KING), Directions.KING_STEPS)
                || attackedAlong(board, target, attacker, Directions.DIAGONALS, PieceType.BISHOP)
                || attackedAlong(board, target, attacker, Directions.ORTHOGONALS, PieceType.ROOK);
    }

    public boolean isInCheck(Board board, Color color) {
        return isAttacked(board, board.kingOf(color), color.opposite());
    }

    private boolean attackedByPawn(Board board, Square target, Color attacker) {
        Piece pawn = Piece.of(attacker, PieceType.PAWN);
        int behind = -attacker.forward();
        return isPiece(board, target.offset(-1, behind), pawn) || isPiece(board, target.offset(1, behind), pawn);
    }

    private boolean attackedByStep(Board board, Square target, Piece attacker, int[][] offsets) {
        for (int[] offset : offsets) {
            if (isPiece(board, target.offset(offset[0], offset[1]), attacker)) return true;
        }
        return false;
    }

    /** Una dama ataca como un alfil y como una torre, por eso se comprueba en ambas líneas. */
    private boolean attackedAlong(Board board, Square target, Color attacker, int[][] directions, PieceType slider) {
        for (int[] direction : directions) {
            Optional<Square> current = target.offset(direction[0], direction[1]);
            while (current.isPresent() && board.isEmpty(current.get())) {
                current = current.get().offset(direction[0], direction[1]);
            }
            if (current.isPresent()) {
                Piece blocker = board.pieceAt(current.get()).orElseThrow();
                if (blocker.belongsTo(attacker) && (blocker.is(slider) || blocker.is(PieceType.QUEEN))) return true;
            }
        }
        return false;
    }

    private boolean isPiece(Board board, Optional<Square> square, Piece piece) {
        return square.isPresent() && board.has(square.get(), piece);
    }
}
