package software.ulpgc.chess.backend.domain.room;

import software.ulpgc.chess.backend.domain.exception.InvalidInputException;
import software.ulpgc.chess.backend.domain.model.Color;

import java.util.Objects;

/**
 * Usuario que juega en una sala. No hay cuentas: el nombre identifica al jugador dentro de la sala
 * (sin distinguir mayúsculas) y el color se asigna al crear o unirse.
 */
public record Player(String name, Color color) {
    public static final int MAX_NAME_LENGTH = 20;

    public Player {
        name = normalizeName(name);
        Objects.requireNonNull(color, "color");
    }

    public static String normalizeName(String raw) {
        if (raw == null || raw.isBlank()) throw new InvalidInputException("El nombre del jugador es obligatorio.");
        String name = raw.trim().replaceAll("\\s+", " ");
        if (name.length() > MAX_NAME_LENGTH) {
            throw new InvalidInputException("El nombre no puede tener más de " + MAX_NAME_LENGTH + " caracteres.");
        }
        if (!name.matches("[\\p{L}\\p{N} ._-]+")) {
            throw new InvalidInputException("El nombre solo puede contener letras, números, espacios, '.', '_' o '-'.");
        }
        return name;
    }

    public boolean isNamed(String other) {
        return other != null && name.equalsIgnoreCase(other.trim().replaceAll("\\s+", " "));
    }
}
