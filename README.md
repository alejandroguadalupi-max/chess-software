# chess-software

Sistema de salas para jugar al ajedrez (Ingeniería de Software II, EII - ULPGC).

> Proyecto en construcción. Este README se completará al cerrar la entrega con la ejecución,
> la arquitectura, el contrato de comunicación, las capturas y la verificación.

## Estado actual

- Proyecto Maven multimódulo. Por ahora contiene el módulo `chess-backend`.
- Modelo de dominio del ajedrez (`software.ulpgc.chess.backend.domain`):
  - `model`: casillas, piezas, tablero, movimientos y posición inmutables.
  - `rules`: reglas completas del ajedrez con una estrategia por tipo de pieza.
  - `notation`: lectura y escritura FEN y notación algebraica larga.
  - `room`: salas, jugadores, partida, historial de jugadas y chat.
- Capa de aplicación (`software.ulpgc.chess.backend.application`):
  - Puertos de entrada (`port.in`): `ManageRoomsUseCase`, `PlayGameUseCase`, `RoomChatUseCase`, `RoomPresenceUseCase`.
  - Puertos de salida (`port.out`): `RoomRepository`, `RoomEventPublisher`, `RoomCodeGenerator`.
  - Servicios que implementan los casos de uso con inyección de dependencias y `Clock` inyectado.
- Adaptadores de salida: `SqliteRoomRepository`, `InMemoryRoomRepository` y `RandomRoomCodeGenerator`.
- Adaptadores de entrada HTTP (`adapter.in.http`): servidor `HttpServer` del JDK, `Router` con rutas registradas
  (patrón Command), `RoomController`, DTOs con Gson y `ErrorMapper` que traduce cada error de dominio a un código HTTP.
- Eventos en tiempo real con Server-Sent Events (`EventStreamController` + `RoomEventBroadcaster`).
- Arranque del backend: `ChessBackendMain` con configuración por variables de entorno (`CHESS_PORT`, `CHESS_STORAGE`, `CHESS_DB`).
- Pruebas JUnit 5: *perft* contra posiciones de referencia, casos de uso con dobles de prueba y un
  contrato común que cumplen los dos repositorios y pruebas de integración HTTP contra el backend real.

## Compilar y probar

Requisitos: JDK 21 y Maven 3.9 o superior.

```bash
mvn test
mvn -pl chess-backend compile exec:java
```
