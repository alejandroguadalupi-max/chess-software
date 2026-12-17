package software.ulpgc.chess.backend.adapter.in.http;

public record ApiResponse(int status, Object body) {
    private static final ApiResponse STREAMED = new ApiResponse(200, null);

    public static ApiResponse ok(Object body) {
        return new ApiResponse(200, body);
    }

    public static ApiResponse created(Object body) {
        return new ApiResponse(201, body);
    }

    public static ApiResponse streamed() {
        return STREAMED;
    }

    public boolean isStreamed() {
        return this == STREAMED;
    }
}
