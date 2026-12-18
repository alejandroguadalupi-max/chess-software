package software.ulpgc.chess.frontend.application;

import software.ulpgc.chess.frontend.application.port.ChessServer;
import software.ulpgc.chess.frontend.application.port.ServerException;
import software.ulpgc.chess.frontend.model.RoomSummary;
import software.ulpgc.chess.frontend.model.RoomView;
import software.ulpgc.chess.frontend.model.Side;

import java.util.List;

public final class LobbyService {
    private final ChessServer server;

    public LobbyService(ChessServer server) {
        this.server = server;
    }

    public List<RoomSummary> rooms() {
        return server.listRooms();
    }

    public GameSession create(String playerName, boolean privateRoom) {
        String name = requireName(playerName);
        RoomView room = server.createRoom(name, privateRoom);
        return new GameSession(server, room, name);
    }

    public GameSession join(String code, String playerName) {
        String name = requireName(playerName);
        RoomView room = server.joinRoom(requireCode(code), name);
        return new GameSession(server, room, name);
    }

    public GameSession enter(String code, String playerName) {
        String name = requireName(playerName);
        RoomView room = server.getRoom(requireCode(code));
        if (room.sideOf(name) != Side.SPECTATOR) return new GameSession(server, room, name);
        if ("WAITING_FOR_OPPONENT".equals(room.status())) return join(code, name);
        return new GameSession(server, room, name);
    }

    public GameSession watch(String code, String viewerName) {
        RoomView room = server.getRoom(requireCode(code));
        String viewer = viewerName == null || viewerName.isBlank() ? null : viewerName.trim();
        return new GameSession(server, room, viewer);
    }

    private String requireName(String name) {
        if (name == null || name.isBlank()) throw new ServerException(0, "Escribe tu nombre antes de continuar.");
        return name.trim();
    }

    private String requireCode(String code) {
        if (code == null || code.isBlank()) throw new ServerException(0, "Escribe o selecciona el código de una sala.");
        return code.trim().toUpperCase();
    }
}
