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
- Pruebas JUnit 5, incluidas pruebas *perft* contra posiciones de referencia.

## Compilar y probar

Requisitos: JDK 21 y Maven 3.9 o superior.

```bash
mvn test
```
