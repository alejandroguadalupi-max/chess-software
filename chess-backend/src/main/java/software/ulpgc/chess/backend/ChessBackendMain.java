package software.ulpgc.chess.backend;

public final class ChessBackendMain {
    private ChessBackendMain() {
    }

    public static void main(String[] args) throws Exception {
        BackendConfig config = BackendConfig.fromEnvironment();
        ChessBackend backend = ChessBackend.start(config);
        Runtime.getRuntime().addShutdownHook(new Thread(backend::stop));
        System.out.println("Backend de ajedrez escuchando en http://localhost:" + backend.port() + "/api/health");
        System.out.println("Almacenamiento: " + config.storage()
                + (config.storage() == BackendConfig.Storage.SQLITE ? " (" + config.database().toAbsolutePath() + ")" : ""));
    }
}
