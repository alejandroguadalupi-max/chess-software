package software.ulpgc.chess.backend.application;

import software.ulpgc.chess.backend.domain.room.RoomCode;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Serializa las operaciones sobre una misma sala (leer, modificar y guardar) para que dos
 * peticiones simultáneas no se pisen. Salas distintas se procesan en paralelo.
 */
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
