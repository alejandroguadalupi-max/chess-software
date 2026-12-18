package software.ulpgc.chess.frontend.application;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.frontend.application.port.ServerException;
import software.ulpgc.chess.frontend.model.RoomView;
import software.ulpgc.chess.frontend.model.Side;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LobbyServiceTest {

    @Test
    void entering_a_waiting_room_joins_it_as_the_second_player() {
        FakeChessServer server = new FakeChessServer(FakeChessServer.room("WAITING_FOR_OPPONENT", "WHITE", RoomView.INITIAL_BOARD, "Ana", null));
        new LobbyService(server).enter(" abc123 ", "Luis");
        assertEquals(List.of("getRoom ABC123", "joinRoom ABC123 Luis"), server.calls);
    }

    @Test
    void entering_a_room_where_you_already_play_does_not_join_again() {
        FakeChessServer server = new FakeChessServer(FakeChessServer.room("IN_PROGRESS", "WHITE", RoomView.INITIAL_BOARD, "Ana", "Luis"));
        GameSession session = new LobbyService(server).enter("ABC123", "luis");
        assertEquals(Side.BLACK, session.side());
        assertEquals(List.of("getRoom ABC123"), server.calls);
    }

    @Test
    void entering_a_full_room_opens_it_as_a_spectator() {
        FakeChessServer server = new FakeChessServer(FakeChessServer.room("IN_PROGRESS", "WHITE", RoomView.INITIAL_BOARD, "Ana", "Luis"));
        assertEquals(Side.SPECTATOR, new LobbyService(server).enter("ABC123", "Marta").side());
    }

    @Test
    void a_name_and_a_code_are_required_before_calling_the_server() {
        FakeChessServer server = new FakeChessServer(null);
        LobbyService lobby = new LobbyService(server);
        assertThrows(ServerException.class, () -> lobby.create("  ", false));
        assertThrows(ServerException.class, () -> lobby.join("", "Ana"));
        assertEquals(List.of(), server.calls);
    }
}
