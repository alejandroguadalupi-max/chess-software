package software.ulpgc.chess.backend.application.port.in;

import software.ulpgc.chess.backend.domain.room.Room;

/** Puerto de entrada: chat de sala, abierto a jugadores y espectadores. */
public interface RoomChatUseCase {

    Room sendMessage(String roomCode, String author, String text);
}
