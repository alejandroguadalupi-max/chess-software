package software.ulpgc.chess.backend.application.port.out;

import software.ulpgc.chess.backend.domain.room.RoomCode;

/** Fuente de códigos de sala. Se abstrae para que las pruebas usen códigos predecibles. */
@FunctionalInterface
public interface RoomCodeGenerator {

    RoomCode next();
}
