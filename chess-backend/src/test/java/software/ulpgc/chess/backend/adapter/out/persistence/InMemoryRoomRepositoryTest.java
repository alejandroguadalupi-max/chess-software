package software.ulpgc.chess.backend.adapter.out.persistence;

import software.ulpgc.chess.backend.application.port.out.RoomRepository;

class InMemoryRoomRepositoryTest extends RoomRepositoryContract {
    private final InMemoryRoomRepository repository = new InMemoryRoomRepository();

    @Override
    RoomRepository repository() {
        return repository;
    }
}
