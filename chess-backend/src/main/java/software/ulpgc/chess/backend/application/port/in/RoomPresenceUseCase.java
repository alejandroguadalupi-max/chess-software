package software.ulpgc.chess.backend.application.port.in;

import software.ulpgc.chess.backend.domain.room.Room;

/**
 * Puerto de entrada: quién está conectado a una sala en este momento. Un adaptador de
 * comunicación (por ejemplo, el canal de eventos) avisa de cada conexión y desconexión.
 */
public interface RoomPresenceUseCase {

    void connected(String roomCode, String viewerName);

    void disconnected(String roomCode, String viewerName);

    Presence presenceIn(Room room);

    record Presence(boolean whiteOnline, boolean blackOnline, int spectators) {
    }
}
