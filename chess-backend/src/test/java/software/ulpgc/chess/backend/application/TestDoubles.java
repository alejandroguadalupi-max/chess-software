package software.ulpgc.chess.backend.application;

import software.ulpgc.chess.backend.application.port.out.RoomCodeGenerator;
import software.ulpgc.chess.backend.application.port.out.RoomEvent;
import software.ulpgc.chess.backend.application.port.out.RoomEventPublisher;
import software.ulpgc.chess.backend.domain.room.RoomCode;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/** Dobles de prueba de los puertos de salida: sustituyen a los adaptadores reales sin tocar los casos de uso. */
final class TestDoubles {
    static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");

    private TestDoubles() {
    }

    static Clock fixedClock() {
        return Clock.fixed(NOW, ZoneOffset.UTC);
    }

    /** Devuelve los códigos indicados, en orden. */
    static RoomCodeGenerator codes(String... values) {
        Deque<String> queue = new ArrayDeque<>(Arrays.asList(values));
        return () -> RoomCode.of(queue.removeFirst());
    }

    /** Guarda los eventos publicados para poder comprobarlos. */
    static final class RecordingPublisher implements RoomEventPublisher {
        final List<RoomEvent> events = new ArrayList<>();

        @Override
        public void publish(RoomEvent event) {
            events.add(event);
        }

        List<RoomEvent.Type> types() {
            return events.stream().map(RoomEvent::type).toList();
        }
    }
}
