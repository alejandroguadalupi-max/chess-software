package software.ulpgc.chess.backend.domain.room;

import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.Position;

import java.time.Instant;
import java.util.Optional;

/**
 * Jugada registrada en el historial: quién la hizo, qué pieza movió, qué capturó, cuándo y
 * cómo quedó el tablero. Guardar la posición resultante permite reproducir la partida paso a paso.
 */
public record MoveRecord(int number, String player, Move move, Piece piece, Piece captured,
                         String notation, Instant playedAt, Position positionAfter) {

    public Color color() {
        return piece.color();
    }

    public Optional<Piece> capturedPiece() {
        return Optional.ofNullable(captured);
    }
}
