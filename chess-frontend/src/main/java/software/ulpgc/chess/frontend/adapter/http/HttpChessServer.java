package software.ulpgc.chess.frontend.adapter.http;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import software.ulpgc.chess.frontend.application.port.ChessServer;
import software.ulpgc.chess.frontend.application.port.ServerException;
import software.ulpgc.chess.frontend.model.RoomSummary;
import software.ulpgc.chess.frontend.model.RoomView;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HttpChessServer implements ChessServer {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final Type ROOM_LIST = new TypeToken<List<RoomSummary>>() { }.getType();

    private final String baseUrl;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final Gson gson = new Gson();

    public HttpChessServer(String baseUrl) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    @Override
    public List<RoomSummary> listRooms() {
        return gson.fromJson(get("/api/rooms"), ROOM_LIST);
    }

    @Override
    public RoomView createRoom(String playerName, boolean privateRoom) {
        return room(post("/api/rooms", Map.of("playerName", playerName, "privateRoom", privateRoom)));
    }

    @Override
    public RoomView joinRoom(String code, String playerName) {
        return room(post(roomPath(code) + "/join", Map.of("playerName", playerName)));
    }

    @Override
    public RoomView getRoom(String code) {
        return room(get(roomPath(code)));
    }

    @Override
    public RoomView move(String code, String playerName, String from, String to, String promotion) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("playerName", playerName);
        body.put("from", from);
        body.put("to", to);
        if (promotion != null) body.put("promotion", promotion);
        return room(post(roomPath(code) + "/moves", body));
    }

    @Override
    public List<String> legalMoves(String code, String playerName, String from) {
        String json = get(roomPath(code) + "/legal-moves?player=" + encode(playerName) + "&from=" + encode(from));
        return gson.fromJson(json, LegalMoves.class).destinations();
    }

    @Override
    public RoomView resign(String code, String playerName) {
        return room(post(roomPath(code) + "/resign", Map.of("playerName", playerName)));
    }

    @Override
    public RoomView sendMessage(String code, String author, String text) {
        return room(post(roomPath(code) + "/chat", Map.of("author", author, "text", text)));
    }

    @Override
    public Subscription subscribe(String code, String viewer, RoomListener listener) {
        String query = viewer == null ? "" : "?viewer=" + encode(viewer);
        URI uri = URI.create(baseUrl + roomPath(code) + "/events" + query);
        return EventStream.open(http, uri, listener);
    }

    private RoomView room(String json) {
        return gson.fromJson(json, RoomView.class);
    }

    private String get(String path) {
        return send(HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(TIMEOUT).GET().build());
    }

    private String post(String path, Object body) {
        return send(HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .build());
    }

    private String send(HttpRequest request) {
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) throw new ServerException(response.statusCode(), errorMessage(response));
            return response.body();
        } catch (IOException exception) {
            throw new ServerException(0, "No se puede conectar con el servidor " + baseUrl + ". ¿Está arrancado el backend?");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ServerException(0, "La operación se ha cancelado.");
        }
    }

    private String errorMessage(HttpResponse<String> response) {
        try {
            JsonObject error = gson.fromJson(response.body(), JsonObject.class);
            return error.get("error").getAsString();
        } catch (RuntimeException notJson) {
            return "El servidor respondió con el código " + response.statusCode() + ".";
        }
    }

    private String roomPath(String code) {
        return "/api/rooms/" + encode(code);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private record LegalMoves(String from, List<String> destinations) {
    }
}
