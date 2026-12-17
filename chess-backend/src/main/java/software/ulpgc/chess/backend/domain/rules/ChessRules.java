package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.exception.IllegalMoveException;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.List;
import java.util.Optional;

/**
 * Fachada de las reglas: combina generación de movimientos, ejecución y detección de jaque.
 * No tiene estado, así que una única instancia estándar puede compartirse (ver {@link #standard()}).
 */
public final class ChessRules {
    private static final ChessRules STANDARD = create();

    private final MoveGenerator generator;
    private final MoveExecutor executor;
    private final AttackDetector attacks;

    public ChessRules(MoveGenerator generator, MoveExecutor executor, AttackDetector attacks) {
        this.generator = generator;
        this.executor = executor;
        this.attacks = attacks;
    }

    public static ChessRules standard() {
        return STANDARD;
    }

    private static ChessRules create() {
        AttackDetector attacks = new AttackDetector();
        return new ChessRules(MoveGenerator.standard(attacks), new MoveExecutor(), attacks);
    }

    public List<Move> legalMoves(Position position) {
        return keepLegal(position, generator.pseudoLegalMoves(position));
    }

    public List<Move> legalMovesFrom(Position position, Square from) {
        return keepLegal(position, generator.pseudoLegalMovesFrom(position, from));
    }

    public boolean isLegal(Position position, Move move) {
        return legalMovesFrom(position, move.from()).contains(move);
    }

    /** Aplica el movimiento si es legal; si no, explica el motivo con una excepción de dominio. */
    public Position play(Position position, Move move) {
        if (!isLegal(position, move)) {
            throw new IllegalMoveException("Movimiento ilegal: " + move.from() + " → " + move.to()
                    + (isInCheck(position) ? ". Tu rey está en jaque." : "."));
        }
        return executor.apply(position, move);
    }

    public boolean isInCheck(Position position) {
        return attacks.isInCheck(position.board(), position.sideToMove());
    }

    public Optional<Piece> capturedPiece(Position position, Move move) {
        return executor.capturedPiece(position, move);
    }

    /** Un movimiento pseudolegal es legal si, tras hacerlo, el rey propio no queda atacado. */
    private List<Move> keepLegal(Position position, List<Move> candidates) {
        return candidates.stream()
                .filter(move -> !attacks.isInCheck(executor.apply(position, move).board(), position.sideToMove()))
                .toList();
    }
}
