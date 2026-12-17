package software.ulpgc.chess.backend.domain.rules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Outcome;
import software.ulpgc.chess.backend.domain.notation.Fen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OutcomeEvaluatorTest {
    private final OutcomeEvaluator evaluator = new OutcomeEvaluator(ChessRules.standard());

    @Test
    void checkmate_gives_the_win_to_the_attacker() {
        var mate = Fen.parse("rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3");
        assertEquals(Outcome.win(Color.BLACK, Outcome.Reason.CHECKMATE), evaluator.evaluate(mate, 1).orElseThrow());
    }

    @Test
    void no_legal_moves_without_check_is_stalemate() {
        var stalemate = Fen.parse("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1");
        assertEquals(Outcome.draw(Outcome.Reason.STALEMATE), evaluator.evaluate(stalemate, 1).orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({
            "4k3/8/8/8/8/8/8/4K3 w - - 0 1, true",
            "4k3/8/8/8/8/8/8/4K1N1 w - - 0 1, true",
            "4k3/8/8/8/8/8/8/2B1KB2 w - - 0 1, false",
            "2b1k3/8/8/8/8/8/8/4KB2 w - - 0 1, true",
            "4k3/8/8/8/8/8/8/3NKN2 w - - 0 1, false",
            "4k3/8/8/8/8/8/4P3/4K3 w - - 0 1, false"
    })
    void detects_insufficient_material(String fen, boolean insufficient) {
        assertEquals(insufficient, evaluator.hasInsufficientMaterial(Fen.parse(fen).board()));
    }

    @Test
    void seventy_five_moves_without_captures_or_pawn_moves_is_a_draw() {
        var position = Fen.parse("4k3/8/8/8/8/8/4R3/4K3 w - - 150 90");
        assertEquals(Outcome.Reason.SEVENTY_FIVE_MOVE_RULE, evaluator.evaluate(position, 1).orElseThrow().reason());
    }

    @Test
    void fivefold_repetition_is_a_draw() {
        var position = Fen.parse("4k3/8/8/8/8/8/4R3/4K3 w - - 10 30");
        assertTrue(evaluator.evaluate(position, 4).isEmpty());
        assertEquals(Outcome.Reason.FIVEFOLD_REPETITION, evaluator.evaluate(position, 5).orElseThrow().reason());
    }
}
