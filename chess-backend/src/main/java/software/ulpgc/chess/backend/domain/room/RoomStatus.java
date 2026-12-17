package software.ulpgc.chess.backend.domain.room;

/** Ciclo de vida de una sala: esperando rival → en juego → terminada. */
public enum RoomStatus {
    WAITING_FOR_OPPONENT,
    IN_PROGRESS,
    FINISHED
}
