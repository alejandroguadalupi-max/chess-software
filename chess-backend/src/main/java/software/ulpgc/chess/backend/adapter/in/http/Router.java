package software.ulpgc.chess.backend.adapter.in.http;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Router implements HttpHandler {
    private final List<Route> routes = new ArrayList<>();
    private final ErrorMapper errors = new ErrorMapper();
    private final Gson gson;

    public Router(Gson gson) {
        this.gson = gson;
    }

    public Router get(String pattern, ApiHandler handler) {
        routes.add(new Route("GET", pattern, handler));
        return this;
    }

    public Router post(String pattern, ApiHandler handler) {
        routes.add(new Route("POST", pattern, handler));
        return this;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        ApiResponse response;
        try {
            response = dispatch(exchange, method, path);
        } catch (Exception error) {
            response = errors.toResponse(error);
        }
        if (!response.isStreamed()) send(exchange, response);
        System.out.println(method + " " + path + " -> " + response.status());
    }

    private ApiResponse dispatch(HttpExchange exchange, String method, String path) throws IOException {
        boolean pathExists = false;
        for (Route route : routes) {
            Optional<Map<String, String>> params = route.match(path);
            if (params.isEmpty()) continue;
            pathExists = true;
            if (route.method().equals(method)) {
                return route.handler().handle(new ApiRequest(exchange, params.get(), gson));
            }
        }
        return pathExists ? errors.methodNotAllowed() : errors.notFound();
    }

    private void send(HttpExchange exchange, ApiResponse response) throws IOException {
        byte[] json = gson.toJson(response.body()).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(response.status(), json.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(json);
        }
    }
}
