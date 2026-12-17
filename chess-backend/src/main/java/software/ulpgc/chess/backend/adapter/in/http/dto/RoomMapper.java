package software.ulpgc.chess.backend.adapter.in.http.dto;

import software.ulpgc.chess.backend.application.port.in.RoomPresenceUseCase.Presence;
import software.ulpgc.chess.backend.domain.model.Board;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Piece;
import software.ulpgc.chess.backend.domain.model.Square;
import software.ulpgc.chess.backend.domain.notation.Fen;
import software.ulpgc.chess.backend.domain.room.ChatMessage;
import software.ulpgc.chess.backend.domain.room.MoveRecord;
import software.ulpgc.chess.backend.domain.room.Player;
import software.ulpgc.chess.backend.domain.room.Room;

import java.util.List;

public final class RoomMapper {

    public RoomSummaryDto toSummary(Room room) {
        return new RoomSummaryDto(room.code().value(), room.white().name(), blackName(room),
                room.status().name(), room.game().moves().size(), room.createdAt().toString());
    }

    public RoomDto toDto(Room room, Presence presence) {
        var game = room.game();
        return new RoomDto(
                room.code().value(),
                room.visibility().name(),
                room.status().name(),
                room.createdAt().toString(),
                room.white().name(),
                blackName(room),
                game.sideToMove().name(),
                !game.isOver() && game.isInCheck(),
                result(room),
                Fen.format(game.position()),
                boardText(game.position().board()),
                new RoomDto.PresenceDto(presence.whiteOnline(), presence.blackOnline(), presence.spectators()),
                moves(room),
                room.chat().stream().map(this::toDto).toList());
    }

    public HistoryDto toHistory(Room room) {
        return new HistoryDto(room.code().value(), room.status().name(), result(room), moves(room));
    }

    private List<MoveDto> moves(Room room) {
        return room.game().moves().stream().map(this::toDto).toList();
    }

    private MoveDto toDto(MoveRecord move) {
        return new MoveDto(
                move.number(),
                move.player(),
                move.color().name(),
                move.move().from().name(),
                move.move().to().name(),
                move.move().promotionPiece().map(type -> String.valueOf(type.symbol()).toUpperCase()).orElse(null),
                move.piece().toString(),
                move.capturedPiece().map(Piece::toString).orElse(null),
                move.notation(),
                Fen.format(move.positionAfter()),
                boardText(move.positionAfter().board()),
                move.playedAt().toString());
    }

    private ChatMessageDto toDto(ChatMessage message) {
        return new ChatMessageDto(message.author(), message.text(), message.sentAt().toString());
    }

    private RoomDto.ResultDto result(Room room) {
        return room.game().outcome()
                .map(outcome -> new RoomDto.ResultDto(
                        outcome.winnerColor().map(Color::name).orElse(null),
                        outcome.reason().name()))
                .orElse(null);
    }

    private String blackName(Room room) {
        return room.black().map(Player::name).orElse(null);
    }

    private String boardText(Board board) {
        StringBuilder text = new StringBuilder(64);
        for (int rank = 7; rank >= 0; rank--) {
            for (int file = 0; file < 8; file++) {
                text.append(board.pieceAt(Square.at(file, rank)).map(Piece::symbol).orElse('.'));
            }
        }
        return text.toString();
    }
}
