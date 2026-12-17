package software.ulpgc.chess.backend.application.port.out;

import java.util.Objects;

/** Aviso de que algo cambió en una sala. Lleva lo justo: qué sala y qué ocurrió. */
public record RoomEvent(String roomCode, Type type) {

    public enum Type {
        PLAYER_JOINED,
        MOVE_PLAYED,
        GAME_FINISHED,
        CHAT_MESSAGE,
        PRESENCE_CHANGED
    }

    public RoomEvent {
        Objects.requireNonNull(roomCode, "roomCode");
        Objects.requireNonNull(type, "type");
    }
}
