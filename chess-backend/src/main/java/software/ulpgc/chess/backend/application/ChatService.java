package software.ulpgc.chess.backend.application;

import software.ulpgc.chess.backend.application.port.in.RoomChatUseCase;
import software.ulpgc.chess.backend.application.port.out.RoomEvent;
import software.ulpgc.chess.backend.application.port.out.RoomEventPublisher;
import software.ulpgc.chess.backend.application.port.out.RoomRepository;
import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;

import java.time.Clock;
import java.util.Objects;

/** Caso de uso del chat de sala. */
public final class ChatService implements RoomChatUseCase {
    private final RoomRepository rooms;
    private final RoomEventPublisher events;
    private final RoomLocks locks;
    private final Clock clock;

    public ChatService(RoomRepository rooms, RoomEventPublisher events, RoomLocks locks, Clock clock) {
        this.rooms = Objects.requireNonNull(rooms);
        this.events = Objects.requireNonNull(events);
        this.locks = Objects.requireNonNull(locks);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Room sendMessage(String roomCode, String author, String text) {
        RoomCode code = RoomCode.of(roomCode);
        Room room = locks.withLock(code, () -> {
            Room found = RoomService.load(rooms, code);
            found.say(author, text, clock.instant());
            rooms.save(found);
            return found;
        });
        events.publish(new RoomEvent(code.value(), RoomEvent.Type.CHAT_MESSAGE));
        return room;
    }
}
