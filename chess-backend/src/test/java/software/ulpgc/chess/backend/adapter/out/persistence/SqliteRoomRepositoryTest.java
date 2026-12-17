package software.ulpgc.chess.backend.adapter.out.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.backend.application.port.out.RoomRepository;
import software.ulpgc.chess.backend.domain.model.Move;
import software.ulpgc.chess.backend.domain.room.Room;
import software.ulpgc.chess.backend.domain.room.RoomCode;
import software.ulpgc.chess.backend.domain.room.Visibility;

import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SqliteRoomRepositoryTest extends RoomRepositoryContract {
    @TempDir
    Path folder;
    private Path database;
    private SqliteRoomRepository repository;

    @BeforeEach
    void setUp() {
        database = folder.resolve("nested/chess.db");
        repository = new SqliteRoomRepository(database);
    }

    @Override
    RoomRepository repository() {
        return repository;
    }

    @Test
    void games_survive_a_backend_restart() {
        Room room = Room.open(RoomCode.of("KEEP01"), "Ana", Visibility.PUBLIC, T0);
        room.join("Luis");
        room.play("Ana", Move.of("d2", "d4"), T0);
        repository.save(room);

        SqliteRoomRepository afterRestart = new SqliteRoomRepository(database);

        assertEquals(room.game().position(), afterRestart.findByCode(room.code()).orElseThrow().game().position());
    }

    @Test
    void the_history_can_be_queried_with_plain_sql() throws Exception {
        Room room = Room.open(RoomCode.of("SQL001"), "Ana", Visibility.PUBLIC, T0);
        room.join("Luis");
        room.play("Ana", Move.of("e2", "e4"), T0);
        repository.save(room);

        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + database);
             var query = connection.createStatement();
             ResultSet row = query.executeQuery(
                     "SELECT r.status, m.player, m.notation FROM rooms r JOIN moves m ON m.room_code = r.code")) {
            row.next();
            assertEquals("IN_PROGRESS", row.getString("status"));
            assertEquals("Ana", row.getString("player"));
            assertEquals("e2-e4", row.getString("notation"));
        }
    }
}
