package software.ulpgc.chess.backend.domain.notation;

import software.ulpgc.chess.backend.domain.model.Board;
import software.ulpgc.chess.backend.domain.model.CastlingRights;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.PieceType;
import software.ulpgc.chess.backend.domain.model.Position;
import software.ulpgc.chess.backend.domain.model.Square;

/**
 * Lectura y escritura de posiciones en notación FEN (Forsyth-Edwards). Se usa para registrar
 * la posición tras cada jugada, en las pruebas y en el contrato con el frontend.
 */
public final class Fen {
    public static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private Fen() {
    }

    public static Position parse(String fen) {
        if (fen == null || fen.isBlank()) throw new IllegalArgumentException("La cadena FEN está vacía.");
        String[] fields = fen.trim().split("\\s+");
        if (fields.length != 6) throw new IllegalArgumentException("Una cadena FEN tiene seis campos: " + fen);
        Board board = parsePlacement(fields[0]);
        if (fields[1].length() != 1) throw new IllegalArgumentException("Turno FEN no válido: " + fields[1]);
        return new Position(
                board,
                Color.fromFenSymbol(fields[1].charAt(0)),
                parseCastling(fields[2]),
                fields[3].equals("-") ? null : Square.parse(fields[3]),
                parseNumber(fields[4]),
                parseNumber(fields[5]));
    }

    public static String format(Position position) {
        return placement(position.board())
                + ' ' + position.sideToMove().fenSymbol()
                + ' ' + castling(position.castlingRights())
                + ' ' + position.enPassant().map(Square::name).orElse("-")
                + ' ' + position.halfmoveClock()
                + ' ' + position.fullmoveNumber();
    }

    /** Primer campo de FEN: las piezas, de la fila 8 a la 1. */
    public static String placement(Board board) {
        StringBuilder text = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            int empty = 0;
            for (int file = 0; file < 8; file++) {
                var piece = board.pieceAt(Square.at(file, rank));
                if (piece.isEmpty()) {
                    empty++;
                    continue;
                }
                if (empty > 0) text.append(empty);
                empty = 0;
                text.append(piece.get().symbol());
            }
            if (empty > 0) text.append(empty);
            if (rank > 0) text.append('/');
        }
        return text.toString();
    }

    private static Board parsePlacement(String placement) {
        String[] ranks = placement.split("/", -1);
        if (ranks.length != 8) throw new IllegalArgumentException("El tablero FEN debe tener ocho filas.");
        Board.Builder board = Board.builder();
        for (int row = 0; row < 8; row++) {
            int rank = 7 - row;
            int file = 0;
            for (char symbol : ranks[row].toCharArray()) {
                if (Character.isDigit(symbol)) {
                    file += symbol - '0';
                } else {
                    Piece piece = Piece.fromSymbol(symbol)
                            .orElseThrow(() -> new IllegalArgumentException("Pieza FEN desconocida: " + symbol));
                    if (file > 7) throw new IllegalArgumentException("Fila FEN demasiado larga: " + ranks[row]);
                    board.put(Square.at(file++, rank), piece);
                }
            }
            if (file != 8) throw new IllegalArgumentException("Cada fila FEN debe sumar ocho casillas: " + ranks[row]);
        }
        Board result = board.build();
        requireOneKingEach(result);
        return result;
    }

    private static void requireOneKingEach(Board board) {
        for (Color color : Color.values()) {
            long kings = board.pieces().values().stream().filter(p -> p.equals(Piece.of(color, PieceType.KING))).count();
            if (kings != 1) throw new IllegalArgumentException("Debe haber exactamente un rey de cada color.");
        }
    }

    private static CastlingRights parseCastling(String field) {
        if (field.equals("-")) return CastlingRights.NONE;
        if (!field.matches("K?Q?k?q?")) throw new IllegalArgumentException("Enroques FEN no válidos: " + field);
        return new CastlingRights(field.contains("K"), field.contains("Q"), field.contains("k"), field.contains("q"));
    }

    private static String castling(CastlingRights rights) {
        String text = (rights.whiteKingSide() ? "K" : "") + (rights.whiteQueenSide() ? "Q" : "")
                + (rights.blackKingSide() ? "k" : "") + (rights.blackQueenSide() ? "q" : "");
        return text.isEmpty() ? "-" : text;
    }

    private static int parseNumber(String field) {
        try {
            return Integer.parseInt(field);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Contador FEN no numérico: " + field);
        }
    }
}
