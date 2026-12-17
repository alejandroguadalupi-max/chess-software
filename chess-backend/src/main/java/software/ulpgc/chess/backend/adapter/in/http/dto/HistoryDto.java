package software.ulpgc.chess.backend.adapter.in.http.dto;

import java.util.List;

public record HistoryDto(String code, String status, RoomDto.ResultDto result, List<MoveDto> moves) {
}
