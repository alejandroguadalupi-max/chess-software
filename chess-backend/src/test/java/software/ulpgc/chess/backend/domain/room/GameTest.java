package software.ulpgc.chess.backend.domain.room;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.backend.domain.exception.GameOverException;
import software.ulpgc.chess.backend.domain.exception.IllegalMoveException;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Outcome;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.notation.Fen;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {
    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
    private final Game game = new Game();

    @Test
    void records_each_move_with_notation_and_resulting_position() {
        MoveRecord first = game.play("Ana", Move.of("e2", "e4"), NOW);
        assertEquals(1, first.number());
        assertEquals("e2-e4", first.notation());
        assertEquals(Color.WHITE, first.color());
        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1", Fen.format(first.positionAfter()));
        assertEquals(1, game.moves().size());
    }

    @Test
    void fools_mate_ends_the_game_with_a_black_win() {
        game.play("Ana", Move.of("f2", "f3"), NOW);
        game.play("Luis", Move.of("e7", "e5"), NOW);
        game.play("Ana", Move.of("g2", "g4"), NOW);
        MoveRecord mate = game.play("Luis", Move.of("d8", "h4"), NOW);

        assertEquals("Qd8-h4#", mate.notation());
        assertTrue(game.isOver());
        assertEquals(Outcome.win(Color.BLACK, Outcome.Reason.CHECKMATE), game.outcome().orElseThrow());
        assertThrows(GameOverException.class, () -> game.play("Ana", Move.of("a2", "a3"), NOW));
    }

    @Test
    void rejects_illegal_moves_and_moving_the_opponents_pieces() {
        assertThrows(IllegalMoveException.class, () -> game.play("Ana", Move.of("e2", "e5"), NOW));
        assertThrows(IllegalMoveException.class, () -> game.play("Ana", Move.of("e7", "e5"), NOW));
        assertThrows(IllegalMoveException.class, () -> game.play("Ana", Move.of("e3", "e4"), NOW));
        assertTrue(game.moves().isEmpty());
    }

    @Test
    void a_promotion_without_piece_becomes_a_queen() {
        play("a2a4", "h7h5", "a4a5", "h5h4", "a5a6", "h4h3", "a6b7", "h3g2");
        MoveRecord promotion = game.play("Ana", Move.of("b7", "a8"), NOW);
        assertEquals(PieceType.QUEEN, promotion.move().promotion());
        assertEquals("b7xa8=Q", promotion.notation());
    }

    @Test
    void promotion_is_only_accepted_on_the_last_rank() {
        Move withPromotion = Move.parse("e2", "e4", "Q");
        assertThrows(IllegalMoveException.class, () -> game.play("Ana", withPromotion, NOW));
    }

    @Test
    void repeating_a_position_five_times_is_a_draw() {
        for (int cycle = 0; cycle < 4; cycle++) play("g1f3", "g8f6", "f3g1", "f6g8");
        assertEquals(Outcome.draw(Outcome.Reason.FIVEFOLD_REPETITION), game.outcome().orElseThrow());
    }

    @Test
    void resigning_gives_the_win_to_the_opponent() {
        game.resign(Color.WHITE);
        assertEquals(Outcome.win(Color.BLACK, Outcome.Reason.RESIGNATION), game.outcome().orElseThrow());
        assertTrue(game.legalMovesFrom(software.ulpgc.chess.backend.domain.model.Square.parse("e2")).isEmpty());
    }

    @Test
    void a_new_game_is_not_over() {
        assertFalse(game.isOver());
        assertFalse(game.isInCheck());
    }

    private void play(String... uciMoves) {
        for (String uci : uciMoves) {
            String player = game.sideToMove() == Color.WHITE ? "Ana" : "Luis";
            game.play(player, Move.of(uci.substring(0, 2), uci.substring(2, 4)), NOW);
        }
    }
}
