package software.ulpgc.chess.backend.adapter.out.persistence;

import software.ulpgc.chess.backend.application.port.out.RoomRepository;
import software.ulpgc.chess.backend.domain.model.Color;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.model.Outcome;
import software.ulpgc.chess.backend.domain.notation.Fen;
import software.ulpgc.chess.backend.domain.room.ChatMessage;
import software.ulpgc.chess.backend.domain.room.MoveRecord;
import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;
import software.ulpgc.chess.backend.domain.room.RoomSnapshot;
import software.ulpgc.chess.backend.domain.room.Visibility;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador de persistencia con SQLite. Es la única clase que conoce SQL; hacia dentro solo
 * entrega objetos de dominio (nunca un ResultSet).
 *
 * <p>Tablas: {@code rooms} (una fila por sala, con estado y resultado para poder consultarlos con SQL),
 * {@code moves} (historial, solo se añaden filas) y {@code chat_messages}. Todas las escrituras
 * de una sala se hacen en una única transacción.</p>
 */
public final class SqliteRoomRepository implements RoomRepository {
    private static final String[] SCHEMA = {
            """
            CREATE TABLE IF NOT EXISTS rooms (
                code           TEXT PRIMARY KEY,
                visibility     TEXT NOT NULL,
                created_at     TEXT NOT NULL,
                white_player   TEXT NOT NULL,
                black_player   TEXT,
                status         TEXT NOT NULL,
                winner         TEXT,
                result_reason  TEXT,
                current_fen    TEXT NOT NULL,
                move_count     INTEGER NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS moves (
                room_code    TEXT NOT NULL REFERENCES rooms(code) ON DELETE CASCADE,
                number       INTEGER NOT NULL,
                player       TEXT NOT NULL,
                color        TEXT NOT NULL,
                from_square  TEXT NOT NULL,
                to_square    TEXT NOT NULL,
                promotion    TEXT,
                piece        TEXT NOT NULL,
                captured     TEXT,
                notation     TEXT NOT NULL,
                fen_after    TEXT NOT NULL,
                played_at    TEXT NOT NULL,
                PRIMARY KEY (room_code, number)
            )""",
            """
            CREATE TABLE IF NOT EXISTS chat_messages (
                room_code  TEXT NOT NULL REFERENCES rooms(code) ON DELETE CASCADE,
                position   INTEGER NOT NULL,
                author     TEXT NOT NULL,
                text       TEXT NOT NULL,
                sent_at    TEXT NOT NULL,
                PRIMARY KEY (room_code, position)
            )""",
            "CREATE INDEX IF NOT EXISTS idx_rooms_created_at ON rooms(created_at DESC)"
    };

    private final String url;

