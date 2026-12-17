package software.ulpgc.chess.backend.application;

import software.ulpgc.chess.backend.domain.exception.ChessException;

/** El código no corresponde a ninguna sala registrada. */
public final class RoomNotFoundException extends ChessException {
    public RoomNotFoundException(String code) {
        super("No existe ninguna sala con el código " + code + ".");
    }
}
