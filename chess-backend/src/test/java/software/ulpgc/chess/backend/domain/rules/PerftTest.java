package software.ulpgc.chess.backend.domain.rules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.notation.Fen;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * "Perft" cuenta todas las partidas posibles hasta una profundidad y compara con valores de referencia
 * publicados (Chess Programming Wiki). Si una sola regla falla (enroque, al paso, promoción, clavadas...),
 * el recuento no coincide. Es la red de seguridad que permitió refactorizar el generador sin miedo.
 */
class PerftTest {
    private final ChessRules rules = ChessRules.standard();
    private final MoveExecutor executor = new MoveExecutor();

    @Test
    void initial_position() {
        Position initial = Position.initial();
        assertEquals(20, perft(initial, 1));
        assertEquals(400, perft(initial, 2));
        assertEquals(8_902, perft(initial, 3));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = ';', value = {
            "Kiwipete (enroques y clavadas); r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1; 48; 2039",
            "Al paso y jaques descubiertos; 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1; 14; 191",
            "Promociones con captura; r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1; 6; 264",
            "Promoción a pieza menor; rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8; 44; 1486",
            "Posición simétrica; r4rk1/1pp1qppp/p1np1n2/2b1p1B1/2B1P1b1/P1NP1N2/1PP1QPPP/R4RK1 w - - 0 10; 46; 2079"
    })
    void reference_positions(String name, String fen, long depthOne, long depthTwo) {
        Position position = Fen.parse(fen);
        assertEquals(depthOne, perft(position, 1), name + " profundidad 1");
        assertEquals(depthTwo, perft(position, 2), name + " profundidad 2");
    }

    @Test
    void en_passant_and_discovered_checks_at_depth_three() {
        assertEquals(2_812, perft(Fen.parse("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1"), 3));
    }

    private long perft(Position position, int depth) {
        if (depth == 0) return 1;
        long nodes = 0;
        for (Move move : rules.legalMoves(position)) {
            nodes += perft(executor.apply(position, move), depth - 1);
        }
        return nodes;
    }
}
