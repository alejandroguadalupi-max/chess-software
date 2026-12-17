package software.ulpgc.chess.backend.domain.room;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.backend.domain.exception.GameNotStartedException;
import software.ulpgc.chess.backend.domain.exception.InvalidInputException;
import software.ulpgc.chess.backend.domain.exception.NotAParticipantException;
import software.ulpgc.chess.backend.domain.exception.NotYourTurnException;
import software.ulpgc.chess.backend.domain.exception.RoomFullException;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Outcome;
import software.ulpgc.chess.backend.domain.model.Square;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomTest {
    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
    private final Room room = Room.open(RoomCode.of("abc123"), "Ana", Visibility.PUBLIC, NOW);

    @Test
    void the_creator_plays_white_and_waits_for_an_opponent() {
        assertEquals("ABC123", room.code().value());
        assertEquals(Color.WHITE, room.white().color());
        assertEquals(RoomStatus.WAITING_FOR_OPPONENT, room.status());
        assertThrows(GameNotStartedException.class, () -> room.play("Ana", Move.of("e2", "e4"), NOW));
    }

    @Test
    void the_second_user_joins_with_black_and_the_game_starts() {
        room.join("Luis");
        assertEquals(RoomStatus.IN_PROGRESS, room.status());
        assertEquals(Role.BLACK, room.roleOf("luis"));
        assertEquals(Role.SPECTATOR, room.roleOf("Marta"));
    }

    @Test
    void a_full_room_rejects_a_third_player_and_names_must_differ() {
        assertThrows(InvalidInputException.class, () -> room.join(" ana "));
        room.join("Luis");
        assertThrows(RoomFullException.class, () -> room.join("Marta"));
    }

    @Test
    void players_must_respect_turns_and_spectators_cannot_move() {
        room.join("Luis");
        assertThrows(NotYourTurnException.class, () -> room.play("Luis", Move.of("e7", "e5"), NOW));
        assertThrows(NotAParticipantException.class, () -> room.play("Marta", Move.of("e2", "e4"), NOW));
        room.play("Ana", Move.of("e2", "e4"), NOW);
        room.play("Luis", Move.of("e7", "e5"), NOW);
        assertEquals(2, room.game().moves().size());
    }

    @Test
    void legal_move_hints_are_empty_when_it_is_not_your_turn() {
        room.join("Luis");
        assertEquals(2, room.legalMovesFor("Ana", Square.parse("e2")).size());
        assertTrue(room.legalMovesFor("Luis", Square.parse("e7")).isEmpty());
    }

    @Test
    void resigning_finishes_the_room() {
        room.join("Luis");
        room.resign("Luis");
        assertEquals(RoomStatus.FINISHED, room.status());
        assertEquals(Color.WHITE, room.game().outcome().flatMap(Outcome::winnerColor).orElseThrow());
    }

    @Test
    void anyone_can_chat_but_messages_are_validated() {
        room.say("Marta", "  ¡Suerte a los dos!  ", NOW);
        assertEquals("¡Suerte a los dos!", room.chat().getFirst().text());
        assertThrows(InvalidInputException.class, () -> room.say("Marta", "   ", NOW));
    }

    @Test
    void a_snapshot_restores_an_identical_room() {
        room.join("Luis");
        room.play("Ana", Move.of("e2", "e4"), NOW);
        room.play("Luis", Move.of("e7", "e5"), NOW.plusSeconds(5));
        room.say("Ana", "Hola", NOW);
        room.resign("Luis");

        Room restored = Room.restore(room.toSnapshot());

        assertEquals(room.game().position(), restored.game().position());
        assertEquals(room.game().outcome(), restored.game().outcome());
        assertEquals(room.game().moves().get(1).playedAt(), restored.game().moves().get(1).playedAt());
        assertEquals(room.chat(), restored.chat());
        assertEquals(RoomStatus.FINISHED, restored.status());
    }

    @Test
    void an_incoherent_snapshot_is_detected_when_restoring() {
        RoomSnapshot corrupt = new RoomSnapshot(RoomCode.of("BAD1"), Visibility.PUBLIC, NOW, "Ana", "Luis",
                java.util.List.of(new RoomSnapshot.PlayedMove(Move.of("e2", "e5"), NOW)), null, java.util.List.of());
        assertThrows(IllegalStateException.class, () -> Room.restore(corrupt));
    }
}
