package software.ulpgc.chess.backend.domain.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.backend.domain.exception.InvalidInputException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SquareTest {

    @Test
    void parses_algebraic_notation_ignoring_case_and_spaces() {
        Square e4 = Square.parse(" E4 ");
        assertEquals(4, e4.file());
        assertEquals(3, e4.rank());
        assertEquals("e4", e4.name());
    }

    @Test
    void reuses_the_same_instance_for_each_square() {
        assertSame(Square.parse("a1"), Square.at(0, 0));
        assertEquals(64, Square.all().size());
    }

    @Test
    void rejects_squares_outside_the_board_with_a_clear_message() {
        InvalidInputException error = assertThrows(InvalidInputException.class, () -> Square.parse("i9"));
        assertTrue(error.getMessage().contains("i9"));
        assertThrows(InvalidInputException.class, () -> Square.parse(null));
    }

    @Test
    void offset_is_empty_when_leaving_the_board() {
        assertTrue(Square.parse("h8").offset(1, 0).isEmpty());
        assertEquals(Square.parse("g6"), Square.parse("h8").offset(-1, -2).orElseThrow());
    }

    @Test
    void knows_the_colour_of_the_square() {
        assertFalse(Square.parse("a1").isLight());
        assertTrue(Square.parse("h1").isLight());
    }
}
