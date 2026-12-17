package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Reparte la generación de movimientos entre las estrategias de cada tipo de pieza.
 * Añadir una variante (otra pieza u otra regla) no obliga a modificar esta clase (OCP).
 */
public final class MoveGenerator {
    private final Map<PieceType, List<PieceMoves>> strategies;

    public MoveGenerator(Map<PieceType, List<PieceMoves>> strategies) {
        this.strategies = Map.copyOf(strategies);
    }

    public static MoveGenerator standard(AttackDetector attacks) {
        Map<PieceType, List<PieceMoves>> strategies = new EnumMap<>(PieceType.class);
        strategies.put(PieceType.PAWN, List.of(new PawnMoves()));
        strategies.put(PieceType.KNIGHT, List.of(new StepMoves(Directions.KNIGHT_JUMPS)));
        strategies.put(PieceType.BISHOP, List.of(new SlidingMoves(Directions.DIAGONALS)));
        strategies.put(PieceType.ROOK, List.of(new SlidingMoves(Directions.ORTHOGONALS)));
        strategies.put(PieceType.QUEEN, List.of(new SlidingMoves(Directions.ALL_LINES)));
        strategies.put(PieceType.KING, List.of(new StepMoves(Directions.KING_STEPS), new CastlingMoves(attacks)));
        return new MoveGenerator(strategies);
    }

    public List<Move> pseudoLegalMoves(Position position) {
        List<Move> moves = new ArrayList<>();
        for (Square from : position.board().squaresOf(position.sideToMove())) {
            collectFrom(position, from, moves);
        }
        return moves;
    }

    public List<Move> pseudoLegalMovesFrom(Position position, Square from) {
        List<Move> moves = new ArrayList<>();
        if (position.board().hasPieceOf(from, position.sideToMove())) collectFrom(position, from, moves);
        return moves;
    }

    private void collectFrom(Position position, Square from, List<Move> moves) {
        PieceType type = position.board().pieceAt(from).orElseThrow().type();
        strategies.getOrDefault(type, List.of()).forEach(strategy -> strategy.collect(position, from, moves));
    }
}
