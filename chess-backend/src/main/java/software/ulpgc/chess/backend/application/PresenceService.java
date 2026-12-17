package software.ulpgc.chess.backend.application;

import software.ulpgc.chess.backend.application.port.in.RoomPresenceUseCase;
import software.ulpgc.chess.backend.application.port.out.RoomEvent;
import software.ulpgc.chess.backend.application.port.out.RoomEventPublisher;
import software.ulpgc.chess.backend.application.port.out.RoomRepository;
import software.ulpgc.chess.backend.domain.room.Role;
import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Presencia en tiempo real. Es un estado efímero (no se persiste): cuenta las conexiones abiertas
 * de cada usuario en cada sala, porque una misma persona puede tener varias ventanas abiertas.
 * Los métodos están sincronizados: el estado es pequeño y las operaciones son instantáneas.
 */
public final class PresenceService implements RoomPresenceUseCase {
    private static final String ANONYMOUS = "";

    private final RoomRepository rooms;
    private final RoomEventPublisher events;
    private final Map<RoomCode, Map<String, Integer>> connections = new HashMap<>();

    public PresenceService(RoomRepository rooms, RoomEventPublisher events) {
        this.rooms = Objects.requireNonNull(rooms);
        this.events = Objects.requireNonNull(events);
    }

    @Override
    public synchronized void connected(String roomCode, String viewerName) {
        RoomCode code = RoomCode.of(roomCode);
        RoomService.load(rooms, code);
        connections.computeIfAbsent(code, ignored -> new HashMap<>()).merge(key(viewerName), 1, Integer::sum);
        events.publish(new RoomEvent(code.value(), RoomEvent.Type.PRESENCE_CHANGED));
    }

    @Override
    public synchronized void disconnected(String roomCode, String viewerName) {
        RoomCode code = RoomCode.of(roomCode);
        connections.computeIfPresent(code, (ignored, viewers) -> {
            viewers.computeIfPresent(key(viewerName), (name, count) -> count > 1 ? count - 1 : null);
            return viewers.isEmpty() ? null : viewers;
        });
        events.publish(new RoomEvent(code.value(), RoomEvent.Type.PRESENCE_CHANGED));
    }

    @Override
    public synchronized Presence presenceIn(Room room) {
        Map<String, Integer> viewers = connections.getOrDefault(room.code(), Map.of());
        boolean white = false;
        boolean black = false;
        int spectators = 0;
        for (Map.Entry<String, Integer> viewer : viewers.entrySet()) {
            Role role = viewer.getKey().equals(ANONYMOUS) ? Role.SPECTATOR : room.roleOf(viewer.getKey());
            switch (role) {
                case WHITE -> white = true;
                case BLACK -> black = true;
                case SPECTATOR -> spectators += viewer.getValue();
            }
        }
        return new Presence(white, black, spectators);
    }

    private String key(String viewerName) {
        return viewerName == null || viewerName.isBlank() ? ANONYMOUS : viewerName.trim().toLowerCase(Locale.ROOT);
    }
}
