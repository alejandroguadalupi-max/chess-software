package software.ulpgc.chess.backend.adapter.in.http;

import software.ulpgc.chess.backend.adapter.in.http.dto.LegalMovesDto;
import software.ulpgc.chess.backend.adapter.in.http.dto.Requests;
import software.ulpgc.chess.backend.adapter.in.http.dto.RoomDto;
import software.ulpgc.chess.backend.adapter.in.http.dto.RoomMapper;
import software.ulpgc.chess.backend.application.port.in.ManageRoomsUseCase;
import software.ulpgc.chess.backend.application.port.in.ManageRoomsUseCase.CreateRoomCommand;
import software.ulpgc.chess.backend.application.port.in.ManageRoomsUseCase.JoinRoomCommand;
import software.ulpgc.chess.backend.application.port.in.PlayGameUseCase;
import software.ulpgc.chess.backend.application.port.in.PlayGameUseCase.MoveCommand;
import software.ulpgc.chess.backend.application.port.in.RoomChatUseCase;
import software.ulpgc.chess.backend.application.port.in.RoomPresenceUseCase;
import software.ulpgc.chess.backend.domain.exception.InvalidInputException;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.room.Room;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public final class RoomController {
    private final ManageRoomsUseCase rooms;
    private final PlayGameUseCase games;
    private final RoomChatUseCase chat;
    private final RoomPresenceUseCase presence;
    private final RoomMapper mapper = new RoomMapper();

    public RoomController(ManageRoomsUseCase rooms, PlayGameUseCase games, RoomChatUseCase chat,
                          RoomPresenceUseCase presence) {
        this.rooms = rooms;
        this.games = games;
        this.chat = chat;
        this.presence = presence;
    }

    public void registerRoutes(Router router) {
        router.get("/api/health", this::health)
                .get("/api/rooms", this::listRooms)
                .post("/api/rooms", this::createRoom)
                .get("/api/rooms/{code}", this::getRoom)
                .post("/api/rooms/{code}/join", this::joinRoom)
                .get("/api/rooms/{code}/moves", this::history)
                .post("/api/rooms/{code}/moves", this::move)
                .get("/api/rooms/{code}/legal-moves", this::legalMoves)
                .post("/api/rooms/{code}/resign", this::resign)
                .post("/api/rooms/{code}/chat", this::sendMessage);
    }

    private ApiResponse health(ApiRequest request) {
        return ApiResponse.ok(Map.of("status", "ok"));
    }

    private ApiResponse listRooms(ApiRequest request) {
        return ApiResponse.ok(rooms.listPublicRooms().stream().map(mapper::toSummary).toList());
    }

    private ApiResponse createRoom(ApiRequest request) throws IOException {
        Requests.CreateRoom body = request.body(Requests.CreateRoom.class);
        Room room = rooms.createRoom(new CreateRoomCommand(
                required(body.playerName(), "playerName"), Boolean.TRUE.equals(body.privateRoom())));
        return ApiResponse.created(view(room));
    }

    private ApiResponse getRoom(ApiRequest request) {
        return ApiResponse.ok(view(rooms.findRoom(request.pathParam("code"))));
    }

    private ApiResponse joinRoom(ApiRequest request) throws IOException {
        Requests.PlayerAction body = request.body(Requests.PlayerAction.class);
        Room room = rooms.joinRoom(new JoinRoomCommand(request.pathParam("code"), required(body.playerName(), "playerName")));
        return ApiResponse.ok(view(room));
    }

    private ApiResponse history(ApiRequest request) {
        return ApiResponse.ok(mapper.toHistory(rooms.findRoom(request.pathParam("code"))));
    }

    private ApiResponse move(ApiRequest request) throws IOException {
        Requests.PlayMove body = request.body(Requests.PlayMove.class);
        Room room = games.move(new MoveCommand(
                request.pathParam("code"),
                required(body.playerName(), "playerName"),
                required(body.from(), "from"),
                required(body.to(), "to"),
                body.promotion()));
        return ApiResponse.ok(view(room));
    }

    private ApiResponse legalMoves(ApiRequest request) {
        String from = required(request.queryParam("from"), "from");
        List<Move> moves = games.legalMoves(request.pathParam("code"), required(request.queryParam("player"), "player"), from);
        List<String> destinations = moves.stream().map(move -> move.to().name()).distinct().toList();
        return ApiResponse.ok(new LegalMovesDto(from.trim().toLowerCase(), destinations));
    }

    private ApiResponse resign(ApiRequest request) throws IOException {
        Requests.PlayerAction body = request.body(Requests.PlayerAction.class);
        return ApiResponse.ok(view(games.resign(request.pathParam("code"), required(body.playerName(), "playerName"))));
    }

    private ApiResponse sendMessage(ApiRequest request) throws IOException {
        Requests.SendMessage body = request.body(Requests.SendMessage.class);
        Room room = chat.sendMessage(request.pathParam("code"), required(body.author(), "author"), required(body.text(), "text"));
        return ApiResponse.ok(view(room));
    }

    private RoomDto view(Room room) {
        return mapper.toDto(room, presence.presenceIn(room));
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException("Falta el campo obligatorio '" + field + "'.");
        }
        return value;
    }
}
