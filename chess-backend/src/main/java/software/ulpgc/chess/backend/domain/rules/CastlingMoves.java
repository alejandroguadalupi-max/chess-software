package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.CastlingSide;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.List;

/**
 * Enroque: se conserva el derecho, la torre sigue en su sitio, el camino está libre,
 * el rey no está en jaque y no atraviesa ni termina en una casilla atacada.
 */
final class CastlingMoves implements PieceMoves {
    private final AttackDetector attacks;

    CastlingMoves(AttackDetector attacks) {
        this.attacks = attacks;
    }

    @Override
    public void collect(Position position, Square from, List<Move> moves) {
        Color color = position.sideToMove();
        for (CastlingSide side : CastlingSide.values()) {
            if (canCastle(position, color, side, from)) moves.add(Move.of(from, side.kingTo(color)));
        }
    }

    private boolean canCastle(Position position, Color color, CastlingSide side, Square from) {
        var board = position.board();
        return position.castlingRights().allows(color, side)
                && from.equals(side.kingFrom(color))
                && board.has(side.rookFrom(color), Piece.of(color, PieceType.ROOK))
                && side.squaresBetween(color).stream().allMatch(board::isEmpty)
                && !attacks.isAttacked(board, from, color.opposite())
                && side.kingPath(color).stream().noneMatch(square -> attacks.isAttacked(board, square, color.opposite()));
    }
}
