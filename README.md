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
- Pruebas JUnit 5: *perft* contra posiciones de referencia, casos de uso con dobles de prueba y un
  contrato común que cumplen los dos repositorios.

## Compilar y probar

Requisitos: JDK 21 y Maven 3.9 o superior.

```bash
mvn test
```
