package software.ulpgc.chess.backend;

import java.nio.file.Path;
import java.util.Locale;

public record BackendConfig(int port, Storage storage, Path database) {

    public enum Storage {
        SQLITE,
        MEMORY
    }

    public static BackendConfig fromEnvironment() {
        return new BackendConfig(
                parsePort(setting("CHESS_PORT", "chess.port", "8080")),
                parseStorage(setting("CHESS_STORAGE", "chess.storage", "sqlite")),
                Path.of(setting("CHESS_DB", "chess.db", "data/chess.db")));
    }

    public static BackendConfig inMemory(int port) {
        return new BackendConfig(port, Storage.MEMORY, null);
    }

    private static String setting(String environmentVariable, String systemProperty, String defaultValue) {
        String fromProperty = System.getProperty(systemProperty);
        if (fromProperty != null && !fromProperty.isBlank()) return fromProperty.trim();
        String fromEnvironment = System.getenv(environmentVariable);
        if (fromEnvironment != null && !fromEnvironment.isBlank()) return fromEnvironment.trim();
        return defaultValue;
    }

    private static int parsePort(String text) {
        try {
            int port = Integer.parseInt(text);
            if (port < 0 || port > 65535) throw new NumberFormatException();
            return port;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("CHESS_PORT debe ser un número entre 0 y 65535: " + text);
        }
    }

    private static Storage parseStorage(String text) {
        try {
            return Storage.valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("CHESS_STORAGE debe ser 'sqlite' o 'memory': " + text);
        }
    }
}
