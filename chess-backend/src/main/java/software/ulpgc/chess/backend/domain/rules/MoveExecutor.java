package software.ulpgc.chess.backend.domain.rules;

import software.ulpgc.chess.backend.domain.model.Board;
import software.ulpgc.chess.backend.domain.model.CastlingRights;
import software.ulpgc.chess.backend.domain.model.CastlingSide;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

import java.util.Optional;

/**
 * Calcula la posición que resulta de un movimiento, sin comprobar si es legal (eso lo hace ChessRules).
 * Aquí viven los efectos secundarios: torre del enroque, peón capturado al paso, pieza promocionada,
 * derechos de enroque, casilla al paso y contadores.
 */
public final class MoveExecutor {

    public Position apply(Position position, Move move) {
        Board board = position.board();
        Color mover = position.sideToMove();
        Piece piece = board.pieceAt(move.from())
                .orElseThrow(() -> new IllegalArgumentException("No hay pieza en " + move.from()));
        boolean enPassant = isEnPassant(position, piece, move);

        Board.Builder next = board.toBuilder().remove(move.from());
        if (enPassant) next.remove(enPassantVictim(move));
        next.put(move.to(), move.promotionPiece().map(type -> Piece.of(mover, type)).orElse(piece));
        CastlingSide.of(piece, move).ifPresent(side ->
                next.remove(side.rookFrom(mover)).put(side.rookTo(mover), Piece.of(mover, PieceType.ROOK)));

        boolean capture = enPassant || !board.isEmpty(move.to());
        boolean pawnMove = piece.is(PieceType.PAWN);
        return new Position(
                next.build(),
                mover.opposite(),
                updatedRights(position.castlingRights(), piece, move),
                pawnMove && Math.abs(move.to().rank() - move.from().rank()) == 2 ? middle(move) : null,
                pawnMove || capture ? 0 : position.halfmoveClock() + 1,
                position.fullmoveNumber() + (mover == Color.BLACK ? 1 : 0));
    }

    /** Pieza que se captura con el movimiento, incluido el peón capturado al paso. */
    public Optional<Piece> capturedPiece(Position position, Move move) {
        Optional<Piece> moving = position.board().pieceAt(move.from());
        if (moving.isPresent() && isEnPassant(position, moving.get(), move)) {
            return position.board().pieceAt(enPassantVictim(move));
        }
        return position.board().pieceAt(move.to());
    }

    private boolean isEnPassant(Position position, Piece piece, Move move) {
        return piece.is(PieceType.PAWN)
                && move.to().equals(position.enPassantTarget())
                && move.from().file() != move.to().file();
    }

    private Square enPassantVictim(Move move) {
        return Square.at(move.to().file(), move.from().rank());
    }

    private Square middle(Move move) {
        return Square.at(move.from().file(), (move.from().rank() + move.to().rank()) / 2);
    }

    /** Mover el rey anula ambos enroques; mover o perder una torre anula el enroque de su lado. */
    private CastlingRights updatedRights(CastlingRights rights, Piece piece, Move move) {
        CastlingRights result = piece.is(PieceType.KING) ? rights.revokeAll(piece.color()) : rights;
        for (Color color : Color.values()) {
            for (CastlingSide side : CastlingSide.values()) {
                Square rookHome = side.rookFrom(color);
                if (move.from().equals(rookHome) || move.to().equals(rookHome)) result = result.revoke(color, side);
            }
        }
        return result;
    }
}
