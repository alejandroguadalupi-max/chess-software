package software.ulpgc.chess.backend.adapter.in.http.dto;

import java.util.List;

public record LegalMovesDto(String from, List<String> destinations) {
}
