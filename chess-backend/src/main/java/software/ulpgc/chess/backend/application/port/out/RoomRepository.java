package software.ulpgc.chess.backend.application.port.out;

import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {

    void save(Room room);

    Optional<Room> findByCode(RoomCode code);

    boolean exists(RoomCode code);

    List<Room> findAll();
}
