package software.ulpgc.chess.backend.adapter.in.http;

import java.io.IOException;

@FunctionalInterface
public interface ApiHandler {
    ApiResponse handle(ApiRequest request) throws IOException;
}
