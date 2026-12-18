package software.ulpgc.chess.frontend.adapter.http;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.frontend.application.port.ServerException;
import software.ulpgc.chess.frontend.model.RoomView;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpChessServerTest {
    private static final String ROOM_JSON = """
            {"code":"ABC123","visibility":"PUBLIC","status":"IN_PROGRESS","createdAt":"2026-12-01T10:00:00Z",
             "whitePlayer":"Ana","blackPlayer":"Luis","turn":"BLACK","inCheck":false,"result":null,
             "fen":"x","board":"rnbqkbnrpppppppp....................P...........PPPP.PPPRNBQKBNR",
             "presence":{"whiteOnline":true,"blackOnline":false,"spectators":2},
             "moves":[{"number":1,"player":"Ana","color":"WHITE","from":"e2","to":"e4","notation":"e2-e4"}],
             "chat":[{"author":"Ana","text":"Hola","sentAt":"2026-12-01T10:00:00Z"}]}""";

    private final List<String> received = new ArrayList<>();
    private HttpServer stub;
    private HttpChessServer server;

    @BeforeEach
    void startStub() throws IOException {
        stub = HttpServer.create(new InetSocketAddress(0), 0);
        stub.createContext("/api/rooms/ABC123/moves", exchange -> {
            received.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            reply(exchange, 200, ROOM_JSON);
        });
        stub.createContext("/api/rooms/ABC123", exchange -> reply(exchange, 200, ROOM_JSON));
        stub.createContext("/api/rooms/NOPE", exchange -> reply(exchange, 404, "{\"status\":404,\"error\":\"No existe ninguna sala con el código NOPE.\"}"));
        stub.start();
        server = new HttpChessServer("http://localhost:" + stub.getAddress().getPort() + "/");
    }

    @AfterEach
    void stopStub() {
        stub.stop(0);
    }

    @Test
    void converts_the_json_contract_into_the_frontend_model() {
        RoomView room = server.getRoom("ABC123");
        assertEquals("Luis", room.blackPlayer());
        assertEquals('P', room.pieceAt("e4"));
        assertEquals(2, room.presence().spectators());
        assertEquals("e2-e4", room.lastMove().notation());
        assertEquals("Hola", room.chat().getFirst().text());
    }

    @Test
    void sends_moves_as_json() {
        server.move("ABC123", "Ana", "e2", "e4", null);
        assertEquals("{\"playerName\":\"Ana\",\"from\":\"e2\",\"to\":\"e4\"}", received.getFirst());
    }

    @Test
    void server_errors_keep_the_backend_message() {
        ServerException error = assertThrows(ServerException.class, () -> server.getRoom("NOPE"));
        assertEquals(404, error.status());
        assertTrue(error.getMessage().contains("NOPE"));
    }

    @Test
    void an_unreachable_backend_gives_a_helpful_message() {
        HttpChessServer offline = new HttpChessServer("http://localhost:1");
        ServerException error = assertThrows(ServerException.class, offline::listRooms);
        assertTrue(error.getMessage().contains("¿Está arrancado el backend?"));
    }

    private static void reply(com.sun.net.httpserver.HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
