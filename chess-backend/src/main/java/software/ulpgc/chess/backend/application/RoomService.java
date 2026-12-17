package software.ulpgc.chess.backend.application;

import software.ulpgc.chess.backend.application.port.in.ManageRoomsUseCase;
import software.ulpgc.chess.backend.application.port.out.RoomCodeGenerator;
import software.ulpgc.chess.backend.application.port.out.RoomEvent;
import software.ulpgc.chess.backend.application.port.out.RoomEventPublisher;
import software.ulpgc.chess.backend.application.port.out.RoomRepository;
import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;
import software.ulpgc.chess.backend.domain.room.Visibility;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

/** Casos de uso de salas. Todas sus dependencias llegan por el constructor (inyección de dependencias). */
public final class RoomService implements ManageRoomsUseCase {
    private static final int MAX_CODE_ATTEMPTS = 20;

    private final RoomRepository rooms;
    private final RoomCodeGenerator codes;
    private final RoomEventPublisher events;
    private final RoomLocks locks;
    private final Clock clock;

    public RoomService(RoomRepository rooms, RoomCodeGenerator codes, RoomEventPublisher events,
                       RoomLocks locks, Clock clock) {
        this.rooms = Objects.requireNonNull(rooms);
        this.codes = Objects.requireNonNull(codes);
        this.events = Objects.requireNonNull(events);
        this.locks = Objects.requireNonNull(locks);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Room createRoom(CreateRoomCommand command) {
        Visibility visibility = command.privateRoom() ? Visibility.PRIVATE : Visibility.PUBLIC;
        RoomCode code = freeCode();
        return locks.withLock(code, () -> {
            Room room = Room.open(code, command.playerName(), visibility, clock.instant());
            rooms.save(room);
            return room;
        });
    }

    @Override
    public Room joinRoom(JoinRoomCommand command) {
        RoomCode code = RoomCode.of(command.roomCode());
        Room room = locks.withLock(code, () -> {
            Room found = load(rooms, code);
            found.join(command.playerName());
            rooms.save(found);
            return found;
        });
        events.publish(new RoomEvent(code.value(), RoomEvent.Type.PLAYER_JOINED));
        return room;
    }

    @Override
    public Room findRoom(String roomCode) {
        return load(rooms, RoomCode.of(roomCode));
    }

    @Override
    public List<Room> listPublicRooms() {
        return rooms.findAll().stream().filter(room -> room.visibility() == Visibility.PUBLIC).toList();
    }

    static Room load(RoomRepository rooms, RoomCode code) {
        return rooms.findByCode(code).orElseThrow(() -> new RoomNotFoundException(code.value()));
    }

    private RoomCode freeCode() {
        for (int attempt = 0; attempt < MAX_CODE_ATTEMPTS; attempt++) {
            RoomCode candidate = codes.next();
            if (!rooms.exists(candidate)) return candidate;
        }
        throw new IllegalStateException("No se ha encontrado un código de sala libre.");
    }
}
