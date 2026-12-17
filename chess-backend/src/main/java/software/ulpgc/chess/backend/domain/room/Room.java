package software.ulpgc.chess.backend.domain.room;

import software.ulpgc.chess.backend.domain.exception.ChessException;
import software.ulpgc.chess.backend.domain.exception.GameNotStartedException;
import software.ulpgc.chess.backend.domain.exception.InvalidInputException;
import software.ulpgc.chess.backend.domain.exception.NotAParticipantException;
import software.ulpgc.chess.backend.domain.exception.NotYourTurnException;
import software.ulpgc.chess.backend.domain.exception.RoomFullException;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Outcome;
import software.ulpgc.chess.backend.domain.model.Square;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Raíz del agregado: una sala con dos puestos de jugador, su partida y su chat.
 * Toda regla que relaciona usuarios con la partida (turnos, quién puede mover o abandonar) vive aquí.
 */
public final class Room {
    public static final int MAX_CHAT_MESSAGES = 200;

    private final RoomCode code;
    private final Visibility visibility;
    private final Instant createdAt;
    private final Player white;
    private final Game game;
    private final List<ChatMessage> chat = new ArrayList<>();
    private Player black;

    private Room(RoomCode code, Visibility visibility, Instant createdAt, Player white, Game game) {
        this.code = Objects.requireNonNull(code, "code");
        this.visibility = Objects.requireNonNull(visibility, "visibility");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.white = white;
        this.game = game;
    }

    /** Quien crea la sala juega con blancas. */
    public static Room open(RoomCode code, String creatorName, Visibility visibility, Instant createdAt) {
        return new Room(code, visibility, createdAt, new Player(creatorName, Color.WHITE), new Game());
    }

    public void join(String playerName) {
        String name = Player.normalizeName(playerName);
        if (black != null) throw new RoomFullException(code.value());
        if (white.isNamed(name)) {
            throw new InvalidInputException("Ya hay un jugador llamado " + white.name() + " en la sala. Elige otro nombre.");
        }
        black = new Player(name, Color.BLACK);
    }

    public MoveRecord play(String playerName, Move move, Instant playedAt) {
        Player player = participant(playerName);
        ensureStarted();
        if (player.color() != game.sideToMove()) throw new NotYourTurnException(player.name());
        return game.play(player.name(), move, playedAt);
    }

    /** Ayuda para la interfaz: si no es tu turno no hay destinos, pero no es un error. */
    public List<Move> legalMovesFor(String playerName, Square from) {
        Player player = participant(playerName);
        ensureStarted();
        return player.color() == game.sideToMove() ? game.legalMovesFrom(from) : List.of();
    }

    public void resign(String playerName) {
        Player player = participant(playerName);
        ensureStarted();
        game.resign(player.color());
    }

    public ChatMessage say(String author, String text, Instant sentAt) {
        ChatMessage message = new ChatMessage(author, text, sentAt);
        chat.add(message);
        if (chat.size() > MAX_CHAT_MESSAGES) chat.removeFirst();
        return message;
    }

    public Role roleOf(String name) {
        if (white.isNamed(name)) return Role.WHITE;
        if (black != null && black.isNamed(name)) return Role.BLACK;
        return Role.SPECTATOR;
    }

    public RoomStatus status() {
        if (black == null) return RoomStatus.WAITING_FOR_OPPONENT;
        return game.isOver() ? RoomStatus.FINISHED : RoomStatus.IN_PROGRESS;
    }

    public RoomCode code() {
        return code;
    }

    public Visibility visibility() {
        return visibility;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Player white() {
        return white;
    }

    public Optional<Player> black() {
        return Optional.ofNullable(black);
    }

    public Game game() {
        return game;
    }

    public List<ChatMessage> chat() {
        return Collections.unmodifiableList(chat);
    }

    public RoomSnapshot toSnapshot() {
        Color resignedBy = game.outcome()
                .filter(outcome -> outcome.reason() == Outcome.Reason.RESIGNATION)
                .flatMap(Outcome::winnerColor)
                .map(Color::opposite)
                .orElse(null);
        List<RoomSnapshot.PlayedMove> played = game.moves().stream()
                .map(record -> new RoomSnapshot.PlayedMove(record.move(), record.playedAt()))
                .toList();
        return new RoomSnapshot(code, visibility, createdAt, white.name(),
                black == null ? null : black.name(), played, resignedBy, chat);
    }

    /** Reconstruye la sala reproduciendo sus jugadas con las mismas reglas con las que se jugaron. */
    public static Room restore(RoomSnapshot snapshot) {
        try {
            Room room = open(snapshot.code(), snapshot.whitePlayer(), snapshot.visibility(), snapshot.createdAt());
            if (snapshot.blackPlayer() != null) room.join(snapshot.blackPlayer());
            for (RoomSnapshot.PlayedMove played : snapshot.moves()) {
                room.play(room.playerOf(room.game.sideToMove()).name(), played.move(), played.playedAt());
            }
            if (snapshot.resignedBy() != null) room.game.resign(snapshot.resignedBy());
            snapshot.chat().forEach(message -> room.say(message.author(), message.text(), message.sentAt()));
            return room;
        } catch (ChessException exception) {
            throw new IllegalStateException("Los datos guardados de la sala " + snapshot.code()
                    + " no son coherentes: " + exception.getMessage(), exception);
        }
    }

    private Player playerOf(Color color) {
        return color == Color.WHITE ? white : black;
    }

    private Player participant(String name) {
        String normalized = Player.normalizeName(name);
        return switch (roleOf(normalized)) {
            case WHITE -> white;
            case BLACK -> black;
            case SPECTATOR -> throw new NotAParticipantException(normalized, code.value());
        };
    }

    private void ensureStarted() {
        if (black == null) throw new GameNotStartedException(code.value());
    }
}
