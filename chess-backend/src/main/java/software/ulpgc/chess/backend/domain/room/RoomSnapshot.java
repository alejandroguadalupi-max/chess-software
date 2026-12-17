package software.ulpgc.chess.backend.domain.room;

import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;

import java.time.Instant;
import java.util.List;

/**
 * Datos mínimos para reconstruir una sala: participantes, jugadas en orden, abandono y chat.
 * La posición no se guarda como fuente de verdad: se recalcula reproduciendo las jugadas,
 * así que un registro manipulado o incoherente se detecta al cargarlo.
 */
public record RoomSnapshot(RoomCode code, Visibility visibility, Instant createdAt,
                           String whitePlayer, String blackPlayer,
                           List<PlayedMove> moves, Color resignedBy, List<ChatMessage> chat) {

    public RoomSnapshot {
        moves = List.copyOf(moves);
        chat = List.copyOf(chat);
    }

    public record PlayedMove(Move move, Instant playedAt) {
    }
}
