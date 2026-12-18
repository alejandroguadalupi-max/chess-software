package software.ulpgc.chess.frontend.ui;

import software.ulpgc.chess.frontend.model.RoomView;
import software.ulpgc.chess.frontend.model.Side;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

final class Texts {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm").withZone(ZoneId.systemDefault());
    private static final Map<String, String> STATUS = Map.of(
            "WAITING_FOR_OPPONENT", "Esperando rival",
            "IN_PROGRESS", "En juego",
            "FINISHED", "Terminada");
    private static final Map<String, String> REASONS = Map.of(
            "CHECKMATE", "por jaque mate",
            "RESIGNATION", "por abandono",
            "STALEMATE", "Tablas por rey ahogado",
            "INSUFFICIENT_MATERIAL", "Tablas por material insuficiente",
            "SEVENTY_FIVE_MOVE_RULE", "Tablas por la regla de los 75 movimientos",
            "FIVEFOLD_REPETITION", "Tablas por quíntuple repetición");

    private Texts() {
    }

    static String status(String status) {
        return STATUS.getOrDefault(status, status);
    }

    static String color(String color) {
        return "WHITE".equals(color) ? "blancas" : "negras";
    }

    static String result(RoomView.Result result) {
        if (result.winner() == null) return REASONS.getOrDefault(result.reason(), "Tablas");
        return "Ganan las " + color(result.winner()) + " " + REASONS.getOrDefault(result.reason(), "");
    }

    static String headline(RoomView room, Side me) {
        if (room.isFinished()) return "Partida terminada · " + result(room.result());
        if (!room.isInProgress()) return "Esperando a que se una un rival…";
        String turn = room.isTurnOf(me) ? "Tu turno" : "Turno de las " + color(room.turn());
        return room.inCheck() ? turn + " · ¡Jaque!" : turn;
    }

    static String time(String instant) {
        return instant == null ? "" : TIME.format(Instant.parse(instant));
    }

    static String dateTime(String instant) {
        return instant == null ? "" : DATE_TIME.format(Instant.parse(instant));
    }

    static String role(Side side) {
        return switch (side) {
            case WHITE -> "Juegas con blancas";
            case BLACK -> "Juegas con negras";
            case SPECTATOR -> "Estás observando la partida";
        };
    }
}
