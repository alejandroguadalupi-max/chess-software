package software.ulpgc.chess.backend.application;

import software.ulpgc.chess.backend.domain.room.RoomCode;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

public final class RoomLocks {
    private final Map<RoomCode, ReentrantLock> locks = new ConcurrentHashMap<>();

    public <T> T withLock(RoomCode code, Supplier<T> action) {
        ReentrantLock lock = locks.computeIfAbsent(code, ignored -> new ReentrantLock());
        lock.lock();
        try {
            return action.get();
        } finally {
            lock.unlock();
        }
    }
}
