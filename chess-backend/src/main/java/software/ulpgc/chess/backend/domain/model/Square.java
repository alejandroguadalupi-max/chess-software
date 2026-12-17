package software.ulpgc.chess.backend.domain.model;

import software.ulpgc.chess.backend.domain.exception.InvalidInputException;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Casilla del tablero. Columna (file) y fila (rank) van de 0 a 7, de modo que a1 = (0, 0) y h8 = (7, 7).
 * Las 64 instancias se crean una sola vez.
 */
public record Square(int file, int rank) {
    private static final Square[] ALL = new Square[64];

    static {
        for (int index = 0; index < ALL.length; index++) {
            ALL[index] = new Square(index % 8, index / 8);
        }
    }

    public Square {
        if (!isInside(file, rank)) {
            throw new IllegalArgumentException("Casilla fuera del tablero: (" + file + ", " + rank + ")");
        }
    }

    public static Square at(int file, int rank) {
        if (!isInside(file, rank)) {
            throw new IllegalArgumentException("Casilla fuera del tablero: (" + file + ", " + rank + ")");
        }
        return ALL[rank * 8 + file];
    }

    /** Convierte notación algebraica ("e4") en una casilla. */
    public static Square parse(String name) {
        if (!isValidName(name)) {
            throw new InvalidInputException("Casilla no válida: '" + name + "'. Usa notación algebraica, de a1 a h8.");
        }
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        return at(normalized.charAt(0) - 'a', normalized.charAt(1) - '1');
    }

    public static boolean isValidName(String name) {
        return name != null && name.trim().toLowerCase(Locale.ROOT).matches("[a-h][1-8]");
    }

    public static List<Square> all() {
        return List.of(ALL);
    }

    /** Casilla desplazada, o vacío si el desplazamiento se sale del tablero. */
    public Optional<Square> offset(int fileDelta, int rankDelta) {
        int newFile = file + fileDelta;
        int newRank = rank + rankDelta;
        return isInside(newFile, newRank) ? Optional.of(ALL[newRank * 8 + newFile]) : Optional.empty();
    }

    public int index() {
        return rank * 8 + file;
    }

    /** a1 es oscura; lo usamos para saber si dos alfiles van por casillas del mismo color. */
    public boolean isLight() {
        return (file + rank) % 2 == 1;
    }

    public String name() {
        return "" + (char) ('a' + file) + (char) ('1' + rank);
    }

    @Override
    public String toString() {
        return name();
    }

    private static boolean isInside(int file, int rank) {
        return file >= 0 && file < 8 && rank >= 0 && rank < 8;
    }
}
