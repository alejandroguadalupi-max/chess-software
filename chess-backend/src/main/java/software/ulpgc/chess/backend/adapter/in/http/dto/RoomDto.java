package software.ulpgc.chess.backend.adapter.in.http.dto;

import java.util.List;

public record RoomDto(String code, String visibility, String status, String createdAt,
                      String whitePlayer, String blackPlayer, String turn, boolean inCheck,
                      ResultDto result, String fen, String board, PresenceDto presence,
                      List<MoveDto> moves, List<ChatMessageDto> chat) {

    public record ResultDto(String winner, String reason) {
    }

    public record PresenceDto(boolean whiteOnline, boolean blackOnline, int spectators) {
    }
}
