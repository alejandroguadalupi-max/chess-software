package software.ulpgc.chess.backend.adapter.out.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.backend.application.port.out.RoomRepository;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Outcome;
import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;
import software.ulpgc.chess.backend.domain.room.RoomStatus;
import software.ulpgc.chess.backend.domain.room.Visibility;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contrato que debe cumplir cualquier adaptador de RoomRepository. Las dos implementaciones ejecutan
 * exactamente las mismas pruebas: son intercambiables (principio de sustitución de Liskov).
 */
abstract class RoomRepositoryContract {
    static final Instant T0 = Instant.parse("2026-12-01T10:00:00Z");

    abstract RoomRepository repository();

    @Test
    void unknown_codes_are_not_found() {
        assertTrue(repository().findByCode(RoomCode.of("NONE00")).isEmpty());
        assertFalse(repository().exists(RoomCode.of("NONE00")));
    }

    @Test
    void stores_players_moves_result_and_chat() {
        Room room = Room.open(RoomCode.of("GAME01"), "Ana", Visibility.PRIVATE, T0);
        room.join("Luis");
        room.play("Ana", Move.of("e2", "e4"), T0.plusSeconds(10));
        room.play("Luis", Move.of("e7", "e5"), T0.plusSeconds(20));
        room.say("Ana", "¡Hola!", T0.plusSeconds(30));
        repository().save(room);
        room.play("Ana", Move.of("g1", "f3"), T0.plusSeconds(40));
        room.resign("Luis");
        repository().save(room);

        Room loaded = repository().findByCode(RoomCode.of("game01")).orElseThrow();

        assertEquals(Visibility.PRIVATE, loaded.visibility());
        assertEquals("Luis", loaded.black().orElseThrow().name());
        assertEquals(List.of("e2-e4", "e7-e5", "Ng1-f3"), loaded.game().moves().stream().map(m -> m.notation()).toList());
        assertEquals(T0.plusSeconds(20), loaded.game().moves().get(1).playedAt());
        assertEquals(room.game().position(), loaded.game().position());
        assertEquals(Outcome.Reason.RESIGNATION, loaded.game().outcome().orElseThrow().reason());
        assertEquals(RoomStatus.FINISHED, loaded.status());
        assertEquals("¡Hola!", loaded.chat().getFirst().text());
    }

    @Test
    void lists_rooms_from_newest_to_oldest() {
        repository().save(Room.open(RoomCode.of("OLD001"), "Ana", Visibility.PUBLIC, T0));
        repository().save(Room.open(RoomCode.of("NEW001"), "Bea", Visibility.PUBLIC, T0.plusSeconds(60)));
        assertEquals(List.of("NEW001", "OLD001"), repository().findAll().stream().map(r -> r.code().value()).toList());
        assertTrue(repository().exists(RoomCode.of("OLD001")));
    }

    @Test
    void changes_are_only_visible_after_saving() {
        Room room = Room.open(RoomCode.of("SAVE01"), "Ana", Visibility.PUBLIC, T0);
        repository().save(room);
        room.join("Luis");
        assertTrue(repository().findByCode(room.code()).orElseThrow().black().isEmpty());
    }
}
