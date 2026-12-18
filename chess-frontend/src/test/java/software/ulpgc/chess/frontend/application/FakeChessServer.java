package software.ulpgc.chess.frontend.application;

import software.ulpgc.chess.frontend.application.port.ChessServer;
import software.ulpgc.chess.frontend.application.port.ServerException;
import software.ulpgc.chess.frontend.model.RoomSummary;
import software.ulpgc.chess.frontend.model.RoomView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class FakeChessServer implements ChessServer {
    final List<String> calls = new ArrayList<>();
    RoomView room;
    Map<String, List<String>> legalMoves = Map.of();
    RoomView afterMove;
    RoomListener subscribedListener;
    boolean subscriptionClosed;

    FakeChessServer(RoomView room) {
        this.room = room;
    }

    static RoomView room(String status, String turn, String board, String white, String black) {
        return new RoomView("ABC123", "PUBLIC", status, "2026-12-01T10:00:00Z", white, black, turn, false, null,
                "", board, new RoomView.Presence(true, true, 0), List.of(), List.of());
    }

    @Override
    public List<RoomSummary> listRooms() {
        calls.add("listRooms");
        return List.of();
    }

    @Override
    public RoomView createRoom(String playerName, boolean privateRoom) {
        calls.add("createRoom " + playerName + " " + privateRoom);
        return room;
    }

    @Override
    public RoomView joinRoom(String code, String playerName) {
        calls.add("joinRoom " + code + " " + playerName);
        return room;
    }

    @Override
    public RoomView getRoom(String code) {
        calls.add("getRoom " + code);
        if (room == null) throw new ServerException(404, "No existe la sala " + code);
        return room;
    }

    @Override
    public RoomView move(String code, String playerName, String from, String to, String promotion) {
        calls.add("move " + playerName + " " + from + to + (promotion == null ? "" : promotion));
        return afterMove == null ? room : afterMove;
    }

    @Override
    public List<String> legalMoves(String code, String playerName, String from) {
        calls.add("legalMoves " + from);
        return legalMoves.getOrDefault(from, List.of());
    }

    @Override
    public RoomView resign(String code, String playerName) {
        calls.add("resign " + playerName);
        return room;
    }

    @Override
    public RoomView sendMessage(String code, String author, String text) {
        calls.add("chat " + author + ": " + text);
        return room;
    }

    @Override
    public Subscription subscribe(String code, String viewer, RoomListener listener) {
        calls.add("subscribe " + viewer);
        subscribedListener = listener;
        return () -> subscriptionClosed = true;
    }
}
