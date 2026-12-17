package software.ulpgc.chess.backend.application.port.out;

import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;

import java.util.List;
import java.util.Optional;

/** Puerto de salida de persistencia. La aplicación no sabe si detrás hay SQLite, memoria u otra cosa. */
public interface RoomRepository {

    void save(Room room);

    Optional<Room> findByCode(RoomCode code);

    boolean exists(RoomCode code);

    /** Todas las salas, de la más reciente a la más antigua. */
    List<Room> findAll();
}
