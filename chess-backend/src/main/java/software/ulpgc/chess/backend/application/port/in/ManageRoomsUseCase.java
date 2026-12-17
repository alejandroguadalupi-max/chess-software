package software.ulpgc.chess.backend.application.port.in;

import software.ulpgc.chess.backend.domain.room.Room;

import java.util.List;

public interface ManageRoomsUseCase {

    Room createRoom(CreateRoomCommand command);

    Room joinRoom(JoinRoomCommand command);

    Room findRoom(String roomCode);

    List<Room> listPublicRooms();

    record CreateRoomCommand(String playerName, boolean privateRoom) {
    }

    record JoinRoomCommand(String roomCode, String playerName) {
    }
}
