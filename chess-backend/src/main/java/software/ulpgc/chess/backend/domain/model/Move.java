package software.ulpgc.chess.backend.domain.model;

import software.ulpgc.chess.backend.domain.exception.InvalidInputException;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Intención de mover una pieza de una casilla a otra. La promoción solo se indica cuando un peón
 * llega a la última fila. Que el movimiento sea legal lo deciden las reglas, no esta clase.
 */
public record Move(Square from, Square to, PieceType promotion) {

    public Move {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        if (from.equals(to)) {
            throw new InvalidInputException("El origen y el destino del movimiento deben ser casillas distintas.");
        }
        if (promotion != null && !promotion.isPromotionChoice()) {
            throw new InvalidInputException("Un peón solo puede promocionar a dama, torre, alfil o caballo.");
        }
    }

    public static Move of(Square from, Square to) {
        return new Move(from, to, null);
    }

    public static Move of(String from, String to) {
        return of(Square.parse(from), Square.parse(to));
    }

    /** Crea un movimiento a partir de texto recibido del exterior (p. ej. "e7", "e8", "Q"). */
    public static Move parse(String from, String to, String promotion) {
        return new Move(Square.parse(from), Square.parse(to), parsePromotion(promotion));
    }

    public Move withPromotion(PieceType type) {
        return new Move(from, to, type);
    }

    public Optional<PieceType> promotionPiece() {
        return Optional.ofNullable(promotion);
    }

    /** Notación UCI: "e2e4", "e7e8q". */
    public String uci() {
        return from.name() + to.name() + (promotion == null ? "" : String.valueOf(promotion.symbol()));
    }

    @Override
    public String toString() {
        return uci();
    }

    private static PieceType parsePromotion(String text) {
        if (text == null || text.isBlank()) return null;
        String value = text.trim().toLowerCase(Locale.ROOT);
        if (value.length() != 1) {
            throw new InvalidInputException("La promoción debe ser una letra: Q, R, B o N.");
        }
        return PieceType.fromSymbol(value.charAt(0))
                .filter(PieceType::isPromotionChoice)
                .orElseThrow(() -> new InvalidInputException("La promoción debe ser Q, R, B o N."));
    }
}
