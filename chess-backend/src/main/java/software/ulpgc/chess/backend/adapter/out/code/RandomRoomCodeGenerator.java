package software.ulpgc.chess.backend.adapter.out.code;

import software.ulpgc.chess.backend.application.port.out.RoomCodeGenerator;
import software.ulpgc.chess.backend.domain.room.RoomCode;

import java.security.SecureRandom;
import java.util.random.RandomGenerator;

/**
 * Códigos de seis caracteres fáciles de dictar: sin 0/O ni 1/I/L, que se confunden al leerlos.
 * Con 31^6 (unos 887 millones) combinaciones, adivinar el código de una sala privada no es práctico.
 */
public final class RandomRoomCodeGenerator implements RoomCodeGenerator {
    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 6;

    private final RandomGenerator random;

    public RandomRoomCodeGenerator() {
        this(new SecureRandom());
    }

    public RandomRoomCodeGenerator(RandomGenerator random) {
        this.random = random;
    }

    @Override
    public RoomCode next() {
        StringBuilder code = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        return new RoomCode(code.toString());
    }
}
