package software.ulpgc.chess.backend.application;

import software.ulpgc.chess.backend.application.port.in.PlayGameUseCase;
import software.ulpgc.chess.backend.application.port.out.RoomEvent;
import software.ulpgc.chess.backend.application.port.out.RoomEventPublisher;
import software.ulpgc.chess.backend.application.port.out.RoomRepository;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Square;
import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

/** Casos de uso de la partida: registrar jugadas, consultar ayudas y abandonar. */
public final class GameService implements PlayGameUseCase {
    private final RoomRepository rooms;
    private final RoomEventPublisher events;
    private final RoomLocks locks;
    private final Clock clock;

    public GameService(RoomRepository rooms, RoomEventPublisher events, RoomLocks locks, Clock clock) {
        this.rooms = Objects.requireNonNull(rooms);
        this.events = Objects.requireNonNull(events);
        this.locks = Objects.requireNonNull(locks);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Room move(MoveCommand command) {
        RoomCode code = RoomCode.of(command.roomCode());
        Move move = Move.parse(command.from(), command.to(), command.promotion());
        Room room = locks.withLock(code, () -> {
            Room found = RoomService.load(rooms, code);
            found.play(command.playerName(), move, clock.instant());
            rooms.save(found);
            return found;
        });
        publishProgress(room);
        return room;
    }

    @Override
    public List<Move> legalMoves(String roomCode, String playerName, String from) {
        Square square = Square.parse(from);
        return RoomService.load(rooms, RoomCode.of(roomCode)).legalMovesFor(playerName, square);
    }

    @Override
    public Room resign(String roomCode, String playerName) {
        RoomCode code = RoomCode.of(roomCode);
        Room room = locks.withLock(code, () -> {
            Room found = RoomService.load(rooms, code);
            found.resign(playerName);
            rooms.save(found);
            return found;
        });
        events.publish(new RoomEvent(code.value(), RoomEvent.Type.GAME_FINISHED));
        return room;
    }

    private void publishProgress(Room room) {
        RoomEvent.Type type = room.game().isOver() ? RoomEvent.Type.GAME_FINISHED : RoomEvent.Type.MOVE_PLAYED;
        events.publish(new RoomEvent(room.code().value(), type));
    }
}
