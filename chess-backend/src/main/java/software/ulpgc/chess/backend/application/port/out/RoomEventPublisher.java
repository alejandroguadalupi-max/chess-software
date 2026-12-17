package software.ulpgc.chess.backend.application.port.out;

@FunctionalInterface
public interface RoomEventPublisher {

    void publish(RoomEvent event);

    RoomEventPublisher NONE = event -> { };
}
