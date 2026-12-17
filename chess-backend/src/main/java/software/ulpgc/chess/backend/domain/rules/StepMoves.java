package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.List;

/** Piezas que saltan una sola vez en cada dirección: caballo y rey (sin enroque). */
final class StepMoves implements PieceMoves {
    private final int[][] offsets;

    StepMoves(int[][] offsets) {
        this.offsets = offsets;
    }

    @Override
    public void collect(Position position, Square from, List<Move> moves) {
        var mover = position.sideToMove();
        for (int[] offset : offsets) {
            from.offset(offset[0], offset[1])
                    .filter(to -> !position.board().hasPieceOf(to, mover))
                    .ifPresent(to -> moves.add(Move.of(from, to)));
        }
    }
}
