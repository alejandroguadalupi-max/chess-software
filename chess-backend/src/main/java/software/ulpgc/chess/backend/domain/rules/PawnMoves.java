package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.List;

/** Avance simple y doble, capturas en diagonal, captura al paso y promoción. */
final class PawnMoves implements PieceMoves {
    private static final List<PieceType> PROMOTIONS =
            List.of(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT);

    @Override
    public void collect(Position position, Square from, List<Move> moves) {
        Color color = position.sideToMove();
        var board = position.board();
        from.offset(0, color.forward()).filter(board::isEmpty).ifPresent(oneStep -> {
            add(color, from, oneStep, moves);
            if (from.rank() == color.pawnStartRank()) {
                oneStep.offset(0, color.forward()).filter(board::isEmpty)
                        .ifPresent(twoSteps -> moves.add(Move.of(from, twoSteps)));
            }
        });
        for (int side : new int[]{-1, 1}) {
            from.offset(side, color.forward()).ifPresent(target -> {
                boolean capture = board.hasPieceOf(target, color.opposite());
                boolean enPassant = target.equals(position.enPassantTarget());
                if (capture || enPassant) add(color, from, target, moves);
            });
        }
    }

    private void add(Color color, Square from, Square to, List<Move> moves) {
        if (to.rank() == color.promotionRank()) {
            PROMOTIONS.forEach(type -> moves.add(new Move(from, to, type)));
        } else {
            moves.add(Move.of(from, to));
        }
    }
}
