package software.ulpgc.chess.backend.application.port.in;

import software.ulpgc.chess.backend.domain.room.Room;

import java.util.List;

/** Puerto de entrada: crear salas, unirse a ellas y consultarlas. */
public interface ManageRoomsUseCase {

    Room createRoom(CreateRoomCommand command);

    Room joinRoom(JoinRoomCommand command);

    Room findRoom(String roomCode);

    /** Salas públicas, de la más reciente a la más antigua. Las privadas no se listan. */
    List<Room> listPublicRooms();

    record CreateRoomCommand(String playerName, boolean privateRoom) {
    }

    record JoinRoomCommand(String roomCode, String playerName) {
    }
}
