package software.ulpgc.chess.backend.domain.model;

/** Derechos de enroque que aún se conservan (no dice si el enroque es posible ahora mismo). */
public record CastlingRights(boolean whiteKingSide, boolean whiteQueenSide,
                             boolean blackKingSide, boolean blackQueenSide) {

    public static final CastlingRights ALL = new CastlingRights(true, true, true, true);
    public static final CastlingRights NONE = new CastlingRights(false, false, false, false);

    public boolean allows(Color color, CastlingSide side) {
        return switch (color) {
            case WHITE -> side == CastlingSide.KING_SIDE ? whiteKingSide : whiteQueenSide;
            case BLACK -> side == CastlingSide.KING_SIDE ? blackKingSide : blackQueenSide;
        };
    }

    public CastlingRights revoke(Color color, CastlingSide side) {
        boolean kingSide = side == CastlingSide.KING_SIDE;
        return new CastlingRights(
                whiteKingSide && !(color == Color.WHITE && kingSide),
                whiteQueenSide && !(color == Color.WHITE && !kingSide),
                blackKingSide && !(color == Color.BLACK && kingSide),
                blackQueenSide && !(color == Color.BLACK && !kingSide));
    }

    public CastlingRights revokeAll(Color color) {
        return revoke(color, CastlingSide.KING_SIDE).revoke(color, CastlingSide.QUEEN_SIDE);
    }
}
