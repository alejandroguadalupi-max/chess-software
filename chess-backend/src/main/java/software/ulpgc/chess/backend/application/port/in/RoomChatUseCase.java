package software.ulpgc.chess.backend.application.port.in;

import software.ulpgc.chess.backend.domain.room.Room;

public interface RoomChatUseCase {

    Room sendMessage(String roomCode, String author, String text);
}
