package software.ulpgc.chess.backend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.chess.backend.adapter.in.http.EventStreamController;
import software.ulpgc.chess.backend.adapter.in.http.HttpApiServer;
import software.ulpgc.chess.backend.adapter.in.http.RoomController;
import software.ulpgc.chess.backend.adapter.in.http.Router;
import software.ulpgc.chess.backend.adapter.out.code.RandomRoomCodeGenerator;
import software.ulpgc.chess.backend.adapter.out.events.RoomEventBroadcaster;
import software.ulpgc.chess.backend.adapter.out.persistence.InMemoryRoomRepository;
import software.ulpgc.chess.backend.adapter.out.persistence.SqliteRoomRepository;
import software.ulpgc.chess.backend.application.ChatService;
import software.ulpgc.chess.backend.application.GameService;
import software.ulpgc.chess.backend.application.PresenceService;
import software.ulpgc.chess.backend.application.RoomLocks;
import software.ulpgc.chess.backend.application.RoomService;
import software.ulpgc.chess.backend.application.port.out.RoomRepository;

import java.io.IOException;
import java.time.Clock;

public final class ChessBackend {
    private final HttpApiServer server;

    private ChessBackend(HttpApiServer server) {
        this.server = server;
    }

    public static ChessBackend start(BackendConfig config) throws IOException {
        RoomRepository repository = repositoryFor(config);
        RoomEventBroadcaster events = new RoomEventBroadcaster();
        RoomLocks locks = new RoomLocks();
        Clock clock = Clock.systemUTC();

        RoomService rooms = new RoomService(repository, new RandomRoomCodeGenerator(), events, locks, clock);
        GameService games = new GameService(repository, events, locks, clock);
        ChatService chat = new ChatService(repository, events, locks, clock);
        PresenceService presence = new PresenceService(repository, events);

        Gson gson = new GsonBuilder().serializeNulls().create();
        Router router = new Router(gson);
        new RoomController(rooms, games, chat, presence).registerRoutes(router);
        new EventStreamController(rooms, presence, events).registerRoutes(router);

        HttpApiServer server = new HttpApiServer(config.port(), router);
        server.start();
        return new ChessBackend(server);
    }

    private static RoomRepository repositoryFor(BackendConfig config) {
        return switch (config.storage()) {
            case SQLITE -> new SqliteRoomRepository(config.database());
            case MEMORY -> new InMemoryRoomRepository();
        };
    }

    public int port() {
        return server.port();
    }

    public void stop() {
        server.stop();
    }
}
