package software.ulpgc.chess.backend.domain.model;

import java.util.Objects;
import java.util.Optional;

/** Resultado de una partida terminada: ganador (vacío si es tablas) y motivo. */
public record Outcome(Color winner, Reason reason) {

    public enum Reason {
        CHECKMATE,
        RESIGNATION,
        STALEMATE,
        INSUFFICIENT_MATERIAL,
        SEVENTY_FIVE_MOVE_RULE,
        FIVEFOLD_REPETITION;

        public boolean isDraw() {
            return this != CHECKMATE && this != RESIGNATION;
        }
    }

    public Outcome {
        Objects.requireNonNull(reason, "reason");
        if (reason.isDraw() != (winner == null)) {
            throw new IllegalArgumentException("Un " + reason + " " + (reason.isDraw() ? "no tiene" : "necesita") + " ganador.");
        }
    }

    public static Outcome win(Color winner, Reason reason) {
        return new Outcome(Objects.requireNonNull(winner, "winner"), reason);
    }

    public static Outcome draw(Reason reason) {
        return new Outcome(null, reason);
    }

    public Optional<Color> winnerColor() {
        return Optional.ofNullable(winner);
    }

    public boolean isDraw() {
        return reason.isDraw();
    }
}
