package software.ulpgc.chess.backend.adapter.out.persistence;

import software.ulpgc.chess.backend.application.port.out.RoomRepository;
import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;
import software.ulpgc.chess.backend.domain.room.RoomSnapshot;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador de persistencia en memoria. Guarda copias (instantáneas), no las salas vivas, para
 * comportarse como una base de datos real: lo que no se guarda con save() no queda registrado.
 * Se usa en las pruebas y para arrancar el backend sin disco (CHESS_STORAGE=memory).
 */
public final class InMemoryRoomRepository implements RoomRepository {
    private final Map<RoomCode, RoomSnapshot> snapshots = new ConcurrentHashMap<>();

    @Override
    public void save(Room room) {
        snapshots.put(room.code(), room.toSnapshot());
    }

    @Override
    public Optional<Room> findByCode(RoomCode code) {
        return Optional.ofNullable(snapshots.get(code)).map(Room::restore);
    }

    @Override
    public boolean exists(RoomCode code) {
        return snapshots.containsKey(code);
    }

    @Override
    public List<Room> findAll() {
        return snapshots.values().stream()
                .sorted(Comparator.comparing(RoomSnapshot::createdAt).reversed())
                .map(Room::restore)
                .toList();
    }
}
