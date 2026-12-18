package software.ulpgc.chess.frontend.application;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.frontend.model.RoomView;
import software.ulpgc.chess.frontend.model.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {
    private static final String PROMOTION_BOARD = "....k...P...............................................K.......";

    private final FakeChessServer server = new FakeChessServer(
            FakeChessServer.room("IN_PROGRESS", "WHITE", RoomView.INITIAL_BOARD, "Ana", "Luis"));

    @Test
    void selecting_an_own_piece_asks_the_server_for_its_legal_moves() {
        server.legalMoves = Map.of("e2", List.of("e3", "e4"));
        GameSession session = new GameSession(server, server.room, "Ana");

        assertEquals(GameSession.ClickResult.SELECTED, session.click("e2"));
        assertEquals("e2", session.selected());
        assertEquals(List.of("e3", "e4"), session.targets());
    }

    @Test
    void clicking_a_legal_target_sends_the_move() {
        server.legalMoves = Map.of("e2", List.of("e3", "e4"));
        GameSession session = new GameSession(server, server.room, "Ana");
        session.click("e2");

        assertEquals(GameSession.ClickResult.MOVED, session.click("e4"));
        assertTrue(server.calls.contains("move Ana e2e4"));
        assertNull(session.selected());
    }

    @Test
    void clicking_elsewhere_cancels_the_selection() {
        server.legalMoves = Map.of("e2", List.of("e3", "e4"));
        GameSession session = new GameSession(server, server.room, "Ana");
        session.click("e2");
        assertEquals(GameSession.ClickResult.DESELECTED, session.click("h6"));
        assertTrue(session.targets().isEmpty());
    }

    @Test
    void the_opponents_pieces_and_spectators_cannot_select_anything() {
        GameSession white = new GameSession(server, server.room, "Ana");
        assertEquals(GameSession.ClickResult.IGNORED, white.click("e7"));

        GameSession black = new GameSession(server, server.room, "Luis");
        assertEquals(GameSession.ClickResult.IGNORED, black.click("e7"));

        GameSession spectator = new GameSession(server, server.room, "Marta");
        assertEquals(Side.SPECTATOR, spectator.side());
        assertEquals(GameSession.ClickResult.IGNORED, spectator.click("e2"));
        assertTrue(server.calls.stream().noneMatch(call -> call.startsWith("legalMoves")));
    }

    @Test
    void a_pawn_reaching_the_last_rank_needs_a_promotion_choice() {
        server.room = FakeChessServer.room("IN_PROGRESS", "WHITE", PROMOTION_BOARD, "Ana", "Luis");
        server.legalMoves = Map.of("a7", List.of("a8"));
        GameSession session = new GameSession(server, server.room, "Ana");
        session.click("a7");

        assertEquals(GameSession.ClickResult.NEEDS_PROMOTION, session.click("a8"));
        session.promote("N");
        assertTrue(server.calls.contains("move Ana a7a8N"));
    }

    @Test
    void live_updates_refresh_the_room_and_notify_the_view() {
        GameSession session = new GameSession(server, server.room, "Ana");
        List<RoomView> updates = new ArrayList<>();
        List<Boolean> connection = new ArrayList<>();
        session.addListener(new GameSession.Listener() {
            @Override
            public void roomUpdated(RoomView room) {
                updates.add(room);
            }

            @Override
            public void connectionChanged(boolean connected) {
                connection.add(connected);
            }
        });
        session.startLiveUpdates();

        server.subscribedListener.connectionChanged(true);
        server.subscribedListener.roomChanged();
        session.close();

        assertEquals(1, updates.size());
        assertEquals(List.of(true), connection);
        assertTrue(server.subscriptionClosed);
    }

    @Test
    void spectators_chat_with_a_default_name() {
        GameSession spectator = new GameSession(server, server.room, null);
        spectator.say("  Hola  ");
        spectator.say("   ");
        assertEquals(List.of("chat Espectador: Hola"), server.calls);
    }
}
