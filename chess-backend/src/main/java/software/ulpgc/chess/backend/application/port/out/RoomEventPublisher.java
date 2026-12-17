package software.ulpgc.chess.backend.application.port.out;

/**
 * Puerto de salida para avisar de cambios en una sala (patrón Observer).
 * Los casos de uso publican sin saber quién escucha ni por qué canal llega el aviso.
 */
@FunctionalInterface
public interface RoomEventPublisher {

    void publish(RoomEvent event);

    RoomEventPublisher NONE = event -> { };
}
