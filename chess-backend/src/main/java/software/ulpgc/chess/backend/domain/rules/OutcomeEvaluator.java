package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.Board;
import software.ulpgc.chess.backend.domain.model.Outcome;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.Map;
import java.util.Optional;

/**
 * Decide si una posición termina la partida. Se aplican las reglas automáticas de FIDE
 * (75 movimientos y quíntuple repetición), que no requieren que un jugador reclame tablas.
 */
public final class OutcomeEvaluator {
    static final int SEVENTY_FIVE_MOVES_IN_PLIES = 150;
    static final int FIVEFOLD = 5;

    private final ChessRules rules;

    public OutcomeEvaluator(ChessRules rules) {
        this.rules = rules;
    }

    public Optional<Outcome> evaluate(Position position, int repetitions) {
        if (rules.legalMoves(position).isEmpty()) {
            return Optional.of(rules.isInCheck(position)
                    ? Outcome.win(position.sideToMove().opposite(), Outcome.Reason.CHECKMATE)
                    : Outcome.draw(Outcome.Reason.STALEMATE));
        }
        if (hasInsufficientMaterial(position.board())) return Optional.of(Outcome.draw(Outcome.Reason.INSUFFICIENT_MATERIAL));
        if (position.halfmoveClock() >= SEVENTY_FIVE_MOVES_IN_PLIES) return Optional.of(Outcome.draw(Outcome.Reason.SEVENTY_FIVE_MOVE_RULE));
        if (repetitions >= FIVEFOLD) return Optional.of(Outcome.draw(Outcome.Reason.FIVEFOLD_REPETITION));
        return Optional.empty();
    }

    /**
     * Rey contra rey, rey y una pieza menor contra rey, o solo alfiles que van todos por casillas
     * del mismo color: ningún bando puede dar mate.
     */
    boolean hasInsufficientMaterial(Board board) {
        int minorPieces = 0;
        boolean onlyBishops = true;
        Boolean bishopsOnLight = null;
        boolean bishopsOnBothColors = false;
        for (Map.Entry<Square, Piece> entry : board.pieces().entrySet()) {
            PieceType type = entry.getValue().type();
            if (type == PieceType.KING) continue;
            if (type == PieceType.PAWN || type == PieceType.ROOK || type == PieceType.QUEEN) return false;
            minorPieces++;
            if (type == PieceType.KNIGHT) {
                onlyBishops = false;
            } else {
                boolean light = entry.getKey().isLight();
                if (bishopsOnLight == null) bishopsOnLight = light;
                else if (bishopsOnLight != light) bishopsOnBothColors = true;
            }
        }
        return minorPieces <= 1 || (onlyBishops && !bishopsOnBothColors);
    }
}
