package software.ulpgc.chess.backend.domain.room;

import software.ulpgc.chess.backend.domain.exception.GameOverException;
import software.ulpgc.chess.backend.domain.exception.IllegalMoveException;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Outcome;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;
import software.ulpgc.chess.backend.domain.notation.LongAlgebraicNotation;
import software.ulpgc.chess.backend.domain.rules.ChessRules;
import software.ulpgc.chess.backend.domain.rules.OutcomeEvaluator;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Partida: posición actual, historial de jugadas y resultado. No sabe nada de salas ni de usuarios. */
public final class Game {
    private final ChessRules rules;
    private final OutcomeEvaluator outcomes;
    private final List<MoveRecord> moves = new ArrayList<>();
    private final Map<Position.Key, Integer> occurrences = new HashMap<>();
    private Position position = Position.initial();
    private Outcome outcome;

    public Game() {
        this(ChessRules.standard());
    }

    public Game(ChessRules rules) {
        this.rules = rules;
        this.outcomes = new OutcomeEvaluator(rules);
        occurrences.put(position.repetitionKey(), 1);
    }

    public MoveRecord play(String playerName, Move requested, Instant playedAt) {
        ensureNotOver();
        Piece piece = position.board().pieceAt(requested.from())
                .orElseThrow(() -> new IllegalMoveException("No hay ninguna pieza en " + requested.from() + "."));
        if (!piece.belongsTo(position.sideToMove())) {
            throw new IllegalMoveException("La pieza de " + requested.from() + " no es del bando que mueve.");
        }
        Move move = withDefaultPromotion(piece, requested);
        Optional<Piece> captured = rules.capturedPiece(position, move);
        Position next = rules.play(position, move);

        position = next;
        int repetitions = occurrences.merge(next.repetitionKey(), 1, Integer::sum);
        outcome = outcomes.evaluate(next, repetitions).orElse(null);
        boolean check = rules.isInCheck(next);
        boolean checkmate = outcome != null && outcome.reason() == Outcome.Reason.CHECKMATE;
        MoveRecord record = new MoveRecord(moves.size() + 1, playerName, move, piece, captured.orElse(null),
                LongAlgebraicNotation.of(piece, move, captured.isPresent(), check, checkmate), playedAt, next);
        moves.add(record);
        return record;
    }

    public void resign(Color loser) {
        ensureNotOver();
        outcome = Outcome.win(loser.opposite(), Outcome.Reason.RESIGNATION);
    }

    /** Destinos legales desde una casilla; vacío si la partida terminó. */
    public List<Move> legalMovesFrom(Square from) {
        return isOver() ? List.of() : rules.legalMovesFrom(position, from);
    }

    public Position position() {
        return position;
    }

    public Color sideToMove() {
        return position.sideToMove();
    }

    public boolean isInCheck() {
        return rules.isInCheck(position);
    }

    public List<MoveRecord> moves() {
        return Collections.unmodifiableList(moves);
    }

    public Optional<Outcome> outcome() {
        return Optional.ofNullable(outcome);
    }

    public boolean isOver() {
        return outcome != null;
    }

    private void ensureNotOver() {
        if (isOver()) throw new GameOverException();
    }

    /** Si un peón llega a la última fila sin indicar pieza, se promociona a dama (decisión documentada). */
    private Move withDefaultPromotion(Piece piece, Move move) {
        boolean reachesLastRank = piece.is(PieceType.PAWN) && move.to().rank() == piece.color().promotionRank();
        if (!reachesLastRank && move.promotion() != null) {
            throw new IllegalMoveException("Solo se indica promoción cuando un peón llega a la última fila.");
        }
        return reachesLastRank && move.promotion() == null ? move.withPromotion(PieceType.QUEEN) : move;
    }
}
