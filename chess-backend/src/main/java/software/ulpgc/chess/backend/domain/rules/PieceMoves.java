package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.List;

@FunctionalInterface
public interface PieceMoves {
    void collect(Position position, Square from, List<Move> moves);
}
