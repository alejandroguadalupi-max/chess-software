package software.ulpgc.chess.backend.domain.room;

import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;

import java.time.Instant;
import java.util.List;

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
