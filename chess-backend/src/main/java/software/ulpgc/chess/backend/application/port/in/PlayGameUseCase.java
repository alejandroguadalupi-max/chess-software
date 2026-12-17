package software.ulpgc.chess.backend.application.port.in;

import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.room.Room;

import java.util.List;

/** Puerto de entrada: jugar una partida dentro de una sala. */
public interface PlayGameUseCase {

    Room move(MoveCommand command);

    /** Movimientos legales de la pieza seleccionada, como ayuda para la interfaz. */
    List<Move> legalMoves(String roomCode, String playerName, String from);

    Room resign(String roomCode, String playerName);

    record MoveCommand(String roomCode, String playerName, String from, String to, String promotion) {
    }
}
