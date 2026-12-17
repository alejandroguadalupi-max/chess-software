package software.ulpgc.chess.backend.adapter.out.events;

import software.ulpgc.chess.backend.application.port.out.RoomEvent;
import software.ulpgc.chess.backend.application.port.out.RoomEventPublisher;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

public final class RoomEventBroadcaster implements RoomEventPublisher {
    private final Map<String, Set<BlockingQueue<RoomEvent>>> listeners = new ConcurrentHashMap<>();

    public BlockingQueue<RoomEvent> subscribe(String roomCode) {
        BlockingQueue<RoomEvent> queue = new LinkedBlockingQueue<>();
        listeners.computeIfAbsent(roomCode, code -> ConcurrentHashMap.newKeySet()).add(queue);
        return queue;
    }

    public void unsubscribe(String roomCode, BlockingQueue<RoomEvent> queue) {
        listeners.computeIfPresent(roomCode, (code, queues) -> {
            queues.remove(queue);
            return queues.isEmpty() ? null : queues;
        });
    }

    @Override
    public void publish(RoomEvent event) {
        listeners.getOrDefault(event.roomCode(), Set.of()).forEach(queue -> queue.offer(event));
    }

    public int listenersOf(String roomCode) {
        return listeners.getOrDefault(roomCode, Set.of()).size();
    }
}
