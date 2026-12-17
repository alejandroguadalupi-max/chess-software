package software.ulpgc.chess.backend.domain.notation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FenTest {

    @Test
    void initial_position_matches_the_standard_fen() {
        assertEquals(Fen.START, Fen.format(Position.initial()));
        assertEquals(Position.initial(), Fen.parse(Fen.START));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1",
            "rnbqkbnr/ppp1p1pp/8/3pPp2/8/8/PPPP1PPP/RNBQKBNR w KQkq f6 0 3",
            "8/8/8/8/8/8/6k1/4K3 b - - 42 80"
    })
    void parse_and_format_are_inverse(String fen) {
        assertEquals(fen, Fen.format(Fen.parse(fen)));
    }

    @Test
    void reads_every_field() {
        Position position = Fen.parse("rnbqkbnr/ppp1p1pp/8/3pPp2/8/8/PPPP1PPP/RNBQKBNR w Kq f6 3 7");
        assertEquals(Color.WHITE, position.sideToMove());
        assertEquals(Square.parse("f6"), position.enPassantTarget());
        assertEquals(true, position.castlingRights().whiteKingSide());
        assertEquals(false, position.castlingRights().whiteQueenSide());
        assertEquals(3, position.halfmoveClock());
        assertEquals(7, position.fullmoveNumber());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP w KQkq - 0 1",
            "rnbqkbnr/pppppppp/9/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQ1BNR w KQkq - 0 1",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR x KQkq - 0 1",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQxq - 0 1"
    })
    void rejects_malformed_fen(String fen) {
        assertThrows(RuntimeException.class, () -> Fen.parse(fen));
    }
}
