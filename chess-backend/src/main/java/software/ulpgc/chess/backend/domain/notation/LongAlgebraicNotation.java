package software.ulpgc.chess.backend.domain.notation;

import software.ulpgc.chess.backend.domain.model.CastlingSide;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.PieceType;

import java.util.Locale;

/**
 * Notación algebraica larga para el historial: "e2-e4", "Ng1-f3", "e5xd6", "O-O", "e7-e8=Q+".
 * Es más sencilla que la notación corta (no necesita resolver ambigüedades) y sigue siendo legible.
 */
public final class LongAlgebraicNotation {
    private LongAlgebraicNotation() {
    }

    public static String of(Piece piece, Move move, boolean capture, boolean check, boolean checkmate) {
        String body = CastlingSide.of(piece, move)
                .map(side -> side == CastlingSide.KING_SIDE ? "O-O" : "O-O-O")
                .orElseGet(() -> pieceLetter(piece) + move.from() + (capture ? "x" : "-") + move.to()
                        + move.promotionPiece().map(type -> "=" + letter(type)).orElse(""));
        return body + (checkmate ? "#" : check ? "+" : "");
    }

    private static String pieceLetter(Piece piece) {
        return piece.is(PieceType.PAWN) ? "" : letter(piece.type());
    }

    private static String letter(PieceType type) {
        return String.valueOf(type.symbol()).toUpperCase(Locale.ROOT);
    }
}
