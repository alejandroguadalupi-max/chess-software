package software.ulpgc.chess.backend.application.port.out;

import software.ulpgc.chess.backend.domain.room.RoomCode;

@FunctionalInterface
public interface RoomCodeGenerator {

    RoomCode next();
}
