package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.List;
import java.util.Optional;

/** Piezas que se deslizan hasta encontrar un obstáculo: alfil, torre y dama. */
final class SlidingMoves implements PieceMoves {
    private final int[][] directions;

    SlidingMoves(int[][] directions) {
        this.directions = directions;
    }

    @Override
    public void collect(Position position, Square from, List<Move> moves) {
        var board = position.board();
        for (int[] direction : directions) {
            Optional<Square> current = from.offset(direction[0], direction[1]);
            while (current.isPresent()) {
                Square to = current.get();
                if (board.isEmpty(to)) {
                    moves.add(Move.of(from, to));
                } else {
                    if (!board.hasPieceOf(to, position.sideToMove())) moves.add(Move.of(from, to));
                    break;
                }
                current = to.offset(direction[0], direction[1]);
            }
        }
    }
}
