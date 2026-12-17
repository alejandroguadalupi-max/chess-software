package software.ulpgc.chess.backend.adapter.in.http.dto;

public record RoomSummaryDto(String code, String whitePlayer, String blackPlayer, String status,
                             int moveCount, String createdAt) {
}
