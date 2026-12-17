package software.ulpgc.chess.backend.adapter.in.http;

import com.sun.net.httpserver.HttpExchange;
import software.ulpgc.chess.backend.adapter.out.events.RoomEventBroadcaster;
import software.ulpgc.chess.backend.application.port.in.ManageRoomsUseCase;
import software.ulpgc.chess.backend.application.port.in.RoomPresenceUseCase;
import software.ulpgc.chess.backend.application.port.out.RoomEvent;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public final class EventStreamController {
    private static final int PING_SECONDS = 5;

    private final ManageRoomsUseCase rooms;
    private final RoomPresenceUseCase presence;
    private final RoomEventBroadcaster broadcaster;

    public EventStreamController(ManageRoomsUseCase rooms, RoomPresenceUseCase presence, RoomEventBroadcaster broadcaster) {
        this.rooms = rooms;
        this.presence = presence;
        this.broadcaster = broadcaster;
    }

    public void registerRoutes(Router router) {
        router.get("/api/rooms/{code}/events", this::stream);
    }

    private ApiResponse stream(ApiRequest request) throws IOException {
        String code = rooms.findRoom(request.pathParam("code")).code().value();
        String viewer = request.queryParam("viewer");
        HttpExchange exchange = request.exchange();
        exchange.getResponseHeaders().set("Content-Type", "text/event-stream; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, 0);

        BlockingQueue<RoomEvent> queue = broadcaster.subscribe(code);
        presence.connected(code, viewer);
        try (OutputStream output = exchange.getResponseBody()) {
            write(output, "event: CONNECTED\ndata: " + code + "\n\n");
            while (true) {
                RoomEvent event = queue.poll(PING_SECONDS, TimeUnit.SECONDS);
                write(output, event == null ? ": ping\n\n" : "event: " + event.type() + "\ndata: " + code + "\n\n");
            }
        } catch (IOException clientClosedConnection) {
            return ApiResponse.streamed();
        } catch (InterruptedException serverStopping) {
            Thread.currentThread().interrupt();
            return ApiResponse.streamed();
        } finally {
            broadcaster.unsubscribe(code, queue);
            presence.disconnected(code, viewer);
        }
    }

    private void write(OutputStream output, String text) throws IOException {
        output.write(text.getBytes(StandardCharsets.UTF_8));
        output.flush();
    }
}
