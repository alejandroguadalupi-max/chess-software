package software.ulpgc.chess.backend.domain.room;

import software.ulpgc.chess.backend.domain.exception.InvalidInputException;

import java.util.Locale;

public record RoomCode(String value) {
    public RoomCode {
        if (value == null || !value.matches("[A-Z0-9]{4,12}")) {
            throw new InvalidInputException("El código de sala debe tener entre 4 y 12 letras o números.");
        }
    }

    public static RoomCode of(String text) {
        if (text == null || text.isBlank()) throw new InvalidInputException("El código de sala es obligatorio.");
        return new RoomCode(text.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return value;
    }
}
