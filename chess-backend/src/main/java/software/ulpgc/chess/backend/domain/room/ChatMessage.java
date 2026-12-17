package software.ulpgc.chess.backend.domain.room;

import software.ulpgc.chess.backend.domain.exception.InvalidInputException;

import java.time.Instant;
import java.util.Objects;

/** Mensaje del chat de una sala. Pueden escribir jugadores y espectadores. */
public record ChatMessage(String author, String text, Instant sentAt) {
    public static final int MAX_LENGTH = 280;

    public ChatMessage {
        author = Player.normalizeName(author);
        if (text == null || text.isBlank()) throw new InvalidInputException("El mensaje está vacío.");
        text = text.strip();
        if (text.length() > MAX_LENGTH) {
            throw new InvalidInputException("El mensaje no puede superar " + MAX_LENGTH + " caracteres.");
        }
        Objects.requireNonNull(sentAt, "sentAt");
    }
}
