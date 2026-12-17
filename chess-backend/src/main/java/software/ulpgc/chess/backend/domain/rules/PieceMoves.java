package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.List;

/**
 * Estrategia de movimiento de un tipo de pieza (patrón Strategy). Genera movimientos
 * pseudolegales: respeta cómo se mueve la pieza, pero no comprueba si deja al rey en jaque.
 */
@FunctionalInterface
public interface PieceMoves {
    void collect(Position position, Square from, List<Move> moves);
}
