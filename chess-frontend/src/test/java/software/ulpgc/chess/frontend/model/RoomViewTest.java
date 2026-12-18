package software.ulpgc.chess.frontend.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomViewTest {
    private final RoomView room = new RoomView("ABC123", "PUBLIC", "IN_PROGRESS", null, "Ana", "Luis", "BLACK",
            false, null, "", RoomView.INITIAL_BOARD, new RoomView.Presence(false, false, 0), null, null);

    @Test
    void reads_pieces_from_the_board_text() {
        assertEquals('R', room.pieceAt("a1"));
        assertEquals('k', room.pieceAt("e8"));
        assertEquals('.', room.pieceAt("e4"));
    }

    @Test
    void knows_the_side_of_each_user_and_whose_turn_it_is() {
        assertEquals(Side.WHITE, room.sideOf("ANA"));
        assertEquals(Side.SPECTATOR, room.sideOf(null));
        assertTrue(room.isTurnOf(Side.BLACK));
        assertFalse(room.isTurnOf(Side.WHITE));
        assertEquals(List.of(), room.moves());
    }
}
