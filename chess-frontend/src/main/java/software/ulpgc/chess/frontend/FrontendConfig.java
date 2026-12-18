package software.ulpgc.chess.frontend;

public record FrontendConfig(String serverUrl) {

    public static FrontendConfig fromEnvironment(String[] args) {
        if (args.length > 0 && !args[0].isBlank()) return new FrontendConfig(args[0].trim());
        String property = System.getProperty("chess.server");
        if (property != null && !property.isBlank()) return new FrontendConfig(property.trim());
        String environment = System.getenv("CHESS_SERVER_URL");
        if (environment != null && !environment.isBlank()) return new FrontendConfig(environment.trim());
        return new FrontendConfig("http://localhost:8080");
    }
}
