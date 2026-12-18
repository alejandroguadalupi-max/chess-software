package software.ulpgc.chess.frontend.adapter.http;

import software.ulpgc.chess.frontend.application.port.ChessServer;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Iterator;
import java.util.stream.Stream;

final class EventStream implements ChessServer.Subscription {
    private static final long RETRY_MILLIS = 3000;

    private final HttpClient http;
    private final URI uri;
    private final ChessServer.RoomListener listener;
    private final Thread thread;
    private volatile boolean closed;
    private volatile Stream<String> current;

    private EventStream(HttpClient http, URI uri, ChessServer.RoomListener listener) {
        this.http = http;
        this.uri = uri;
        this.listener = listener;
        this.thread = new Thread(this::run, "chess-events");
        thread.setDaemon(true);
    }

    static EventStream open(HttpClient http, URI uri, ChessServer.RoomListener listener) {
        EventStream stream = new EventStream(http, uri, listener);
        stream.thread.start();
        return stream;
    }

    @Override
    public void close() {
        closed = true;
        Stream<String> stream = current;
        if (stream != null) stream.close();
        thread.interrupt();
    }

    private void run() {
        while (!closed) {
            try {
                listen();
            } catch (IOException | RuntimeException connectionLost) {
                listener.connectionChanged(false);
            } catch (InterruptedException interrupted) {
                return;
            }
            if (!closed) waitBeforeRetry();
        }
    }

    private void listen() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
        HttpResponse<Stream<String>> response = http.send(request, HttpResponse.BodyHandlers.ofLines());
        if (response.statusCode() != 200) throw new IOException("Código " + response.statusCode());
        current = response.body();
        listener.connectionChanged(true);
        Iterator<String> lines = current.iterator();
        while (!closed && lines.hasNext()) {
            String line = lines.next();
            if (line.startsWith("event:")) listener.roomChanged();
        }
        if (!closed) listener.connectionChanged(false);
    }

    private void waitBeforeRetry() {
        try {
            Thread.sleep(RETRY_MILLIS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            closed = true;
        }
    }
}
