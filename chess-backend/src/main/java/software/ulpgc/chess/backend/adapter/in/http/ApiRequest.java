package software.ulpgc.chess.backend.adapter.in.http;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import software.ulpgc.chess.backend.domain.exception.InvalidInputException;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class ApiRequest {
    private static final int MAX_BODY_BYTES = 16 * 1024;

    private final HttpExchange exchange;
    private final Map<String, String> pathParams;
    private final Gson gson;

    public ApiRequest(HttpExchange exchange, Map<String, String> pathParams, Gson gson) {
        this.exchange = exchange;
        this.pathParams = pathParams;
        this.gson = gson;
    }

    public String pathParam(String name) {
        return pathParams.get(name);
    }

    public String queryParam(String name) {
        return queryParams().get(name);
    }

    public <T> T body(Class<T> type) throws IOException {
        String json = readBody();
        if (json.isBlank()) throw new InvalidInputException("La petición necesita un cuerpo JSON.");
        try {
            T body = gson.fromJson(json, type);
            if (body == null) throw new InvalidInputException("La petición necesita un cuerpo JSON.");
            return body;
        } catch (JsonParseException exception) {
            throw new InvalidInputException("El cuerpo de la petición no es un JSON válido.");
        }
    }

    HttpExchange exchange() {
        return exchange;
    }

    private String readBody() throws IOException {
        try (InputStream input = exchange.getRequestBody()) {
            byte[] bytes = input.readNBytes(MAX_BODY_BYTES + 1);
            if (bytes.length > MAX_BODY_BYTES) throw new InvalidInputException("El cuerpo de la petición es demasiado grande.");
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private Map<String, String> queryParams() {
        Map<String, String> params = new HashMap<>();
        String query = exchange.getRequestURI().getRawQuery();
        if (query == null || query.isBlank()) return params;
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            params.put(key, value);
        }
        return params;
    }
}
