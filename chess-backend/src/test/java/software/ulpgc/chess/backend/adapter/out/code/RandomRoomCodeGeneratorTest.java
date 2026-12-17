package software.ulpgc.chess.backend.adapter.out.code;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomRoomCodeGeneratorTest {

    @Test
    void generates_six_unambiguous_characters() {
        RandomRoomCodeGenerator generator = new RandomRoomCodeGenerator(RandomGenerator.of("L64X128MixRandom"));
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 500; i++) {
            String code = generator.next().value();
            assertTrue(code.matches("[A-HJKMNP-Z2-9]{6}"), code);
            codes.add(code);
        }
        assertEquals(500, codes.size());
    }
}
