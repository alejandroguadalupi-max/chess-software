package software.ulpgc.chess.backend.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.backend.domain.exception.IllegalMoveException;
import software.ulpgc.chess.backend.domain.model.CastlingRights;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;
import software.ulpgc.chess.backend.domain.notation.Fen;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChessRulesTest {
    private final ChessRules rules = ChessRules.standard();

    @Test
    void a_knight_jumps_over_pieces() {
        List<Move> moves = rules.legalMovesFrom(Position.initial(), Square.parse("g1"));
        assertEquals(List.of("g1h3", "g1f3"), moves.stream().map(Move::uci).sorted(java.util.Comparator.reverseOrder()).toList());
    }

    @Test
    void a_blocked_rook_has_no_moves() {
        assertTrue(rules.legalMovesFrom(Position.initial(), Square.parse("a1")).isEmpty());
    }

    @Test
    void a_pinned_piece_cannot_leave_the_line_of_its_king() {
        Position pinned = Fen.parse("4r1k1/8/8/8/8/8/4N3/4K3 w - - 0 1");
        assertTrue(rules.legalMovesFrom(pinned, Square.parse("e2")).isEmpty());
        assertThrows(IllegalMoveException.class, () -> rules.play(pinned, Move.of("e2", "c3")));
    }

    @Test
    void when_in_check_only_moves_that_resolve_it_are_legal() {
        Position check = Fen.parse("4k3/8/8/8/8/8/3P4/r3K3 w - - 0 1");
        assertTrue(rules.isInCheck(check));
        assertEquals(List.of("e1e2", "e1f2"), rules.legalMoves(check).stream().map(Move::uci).sorted().toList());
    }

    @Test
    void castling_moves_both_king_and_rook_and_removes_rights() {
        Position before = Fen.parse("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        Position after = rules.play(before, Move.of("e1", "g1"));
        assertEquals(Piece.of(Color.WHITE, PieceType.KING), after.board().pieceAt(Square.parse("g1")).orElseThrow());
        assertEquals(Piece.of(Color.WHITE, PieceType.ROOK), after.board().pieceAt(Square.parse("f1")).orElseThrow());
        assertTrue(after.board().isEmpty(Square.parse("h1")));
        assertEquals(new CastlingRights(false, false, true, true), after.castlingRights());
    }

    @Test
    void cannot_castle_through_an_attacked_square_or_out_of_check() {
        Position throughAttack = Fen.parse("4kr2/8/8/8/8/8/8/4K2R w K - 0 1");
        assertFalse(rules.isLegal(throughAttack, Move.of("e1", "g1")));
        Position inCheck = Fen.parse("4k3/8/8/8/8/8/8/r3K2R w K - 0 1");
        assertFalse(rules.isLegal(inCheck, Move.of("e1", "g1")));
    }

    @Test
    void moving_or_losing_a_rook_removes_that_castling_right() {
        Position start = Fen.parse("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        Position rookMoved = rules.play(start, Move.of("h1", "h7"));
        assertFalse(rookMoved.castlingRights().whiteKingSide());
        Position rookCaptured = rules.play(rookMoved, Move.of("a8", "a1"));
        assertFalse(rookCaptured.castlingRights().whiteQueenSide());
        assertFalse(rookCaptured.castlingRights().blackQueenSide());
    }

    @Test
    void en_passant_captures_the_pawn_beside_and_is_only_available_immediately() {
        Position before = Fen.parse("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");
        assertEquals(Piece.of(Color.BLACK, PieceType.PAWN), rules.capturedPiece(before, Move.of("e5", "d6")).orElseThrow());
        Position after = rules.play(before, Move.of("e5", "d6"));
        assertTrue(after.board().isEmpty(Square.parse("d5")));

        Position later = Fen.parse("4k3/8/8/3pP3/8/8/8/4K3 w - - 0 1");
        assertFalse(rules.isLegal(later, Move.of("e5", "d6")));
    }

    @Test
    void a_double_pawn_step_sets_the_en_passant_square() {
        Position after = rules.play(Position.initial(), Move.of("e2", "e4"));
        assertEquals(Square.parse("e3"), after.enPassantTarget());
        assertEquals(Color.BLACK, after.sideToMove());
    }

    @Test
    void a_pawn_on_the_last_rank_can_promote_to_any_piece_but_king_or_pawn() {
        Position before = Fen.parse("4k3/P7/8/8/8/8/8/4K3 w - - 0 1");
        assertEquals(4, rules.legalMovesFrom(before, Square.parse("a7")).size());
        Position after = rules.play(before, new Move(Square.parse("a7"), Square.parse("a8"), PieceType.KNIGHT));
        assertEquals(Piece.of(Color.WHITE, PieceType.KNIGHT), after.board().pieceAt(Square.parse("a8")).orElseThrow());
    }

    @Test
    void counters_follow_the_fifty_move_rule_definition() {
        Position afterKnight = rules.play(Position.initial(), Move.of("g1", "f3"));
        assertEquals(1, afterKnight.halfmoveClock());
        Position afterPawn = rules.play(afterKnight, Move.of("e7", "e5"));
        assertEquals(0, afterPawn.halfmoveClock());
        assertEquals(2, afterPawn.fullmoveNumber());
    }
}
