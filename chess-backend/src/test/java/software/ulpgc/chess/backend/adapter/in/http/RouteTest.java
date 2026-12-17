package software.ulpgc.chess.backend.adapter.in.http;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RouteTest {
    private final Route route = new Route("POST", "/api/rooms/{code}/moves", request -> ApiResponse.ok(null));

    @Test
    void extracts_path_parameters() {
        assertEquals(Map.of("code", "ABC123"), route.match("/api/rooms/ABC123/moves").orElseThrow());
        assertEquals(Map.of("code", "ABC123"), route.match("/api/rooms/ABC123/moves/").orElseThrow());
    }

    @Test
    void does_not_match_other_paths() {
        assertTrue(route.match("/api/rooms/ABC123").isEmpty());
        assertTrue(route.match("/api/rooms/ABC123/chat").isEmpty());
    }
}
