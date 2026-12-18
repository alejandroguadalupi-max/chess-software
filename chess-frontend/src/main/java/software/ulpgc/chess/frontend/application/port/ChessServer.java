package software.ulpgc.chess.frontend.application.port;

import software.ulpgc.chess.frontend.model.RoomSummary;
import software.ulpgc.chess.frontend.model.RoomView;

import java.util.List;

public interface ChessServer {

    List<RoomSummary> listRooms();

    RoomView createRoom(String playerName, boolean privateRoom);

    RoomView joinRoom(String code, String playerName);

    RoomView getRoom(String code);

    RoomView move(String code, String playerName, String from, String to, String promotion);

    List<String> legalMoves(String code, String playerName, String from);

    RoomView resign(String code, String playerName);

    RoomView sendMessage(String code, String author, String text);

    Subscription subscribe(String code, String viewer, RoomListener listener);

    interface RoomListener {
        void roomChanged();

        void connectionChanged(boolean connected);
    }

    interface Subscription extends AutoCloseable {
        @Override
        void close();
    }
}
