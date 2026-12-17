package software.ulpgc.chess.backend.adapter.in.http;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.backend.BackendConfig;
import software.ulpgc.chess.backend.ChessBackend;

import java.net.http.HttpResponse;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpApiIntegrationTest {
    private ChessBackend backend;
    private ApiClient api;

    @BeforeEach
    void start() throws Exception {
        backend = ChessBackend.start(BackendConfig.inMemory(0));
        api = new ApiClient(backend.port());
    }

    @AfterEach
    void stop() {
        backend.stop();
    }

    @Test
    void health_check_answers_ok() throws Exception {
        ApiClient.Response response = api.get("/api/health");
        assertEquals(200, response.status());
        assertEquals("ok", response.text("status"));
    }

    @Test
    void two_users_play_in_the_same_room_and_the_history_is_recorded() throws Exception {
        ApiClient.Response created = api.post("/api/rooms", "{\"playerName\":\"Ana\"}");
        assertEquals(201, created.status());
        assertEquals("WAITING_FOR_OPPONENT", created.text("status"));
        String code = created.text("code");

        ApiClient.Response joined = api.post("/api/rooms/" + code + "/join", "{\"playerName\":\"Luis\"}");
        assertEquals("IN_PROGRESS", joined.text("status"));
        assertEquals("Luis", joined.text("blackPlayer"));

        api.post("/api/rooms/" + code + "/moves", "{\"playerName\":\"Ana\",\"from\":\"e2\",\"to\":\"e4\"}");
        ApiClient.Response afterBlack = api.post("/api/rooms/" + code + "/moves", "{\"playerName\":\"Luis\",\"from\":\"e7\",\"to\":\"e5\"}");
        assertEquals("WHITE", afterBlack.text("turn"));
        assertEquals("rnbqkbnrpppp.ppp............p.......P...........PPPP.PPPRNBQKBNR", afterBlack.text("board"));

        ApiClient.Response history = api.get("/api/rooms/" + code + "/moves");
        assertEquals(200, history.status());
        assertEquals(2, history.object().getAsJsonArray("moves").size());
        assertEquals("e7-e5", history.object().getAsJsonArray("moves").get(1).getAsJsonObject().get("notation").getAsString());
    }

    @Test
    void invalid_requests_get_a_clear_status_and_message() throws Exception {
        String code = startGame();

        ApiClient.Response illegal = api.post("/api/rooms/" + code + "/moves", "{\"playerName\":\"Ana\",\"from\":\"e2\",\"to\":\"e5\"}");
        assertEquals(422, illegal.status());
        assertTrue(illegal.text("error").contains("Movimiento ilegal"));

        assertEquals(409, api.post("/api/rooms/" + code + "/moves", "{\"playerName\":\"Luis\",\"from\":\"e7\",\"to\":\"e5\"}").status());
        assertEquals(403, api.post("/api/rooms/" + code + "/moves", "{\"playerName\":\"Marta\",\"from\":\"e2\",\"to\":\"e4\"}").status());
        assertEquals(400, api.post("/api/rooms/" + code + "/moves", "{\"playerName\":\"Ana\",\"from\":\"e2\"}").status());
        assertEquals(400, api.post("/api/rooms/" + code + "/moves", "{esto no es json").status());
        assertEquals(409, api.post("/api/rooms/" + code + "/join", "{\"playerName\":\"Marta\"}").status());
        assertEquals(404, api.get("/api/rooms/ZZZZ99").status());
        assertEquals(404, api.get("/api/nada").status());
        assertEquals(405, api.post("/api/health", "{}").status());
    }

    @Test
    void private_rooms_are_hidden_from_the_list() throws Exception {
        api.post("/api/rooms", "{\"playerName\":\"Ana\"}");
        api.post("/api/rooms", "{\"playerName\":\"Bea\",\"privateRoom\":true}");
        ApiClient.Response list = api.get("/api/rooms");
        assertEquals(1, list.json().getAsJsonArray().size());
        assertEquals("Ana", list.json().getAsJsonArray().get(0).getAsJsonObject().get("whitePlayer").getAsString());
    }

    @Test
    void legal_moves_chat_and_resignation() throws Exception {
        String code = startGame();
        ApiClient.Response legal = api.get("/api/rooms/" + code + "/legal-moves?player=Ana&from=b1");
        assertEquals(2, legal.object().getAsJsonArray("destinations").size());

        ApiClient.Response chat = api.post("/api/rooms/" + code + "/chat", "{\"author\":\"Marta\",\"text\":\"¡Suerte!\"}");
        assertEquals("¡Suerte!", chat.object().getAsJsonArray("chat").get(0).getAsJsonObject().get("text").getAsString());

        ApiClient.Response resigned = api.post("/api/rooms/" + code + "/resign", "{\"playerName\":\"Luis\"}");
        assertEquals("FINISHED", resigned.text("status"));
        assertEquals("WHITE", resigned.object().getAsJsonObject("result").get("winner").getAsString());
        assertEquals("RESIGNATION", resigned.object().getAsJsonObject("result").get("reason").getAsString());
    }

    @Test
    void the_event_stream_announces_moves_and_marks_the_viewer_online() throws Exception {
        String code = startGame();
        HttpResponse<Stream<String>> stream = api.openEvents("/api/rooms/" + code + "/events?viewer=Ana");
        assertEquals("text/event-stream; charset=utf-8", stream.headers().firstValue("Content-Type").orElseThrow());
        Iterator<String> lines = stream.body().iterator();
        assertEquals("event: CONNECTED", lines.next());

        assertTrue(api.get("/api/rooms/" + code).object().getAsJsonObject("presence").get("whiteOnline").getAsBoolean());
        api.post("/api/rooms/" + code + "/moves", "{\"playerName\":\"Ana\",\"from\":\"e2\",\"to\":\"e4\"}");

        String event = CompletableFuture.supplyAsync(() -> {
            while (lines.hasNext()) {
                String line = lines.next();
                if (line.equals("event: MOVE_PLAYED")) return line;
            }
            return "stream closed";
        }).get(10, TimeUnit.SECONDS);
        assertEquals("event: MOVE_PLAYED", event);
        stream.body().close();
    }

    @Test
    void unknown_rooms_have_no_event_stream() throws Exception {
        assertEquals(404, api.get("/api/rooms/ZZZZ99/events").status());
        assertFalse(api.get("/api/rooms").json().getAsJsonArray().size() > 0);
    }

    private String startGame() throws Exception {
        String code = api.post("/api/rooms", "{\"playerName\":\"Ana\"}").text("code");
        api.post("/api/rooms/" + code + "/join", "{\"playerName\":\"Luis\"}");
        return code;
    }
}
