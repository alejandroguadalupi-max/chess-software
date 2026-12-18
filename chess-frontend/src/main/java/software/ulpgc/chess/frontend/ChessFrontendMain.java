package software.ulpgc.chess.frontend;

import software.ulpgc.chess.frontend.adapter.http.HttpChessServer;
import software.ulpgc.chess.frontend.application.LobbyService;
import software.ulpgc.chess.frontend.ui.LobbyWindow;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class ChessFrontendMain {
    private ChessFrontendMain() {
    }

    public static void main(String[] args) {
        FrontendConfig config = FrontendConfig.fromEnvironment(args);
        LobbyService lobby = new LobbyService(new HttpChessServer(config.serverUrl()));
        SwingUtilities.invokeLater(() -> {
            useSystemLookAndFeel();
            new LobbyWindow(lobby, config.serverUrl()).show();
        });
    }

    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception keepDefaultLookAndFeel) {
            System.err.println("No se pudo aplicar el aspecto del sistema: " + keepDefaultLookAndFeel.getMessage());
        }
    }
}
