package software.ulpgc.chess.backend.adapter.in.http;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record Route(String method, String pattern, ApiHandler handler) {

    public Optional<Map<String, String>> match(String path) {
        String[] expected = segments(pattern);
        String[] actual = segments(path);
        if (expected.length != actual.length) return Optional.empty();
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < expected.length; i++) {
            if (isParameter(expected[i])) {
                params.put(expected[i].substring(1, expected[i].length() - 1), actual[i]);
            } else if (!expected[i].equals(actual[i])) {
                return Optional.empty();
            }
        }
        return Optional.of(params);
    }

    private static boolean isParameter(String segment) {
        return segment.startsWith("{") && segment.endsWith("}");
    }

    private static String[] segments(String path) {
        String trimmed = path.replaceAll("^/+|/+$", "");
        return trimmed.isEmpty() ? new String[0] : trimmed.split("/");
    }
}