    public SqliteRoomRepository(Path databaseFile) {
        Path file = databaseFile.toAbsolutePath().normalize();
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
        } catch (IOException exception) {
            throw new UncheckedIOException("No se puede crear la carpeta de la base de datos: " + file.getParent(), exception);
        }
        this.url = "jdbc:sqlite:" + file;
        createSchema();
    }

    @Override
    public void save(Room room) {
        inTransaction(connection -> {
            upsertRoom(connection, room);
            appendNewMoves(connection, room);
            replaceChat(connection, room);
        });
    }

    @Override
    public Optional<Room> findByCode(RoomCode code) {
        try (Connection connection = connect()) {
            return readRoom(connection, code);
        } catch (SQLException exception) {
            throw failure("leer la sala " + code, exception);
        }
    }

    @Override
    public boolean exists(RoomCode code) {
        try (Connection connection = connect();
             PreparedStatement query = connection.prepareStatement("SELECT 1 FROM rooms WHERE code = ?")) {
            query.setString(1, code.value());
            try (ResultSet row = query.executeQuery()) {
                return row.next();
            }
        } catch (SQLException exception) {
            throw failure("comprobar la sala " + code, exception);
        }
    }

    @Override
    public List<Room> findAll() {
        try (Connection connection = connect();
             Statement query = connection.createStatement();
             ResultSet rows = query.executeQuery("SELECT code FROM rooms ORDER BY created_at DESC")) {
            List<RoomCode> codes = new ArrayList<>();
            while (rows.next()) codes.add(new RoomCode(rows.getString("code")));
            List<Room> rooms = new ArrayList<>();
            for (RoomCode code : codes) readRoom(connection, code).ifPresent(rooms::add);
            return rooms;
        } catch (SQLException exception) {
            throw failure("listar las salas", exception);
        }
    }

    private void upsertRoom(Connection connection, Room room) throws SQLException {
        Optional<Outcome> outcome = room.game().outcome();
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO rooms(code, visibility, created_at, white_player, black_player, status,
                                  winner, result_reason, current_fen, move_count)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(code) DO UPDATE SET
                    black_player = excluded.black_player, status = excluded.status,
                    winner = excluded.winner, result_reason = excluded.result_reason,
                    current_fen = excluded.current_fen, move_count = excluded.move_count""")) {
            statement.setString(1, room.code().value());
            statement.setString(2, room.visibility().name());
            statement.setString(3, room.createdAt().toString());
            statement.setString(4, room.white().name());
            statement.setString(5, room.black().map(player -> player.name()).orElse(null));
            statement.setString(6, room.status().name());
            statement.setString(7, outcome.flatMap(Outcome::winnerColor).map(Color::name).orElse(null));
            statement.setString(8, outcome.map(result -> result.reason().name()).orElse(null));
            statement.setString(9, Fen.format(room.game().position()));
            statement.setInt(10, room.game().moves().size());
            statement.executeUpdate();
        }
    }

    /** El historial es de solo añadir: las jugadas ya registradas no se reescriben. */
    private void appendNewMoves(Connection connection, Room room) throws SQLException {
        int stored;
        try (PreparedStatement count = connection.prepareStatement("SELECT COUNT(*) FROM moves WHERE room_code = ?")) {
            count.setString(1, room.code().value());
            try (ResultSet row = count.executeQuery()) {
                stored = row.next() ? row.getInt(1) : 0;
            }
        }
        List<MoveRecord> moves = room.game().moves();
        try (PreparedStatement insert = connection.prepareStatement("""
                INSERT INTO moves(room_code, number, player, color, from_square, to_square, promotion,
                                  piece, captured, notation, fen_after, played_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""")) {
            for (MoveRecord move : moves.subList(stored, moves.size())) {
                insert.setString(1, room.code().value());
                insert.setInt(2, move.number());
                insert.setString(3, move.player());
                insert.setString(4, move.color().name());
                insert.setString(5, move.move().from().name());
                insert.setString(6, move.move().to().name());
                insert.setString(7, move.move().promotionPiece().map(type -> String.valueOf(type.symbol())).orElse(null));
                insert.setString(8, move.piece().toString());
                insert.setString(9, move.capturedPiece().map(Object::toString).orElse(null));
                insert.setString(10, move.notation());
                insert.setString(11, Fen.format(move.positionAfter()));
                insert.setString(12, move.playedAt().toString());
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private void replaceChat(Connection connection, Room room) throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement("DELETE FROM chat_messages WHERE room_code = ?")) {
            delete.setString(1, room.code().value());
            delete.executeUpdate();
        }
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO chat_messages(room_code, position, author, text, sent_at) VALUES (?, ?, ?, ?, ?)")) {
            int position = 0;
            for (ChatMessage message : room.chat()) {
                insert.setString(1, room.code().value());
                insert.setInt(2, position++);
                insert.setString(3, message.author());
                insert.setString(4, message.text());
                insert.setString(5, message.sentAt().toString());
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private Optional<Room> readRoom(Connection connection, RoomCode code) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement("SELECT * FROM rooms WHERE code = ?")) {
            query.setString(1, code.value());
            try (ResultSet row = query.executeQuery()) {
                if (!row.next()) return Optional.empty();
                String reason = row.getString("result_reason");
                Color resignedBy = Outcome.Reason.RESIGNATION.name().equals(reason)
                        ? Color.valueOf(row.getString("winner")).opposite() : null;
                RoomSnapshot snapshot = new RoomSnapshot(
                        code,
                        Visibility.valueOf(row.getString("visibility")),
                        Instant.parse(row.getString("created_at")),
                        row.getString("white_player"),
                        row.getString("black_player"),
                        readMoves(connection, code),
                        resignedBy,
                        readChat(connection, code));
                return Optional.of(Room.restore(snapshot));
            }
        }
    }

    private List<RoomSnapshot.PlayedMove> readMoves(Connection connection, RoomCode code) throws SQLException {
        List<RoomSnapshot.PlayedMove> moves = new ArrayList<>();
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT from_square, to_square, promotion, played_at FROM moves WHERE room_code = ? ORDER BY number")) {
            query.setString(1, code.value());
            try (ResultSet rows = query.executeQuery()) {
                while (rows.next()) {
                    moves.add(new RoomSnapshot.PlayedMove(
                            Move.parse(rows.getString("from_square"), rows.getString("to_square"), rows.getString("promotion")),
                            Instant.parse(rows.getString("played_at"))));
                }
            }
        }
        return moves;
    }

    private List<ChatMessage> readChat(Connection connection, RoomCode code) throws SQLException {
        List<ChatMessage> chat = new ArrayList<>();
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT author, text, sent_at FROM chat_messages WHERE room_code = ? ORDER BY position")) {
            query.setString(1, code.value());
            try (ResultSet rows = query.executeQuery()) {
                while (rows.next()) {
                    chat.add(new ChatMessage(rows.getString("author"), rows.getString("text"),
                            Instant.parse(rows.getString("sent_at"))));
                }
            }
        }
        return chat;
    }

    private void createSchema() {
        inTransaction(connection -> {
            try (Statement statement = connection.createStatement()) {
                for (String ddl : SCHEMA) statement.executeUpdate(ddl);
            }
        });
    }

    private Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement pragma = connection.createStatement()) {
            pragma.execute("PRAGMA foreign_keys = ON");
            pragma.execute("PRAGMA busy_timeout = 5000");
        }
        return connection;
    }

    private void inTransaction(SqlWork work) {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                work.run(connection);
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw failure("guardar en la base de datos", exception);
        }
    }

    private IllegalStateException failure(String action, SQLException cause) {
        return new IllegalStateException("Error de SQLite al " + action + ".", cause);
    }

    @FunctionalInterface
    private interface SqlWork {
        void run(Connection connection) throws SQLException;
    }
}
