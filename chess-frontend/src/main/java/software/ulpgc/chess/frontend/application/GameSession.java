package software.ulpgc.chess.frontend.application;

import software.ulpgc.chess.frontend.application.port.ChessServer;
import software.ulpgc.chess.frontend.application.port.ServerException;
import software.ulpgc.chess.frontend.model.RoomView;
import software.ulpgc.chess.frontend.model.Side;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class GameSession implements ChessServer.RoomListener {

    public enum ClickResult {
        IGNORED,
        SELECTED,
        DESELECTED,
        NEEDS_PROMOTION,
        MOVED
    }

    public interface Listener {
        void roomUpdated(RoomView room);

        void connectionChanged(boolean connected);
    }

    private final ChessServer server;
    private final String me;
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private volatile RoomView room;
    private String selected;
    private List<String> targets = List.of();
    private String pendingPromotionTo;
    private ChessServer.Subscription subscription;

    public GameSession(ChessServer server, RoomView room, String me) {
        this.server = server;
        this.room = room;
        this.me = me;
    }

    public void addListener(Listener listener) {
        listeners.add(listener);
    }

    public void startLiveUpdates() {
        subscription = server.subscribe(room.code(), me, this);
    }

    public void close() {
        if (subscription != null) subscription.close();
    }

    public synchronized void refresh() {
        update(server.getRoom(room.code()));
    }

    public synchronized ClickResult click(String square) {
        if (!room.isTurnOf(side())) return ClickResult.IGNORED;
        if (selected != null && targets.contains(square)) {
            if (isPromotion(selected, square)) {
                pendingPromotionTo = square;
                return ClickResult.NEEDS_PROMOTION;
            }
            move(selected, square, null);
            return ClickResult.MOVED;
        }
        if (isMine(room.pieceAt(square)) && !square.equals(selected)) {
            selected = square;
            targets = server.legalMoves(room.code(), me, square);
            return ClickResult.SELECTED;
        }
        boolean hadSelection = selected != null;
        clearSelection();
        return hadSelection ? ClickResult.DESELECTED : ClickResult.IGNORED;
    }

    public synchronized void promote(String piece) {
        if (selected == null || pendingPromotionTo == null) return;
        move(selected, pendingPromotionTo, piece);
    }

    public synchronized void cancelSelection() {
        clearSelection();
    }

    public synchronized void resign() {
        update(server.resign(room.code(), me));
    }

    public synchronized void say(String text) {
        if (text == null || text.isBlank()) return;
        String author = me == null ? "Espectador" : me;
        update(server.sendMessage(room.code(), author, text.trim()));
    }

    @Override
    public void roomChanged() {
        try {
            refresh();
        } catch (ServerException temporaryFailure) {
            connectionChanged(false);
        }
    }

    @Override
    public void connectionChanged(boolean connected) {
        listeners.forEach(listener -> listener.connectionChanged(connected));
    }

    public RoomView room() {
        return room;
    }

    public Side side() {
        return room.sideOf(me);
    }

    public String me() {
        return me;
    }

    public synchronized String selected() {
        return selected;
    }

    public synchronized List<String> targets() {
        return targets;
    }

    public boolean isMyTurn() {
        return room.isTurnOf(side());
    }

    private void move(String from, String to, String promotion) {
        clearSelection();
        update(server.move(room.code(), me, from, to, promotion));
    }

    private void update(RoomView updated) {
        room = updated;
        if (!room.isTurnOf(side())) clearSelection();
        listeners.forEach(listener -> listener.roomUpdated(updated));
    }

    private void clearSelection() {
        selected = null;
        targets = List.of();
        pendingPromotionTo = null;
    }

    private boolean isMine(char piece) {
        if (piece == '.') return false;
        return side() == Side.WHITE ? Character.isUpperCase(piece) : side() == Side.BLACK && Character.isLowerCase(piece);
    }

    private boolean isPromotion(String from, String to) {
        char piece = room.pieceAt(from);
        return (piece == 'P' && to.charAt(1) == '8') || (piece == 'p' && to.charAt(1) == '1');
    }
}
