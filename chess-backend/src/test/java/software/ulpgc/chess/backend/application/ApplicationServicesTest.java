package software.ulpgc.chess.backend.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.backend.adapter.out.persistence.InMemoryRoomRepository;
import software.ulpgc.chess.backend.application.port.in.ManageRoomsUseCase.CreateRoomCommand;
import software.ulpgc.chess.backend.application.port.in.ManageRoomsUseCase.JoinRoomCommand;
import software.ulpgc.chess.backend.application.port.in.PlayGameUseCase.MoveCommand;
import software.ulpgc.chess.backend.application.port.in.RoomPresenceUseCase.Presence;
import software.ulpgc.chess.backend.application.port.out.RoomEvent;
import software.ulpgc.chess.backend.domain.exception.IllegalMoveException;
import software.ulpgc.chess.backend.domain.exception.InvalidInputException;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Casos de uso probados con el repositorio en memoria y dobles de prueba: ni SQLite ni HTTP
 * son necesarios para verificar la lógica de la aplicación.
 */
class ApplicationServicesTest {
    private InMemoryRoomRepository repository;
    private TestDoubles.RecordingPublisher events;
    private RoomService rooms;
    private GameService games;
    private ChatService chat;
    private PresenceService presence;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRoomRepository();
        events = new TestDoubles.RecordingPublisher();
        RoomLocks locks = new RoomLocks();
        rooms = new RoomService(repository, TestDoubles.codes("TAKEN1", "ROOM01", "ROOM02"), events, locks, TestDoubles.fixedClock());
        games = new GameService(repository, events, locks, TestDoubles.fixedClock());
        chat = new ChatService(repository, events, locks, TestDoubles.fixedClock());
        presence = new PresenceService(repository, events);
    }

    @Test
    void creating_a_room_skips_codes_already_in_use() {
        Room taken = rooms.createRoom(new CreateRoomCommand("Ana", false));
        Room next = rooms.createRoom(new CreateRoomCommand("Bea", false));
        assertEquals("TAKEN1", taken.code().value());
        assertEquals("ROOM01", next.code().value());
        assertEquals(TestDoubles.NOW, next.createdAt());
    }

    @Test
    void private_rooms_are_not_listed_but_can_be_joined_by_code() {
        rooms.createRoom(new CreateRoomCommand("Ana", false));
        Room hidden = rooms.createRoom(new CreateRoomCommand("Bea", true));
        assertEquals(List.of("TAKEN1"), rooms.listPublicRooms().stream().map(room -> room.code().value()).toList());

        Room joined = rooms.joinRoom(new JoinRoomCommand(hidden.code().value().toLowerCase(), "Luis"));
        assertEquals(RoomStatus.IN_PROGRESS, joined.status());
    }

    @Test
    void a_full_game_flow_is_persisted_and_announced() {
        String code = startGame();
        games.move(new MoveCommand(code, "Ana", "e2", "e4", null));
        Room afterBlack = games.move(new MoveCommand(code, "Luis", "e7", "e5", null));

        assertEquals(2, rooms.findRoom(code).game().moves().size());
        assertEquals(afterBlack.game().position(), rooms.findRoom(code).game().position());
        assertEquals(List.of(RoomEvent.Type.PLAYER_JOINED, RoomEvent.Type.MOVE_PLAYED, RoomEvent.Type.MOVE_PLAYED), events.types());
    }

    @Test
    void an_illegal_move_changes_nothing() {
        String code = startGame();
        assertThrows(IllegalMoveException.class, () -> games.move(new MoveCommand(code, "Ana", "e2", "e5", null)));
        assertThrows(InvalidInputException.class, () -> games.move(new MoveCommand(code, "Ana", "z9", "e5", null)));
        assertEquals(0, rooms.findRoom(code).game().moves().size());
    }

    @Test
    void unknown_rooms_are_reported() {
        assertThrows(RoomNotFoundException.class, () -> rooms.findRoom("NOPE99"));
        assertThrows(RoomNotFoundException.class, () -> games.move(new MoveCommand("NOPE99", "Ana", "e2", "e4", null)));
    }

    @Test
    void checkmate_and_resignation_publish_a_finished_event() {
        String code = startGame();
        for (String[] move : new String[][]{{"Ana", "f2", "f3"}, {"Luis", "e7", "e5"}, {"Ana", "g2", "g4"}, {"Luis", "d8", "h4"}}) {
            games.move(new MoveCommand(code, move[0], move[1], move[2], null));
        }
        assertEquals(RoomEvent.Type.GAME_FINISHED, events.events.getLast().type());
        assertEquals(RoomStatus.FINISHED, rooms.findRoom(code).status());

        String other = startGame();
        games.resign(other, "Ana");
        assertEquals(RoomStatus.FINISHED, rooms.findRoom(other).status());
    }

    @Test
    void legal_moves_help_the_player_whose_turn_it_is() {
        String code = startGame();
        List<Move> moves = games.legalMoves(code, "Ana", "g1");
        assertEquals(2, moves.size());
        assertEquals(List.of(), games.legalMoves(code, "Luis", "g8"));
    }

    @Test
    void chat_messages_are_stored_with_the_room() {
        String code = startGame();
        chat.sendMessage(code, "Marta", "¡Buena suerte!");
        assertEquals("¡Buena suerte!", rooms.findRoom(code).chat().getFirst().text());
        assertEquals(RoomEvent.Type.CHAT_MESSAGE, events.events.getLast().type());
    }

    @Test
    void presence_counts_players_and_spectators_by_connection() {
        String code = startGame();
        presence.connected(code, "Ana");
        presence.connected(code, "ana");
        presence.connected(code, null);
        presence.connected(code, "Marta");
        assertEquals(new Presence(true, false, 2), presence.presenceIn(rooms.findRoom(code)));

        presence.disconnected(code, "Ana");
        assertEquals(new Presence(true, false, 2), presence.presenceIn(rooms.findRoom(code)));
        presence.disconnected(code, "ANA");
        assertEquals(new Presence(false, false, 2), presence.presenceIn(rooms.findRoom(code)));
    }

    private String startGame() {
        String code = rooms.createRoom(new CreateRoomCommand("Ana", false)).code().value();
        rooms.joinRoom(new JoinRoomCommand(code, "Luis"));
        return code;
    }
}
