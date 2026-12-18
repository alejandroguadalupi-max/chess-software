# chess-software

Sistema de salas para jugar al ajedrez entre dos personas a través de la red, con espectadores, chat,
actualización en tiempo real e historial de partidas que se puede reproducir jugada a jugada.

Proyecto de Ingeniería de Software II (Escuela de Ingeniería Informática, ULPGC).

![Partida en curso](docs/capturas/02-partida-jaque.png)

## Índice

1. [Objetivo](#1-objetivo)
2. [Cómo compilar y ejecutar](#2-cómo-compilar-y-ejecutar)
3. [Dependencias y configuración](#3-dependencias-y-configuración)
4. [Estructura del repositorio](#4-estructura-del-repositorio)
5. [Arquitectura del sistema](#5-arquitectura-del-sistema)
6. [Arquitectura hexagonal del backend](#6-arquitectura-hexagonal-del-backend)
7. [Arquitectura hexagonal del frontend](#7-arquitectura-hexagonal-del-frontend)
8. [Contrato de comunicación](#8-contrato-de-comunicación)
9. [Modelo de datos y persistencia](#9-modelo-de-datos-y-persistencia)
10. [Mecanismo de conexión entre usuarios](#10-mecanismo-de-conexión-entre-usuarios)
11. [Gestión de errores](#11-gestión-de-errores)
12. [Idea propia](#12-idea-propia)
13. [Patrones y principios de diseño aplicados](#13-patrones-y-principios-de-diseño-aplicados)
14. [Capturas](#14-capturas)
15. [Verificación](#15-verificación)
16. [Limitaciones conocidas](#16-limitaciones-conocidas)

---

## 1. Objetivo

Construir una aplicación cliente-servidor en la que dos usuarios puedan **crear una sala, unirse a ella y jugar
una partida de ajedrez completa**, con las reglas oficiales validadas en el servidor. Cada partida queda
**guardada** (jugadores, jugadas, fecha y estado) y se puede **consultar o reproducir** más tarde.

Requisitos que cubre el proyecto:

| Requisito del enunciado | Dónde se resuelve |
|---|---|
| Crear y unirse a salas | `POST /api/rooms`, `POST /api/rooms/{code}/join`, ventana de salas |
| Jugar una partida | `POST /api/rooms/{code}/moves`, tablero interactivo |
| Reproducir una partida | `GET /api/rooms/{code}/moves`, diálogo *Reproducir* |
| Persistencia de partidas | `SqliteRoomRepository` (tablas `rooms`, `moves`, `chat_messages`) |
| Conexión entre usuarios | Código de sala + eventos en tiempo real (Server-Sent Events) |
| Consultar estado e historial | `GET /api/rooms`, `GET /api/rooms/{code}`, `GET /api/rooms/{code}/moves` |
| Gestión de errores | Excepciones de dominio traducidas a códigos HTTP (`ErrorMapper`) |
| Arquitectura hexagonal | Backend completo y frontend ligero (secciones 6 y 7) |

## 2. Cómo compilar y ejecutar

Requisitos: **JDK 21** y **Maven 3.9 o superior**. Todos los comandos se ejecutan desde la carpeta raíz del
repositorio. No hace falta instalar ninguna base de datos: SQLite viene incluido como dependencia.

**Compilar y pasar todas las pruebas**

```bash
mvn test
```

**1) Arrancar el backend** (se queda escuchando en `http://localhost:8080`)

```bash
mvn -pl chess-backend compile exec:java
```

**2) Arrancar el frontend** (en otra terminal; se puede abrir varias veces, una por jugador)

```bash
mvn -pl chess-frontend compile exec:java
```

**Probar una partida en un solo ordenador:** abre dos frontends, escribe un nombre distinto en cada uno,
crea una sala en el primero y entra con su código desde el segundo.

**Jugar entre dos ordenadores de la misma red:** arranca el backend en uno de ellos y en el otro indica
la dirección del servidor:

```bash
mvn -pl chess-frontend compile exec:java -Dchess.server=http://192.168.1.20:8080
```

También se puede ejecutar desde IntelliJ: `ChessBackendMain` y `ChessFrontendMain` tienen un método `main`.

## 3. Dependencias y configuración

| Dependencia | Versión | Módulo | Uso |
|---|---|---|---|
| JDK (`com.sun.net.httpserver`, `java.net.http`, Swing) | 21 | ambos | Servidor HTTP, cliente HTTP e interfaz gráfica |
| Gson | 2.14.0 | ambos | Conversión entre objetos Java y JSON |
| sqlite-jdbc | 3.54.1.0 | backend | Base de datos embebida en un fichero |
| JUnit Jupiter | 5.12.2 | ambos (test) | Pruebas unitarias y de integración |

Se ha evitado a propósito usar frameworks grandes (Spring, JavaFX…) para que toda la arquitectura sea
visible en el propio código y no quede escondida detrás de anotaciones.

**Configuración del backend** (propiedad `-D` o variable de entorno; la propiedad tiene prioridad):

| Propiedad | Variable de entorno | Valor por defecto | Significado |
|---|---|---|---|
| `chess.port` | `CHESS_PORT` | `8080` | Puerto HTTP del servidor |
| `chess.storage` | `CHESS_STORAGE` | `sqlite` | `sqlite` (persistente) o `memory` (se pierde al cerrar) |
| `chess.db` | `CHESS_DB` | `data/chess.db` | Ruta del fichero de base de datos (relativa a la carpeta de ejecución) |

**Configuración del frontend:**

| Propiedad | Variable de entorno | Valor por defecto |
|---|---|---|
| `chess.server` | `CHESS_SERVER_URL` | `http://localhost:8080` |

Ejemplo: `mvn -pl chess-backend compile exec:java -Dchess.port=9090 -Dchess.storage=memory`

La carpeta `data/` y los ficheros `*.db` están en `.gitignore`: la base de datos se crea sola al arrancar y
nunca se sube al repositorio.

## 4. Estructura del repositorio

```text
chess-software/
├── pom.xml                         POM padre (versiones comunes y los dos módulos)
├── chess-backend/                  Servidor: reglas, salas, persistencia y API HTTP
│   └── src/main/java/software/ulpgc/chess/backend/
│       ├── domain/                 Núcleo: no depende de nada externo
│       │   ├── model/              Casilla, pieza, tablero, movimiento, posición…
│       │   ├── rules/              Reglas del ajedrez (una estrategia por pieza)
│       │   ├── notation/           FEN y notación algebraica larga
│       │   ├── room/               Sala, partida, jugadores, chat, historial
│       │   └── exception/          Errores de dominio
│       ├── application/            Casos de uso
│       │   ├── port/in/            Puertos de entrada (lo que el sistema ofrece)
│       │   ├── port/out/           Puertos de salida (lo que el sistema necesita)
│       │   └── *Service.java       Implementación de los casos de uso
│       ├── adapter/
│       │   ├── in/http/            Adaptador de entrada: API REST + eventos SSE
│       │   └── out/                Adaptadores de salida: SQLite, memoria, códigos, eventos
│       ├── BackendConfig.java      Lectura de la configuración
│       ├── ChessBackend.java       Raíz de composición: crea y conecta todas las piezas
│       └── ChessBackendMain.java   Punto de entrada
├── chess-frontend/                 Cliente de escritorio (Swing)
│   └── src/main/java/software/ulpgc/chess/frontend/
│       ├── model/                  Vista de la sala tal y como llega del servidor
│       ├── application/            Lógica de la interfaz (LobbyService, GameSession)
│       │   └── port/ChessServer    Puerto hacia el servidor
│       ├── adapter/http/           Adaptador HTTP + escucha de eventos
│       ├── ui/                     Ventanas Swing (adaptador de entrada)
│       └── ChessFrontendMain.java  Punto de entrada
└── docs/capturas/                  Capturas de la aplicación
```

Los dos módulos son **independientes**: el frontend no importa ninguna clase del backend. Lo único que
comparten es el contrato JSON de la sección 8.

## 5. Arquitectura del sistema

```mermaid
flowchart LR
    subgraph C1["Ordenador del jugador 1"]
        F1["chess-frontend<br/>(Swing)"]
    end
    subgraph C2["Ordenador del jugador 2 / espectador"]
        F2["chess-frontend<br/>(Swing)"]
    end
    subgraph S["Servidor"]
        B["chess-backend<br/>API REST + SSE"]
        DB[("SQLite<br/>data/chess.db")]
    end
    F1 -- "HTTP + JSON<br/>(peticiones)" --> B
    F2 -- "HTTP + JSON<br/>(peticiones)" --> B
    B -. "eventos SSE<br/>(tiempo real)" .-> F1
    B -. "eventos SSE<br/>(tiempo real)" .-> F2
    B -- JDBC --> DB
```

- **El backend es la única fuente de verdad.** Valida cada jugada con las reglas completas del ajedrez
  (jaque, enroque, captura al paso, promoción, tablas…). El cliente nunca decide si una jugada es legal.
- **El frontend** muestra el estado que recibe y envía las acciones del usuario.
- **Las peticiones** (crear sala, mover, chatear…) van por HTTP con cuerpo JSON.
- **Los avisos** («ha cambiado algo en la sala») llegan por un canal abierto de Server-Sent Events, así
  que la pantalla del rival se actualiza al instante sin que tenga que preguntar continuamente.

Flujo de una jugada:

```mermaid
sequenceDiagram
    actor Ana as Ana (blancas)
    participant FA as Frontend de Ana
    participant B as Backend
    participant DB as SQLite
    participant FL as Frontend de Luis
    Ana->>FA: clic en e2
    FA->>B: GET /api/rooms/ABC123/legal-moves?player=Ana&from=e2
    B-->>FA: {"from":"e2","destinations":["e3","e4"]}
    Ana->>FA: clic en e4
    FA->>B: POST /api/rooms/ABC123/moves {"playerName":"Ana","from":"e2","to":"e4"}
    B->>B: valida turno y legalidad (ChessRules)
    B->>DB: guarda la jugada
    B-->>FA: 200 + estado nuevo de la sala
    B-)FL: event: MOVE_PLAYED
    FL->>B: GET /api/rooms/ABC123
    B-->>FL: estado nuevo de la sala
```

## 6. Arquitectura hexagonal del backend

```mermaid
flowchart LR
    subgraph IN["Adaptadores de entrada"]
        RC["RoomController"]
        ES["EventStreamController"]
    end
    subgraph APP["Aplicación"]
        direction TB
        PIN["Puertos de entrada<br/>ManageRoomsUseCase<br/>PlayGameUseCase<br/>RoomChatUseCase<br/>RoomPresenceUseCase"]
        SRV["RoomService · GameService<br/>ChatService · PresenceService"]
        POUT["Puertos de salida<br/>RoomRepository<br/>RoomEventPublisher<br/>RoomCodeGenerator"]
        PIN --> SRV --> POUT
    end
    subgraph DOM["Dominio"]
        D["Room · Game · ChessRules<br/>Position · Board · Move…"]
    end
    subgraph OUT["Adaptadores de salida"]
        SQL["SqliteRoomRepository"]
        MEM["InMemoryRoomRepository"]
        BC["RoomEventBroadcaster"]
        RG["RandomRoomCodeGenerator"]
    end
    RC --> PIN
    ES --> PIN
    SRV --> D
    SQL -. implementa .-> POUT
    MEM -. implementa .-> POUT
    BC -. implementa .-> POUT
    RG -. implementa .-> POUT
```

Las dependencias siempre apuntan **hacia dentro**:

- **Dominio** (`domain`): las reglas del ajedrez y el concepto de sala. Es Java puro: no sabe que existen
  HTTP, JSON ni bases de datos. Por eso se puede probar sin arrancar nada.
- **Aplicación** (`application`): los casos de uso. Cada servicio recibe sus dependencias por el
  constructor y solo conoce **interfaces** (puertos), nunca clases concretas de infraestructura.
  - *Puertos de entrada*: lo que el sistema ofrece (`createRoom`, `joinRoom`, `move`, `resign`, `sendMessage`…).
  - *Puertos de salida*: lo que el sistema necesita del exterior (guardar salas, avisar de eventos, generar códigos).
- **Adaptadores** (`adapter`): traducen entre el exterior y los puertos.
  - Entrada: `RoomController` convierte una petición HTTP en una llamada a un caso de uso y el resultado en JSON.
  - Salida: `SqliteRoomRepository` e `InMemoryRoomRepository` implementan el mismo `RoomRepository`;
    `RoomEventBroadcaster` implementa `RoomEventPublisher` enviando eventos SSE.
- **Raíz de composición** (`ChessBackend`): el único sitio donde se eligen las clases concretas y se
  conectan entre sí. Cambiar SQLite por memoria es cambiar una línea (o la opción `chess.storage`).

**Ejemplo de por qué sirve:** `GameService` no sabe si las salas se guardan en SQLite, en memoria o en otro
sitio. En las pruebas se le pasa un repositorio en memoria, un reloj fijo y un publicador de eventos falso,
y se comprueba la lógica sin red ni ficheros.

## 7. Arquitectura hexagonal del frontend

```mermaid
flowchart LR
    UI["ui<br/>LobbyWindow · GameWindow<br/>BoardPanel · ReplayDialog"] --> APPF["application<br/>LobbyService · GameSession"]
    APPF --> PORT["port<br/>ChessServer (interfaz)"]
    HTTP["adapter/http<br/>HttpChessServer · EventStream"] -. implementa .-> PORT
    FAKE["FakeChessServer<br/>(solo en tests)"] -. implementa .-> PORT
    HTTP -- "HTTP + SSE" --> BACK[("chess-backend")]
```

- **`ui` (adaptador de entrada):** ventanas Swing. Solo pintan y recogen clics; no saben nada de HTTP.
- **`application`:** la lógica de la interfaz.
  - `LobbyService` crea salas, se une a ellas o entra como espectador. Por ejemplo, si la sala espera
    rival y tú no estás en ella, te une; si ya estás, te devuelve tu partida.
  - `GameSession` decide qué pasa al pulsar una casilla (seleccionar, mostrar destinos, mover, pedir la
    pieza de promoción) y avisa a la ventana cuando la sala cambia (patrón Observer).
- **`port/ChessServer`:** interfaz con todo lo que el cliente necesita del servidor.
- **`adapter/http` (adaptador de salida):** `HttpChessServer` implementa `ChessServer` con el cliente HTTP
  de Java y Gson; `EventStream` mantiene abierta la conexión SSE y se reconecta sola si se corta.

Gracias al puerto, `GameSession` se prueba con un `FakeChessServer` en memoria: los tests comprueban la
lógica de los clics sin servidor real. Si mañana se cambiara HTTP por WebSockets, solo cambiaría
`adapter/http`.

## 8. Contrato de comunicación

API REST con JSON en UTF-8. Las respuestas con error siempre tienen la forma
`{"status": 422, "error": "Movimiento ilegal: e2 → e5."}`.

| Método | Ruta | Cuerpo | Respuesta |
|---|---|---|---|
| GET | `/api/health` | — | `{"status":"ok"}` |
| GET | `/api/rooms` | — | Lista de salas públicas (`RoomSummary`), las más nuevas primero |
| POST | `/api/rooms` | `{"playerName":"Ana","privateRoom":false}` | **201** + sala creada (`Room`). El creador juega con blancas |
| GET | `/api/rooms/{code}` | — | Estado completo de la sala (`Room`) |
| POST | `/api/rooms/{code}/join` | `{"playerName":"Luis"}` | Sala con el segundo jugador (negras) |
| POST | `/api/rooms/{code}/moves` | `{"playerName":"Ana","from":"e2","to":"e4","promotion":null}` | Sala tras la jugada |
| GET | `/api/rooms/{code}/moves` | — | Historial: `{"code","status","result","moves":[Move]}` |
| GET | `/api/rooms/{code}/legal-moves?player=Ana&from=e2` | — | `{"from":"e2","destinations":["e3","e4"]}` |
| POST | `/api/rooms/{code}/resign` | `{"playerName":"Ana"}` | Sala terminada por abandono |
| POST | `/api/rooms/{code}/chat` | `{"author":"Ana","text":"¡Suerte!"}` | Sala con el mensaje añadido |
| GET | `/api/rooms/{code}/events?viewer=Ana` | — | Flujo `text/event-stream` (ver abajo) |

`promotion` es opcional: `"Q"`, `"R"`, `"B"` o `"N"`. Si un peón llega a la última fila sin indicarla, se corona dama.

**Objeto `Room`** (resumido):

```json
{
  "code": "ABC123",
  "visibility": "PUBLIC",
  "status": "IN_PROGRESS",
  "createdAt": "2026-12-17T20:31:00Z",
  "whitePlayer": "Ana",
  "blackPlayer": "Luis",
  "turn": "BLACK",
  "inCheck": false,
  "result": null,
  "fen": "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
  "board": "rnbqkbnrpppppppp....................P...........PPPP.PPPRNBQKBNR",
  "presence": { "whiteOnline": true, "blackOnline": true, "spectators": 1 },
  "moves": [
    { "number": 1, "player": "Ana", "color": "WHITE", "from": "e2", "to": "e4", "promotion": null,
      "piece": "P", "captured": null, "notation": "e2-e4", "fenAfter": "…", "boardAfter": "…",
      "playedAt": "2026-12-17T20:31:05Z" }
  ],
  "chat": [ { "author": "Ana", "text": "¡Suerte!", "sentAt": "2026-12-17T20:31:10Z" } ]
}
```

- `status`: `WAITING_FOR_OPPONENT`, `IN_PROGRESS` o `FINISHED`.
- `result`: `null` mientras se juega; al terminar, `{"winner":"WHITE"|"BLACK"|null,"reason":…}` con
  `reason` = `CHECKMATE`, `RESIGNATION`, `STALEMATE`, `INSUFFICIENT_MATERIAL`, `SEVENTY_FIVE_MOVE_RULE` o
  `FIVEFOLD_REPETITION` (`winner` es `null` en tablas).
- `board`: 64 caracteres de a8 a h1 (mayúsculas blancas, minúsculas negras, `.` vacía). Se envía además
  del FEN para que el cliente pueda pintar el tablero sin tener que interpretar FEN.
- `boardAfter` de cada jugada permite reproducir la partida sin recalcular nada en el cliente.

**Eventos en tiempo real (SSE):**

```text
event: MOVE_PLAYED
data: ABC123

: ping
```

Tipos: `PLAYER_JOINED`, `MOVE_PLAYED`, `GAME_FINISHED`, `CHAT_MESSAGE`, `PRESENCE_CHANGED`. El evento solo
dice *qué* ha cambiado; el cliente pide después el estado con `GET /api/rooms/{code}`. Así el estado
completo tiene un único formato y un único endpoint. Cada 5 segundos se envía un comentario `: ping`
para detectar conexiones caídas.

## 9. Modelo de datos y persistencia

```mermaid
erDiagram
    rooms ||--o{ moves : "tiene"
    rooms ||--o{ chat_messages : "tiene"
    rooms {
        TEXT code PK
        TEXT visibility
        TEXT created_at
        TEXT white_player
        TEXT black_player
        TEXT status
        TEXT winner
        TEXT result_reason
        TEXT current_fen
        INTEGER move_count
    }
    moves {
        TEXT room_code PK, FK
        INTEGER number PK
        TEXT player
        TEXT color
        TEXT from_square
        TEXT to_square
        TEXT promotion
        TEXT piece
        TEXT captured
        TEXT notation
        TEXT fen_after
        TEXT played_at
    }
    chat_messages {
        TEXT room_code PK, FK
        INTEGER position PK
        TEXT author
        TEXT text
        TEXT sent_at
    }
```

- **`rooms`**: una fila por partida con su identificador (`code`), los jugadores, la fecha de creación, el
  estado, el resultado y la posición actual en FEN. Sirve para listar salas sin leer todas las jugadas.
- **`moves`**: una fila por jugada (quién, desde dónde, hacia dónde, pieza, captura, notación, FEN posterior
  y hora). Solo se **añaden** filas nuevas: el historial nunca se reescribe.
- **`chat_messages`**: los mensajes del chat de cada sala.

**Cómo se recupera una sala:** el repositorio lee la sala, sus jugadas y su chat y construye un
`RoomSnapshot`. Después `Room.restore` **vuelve a jugar todas las jugadas con las reglas**. Así una sala
cargada de la base de datos es exactamente igual que la original (turno, derechos de enroque, repeticiones…),
y si alguien modificara la base de datos con una jugada imposible se detectaría al cargarla.

Detalles: cada guardado va en una **transacción**, todas las consultas usan `PreparedStatement` (sin riesgo
de inyección SQL), las claves foráneas están activadas y hay un índice por fecha para listar las salas recientes.

Se puede consultar la base de datos directamente, por ejemplo:

```sql
SELECT code, white_player, black_player, status, move_count FROM rooms ORDER BY created_at DESC;
SELECT number, player, notation, played_at FROM moves WHERE room_code = 'ABC123' ORDER BY number;
```

`InMemoryRoomRepository` implementa el mismo puerto guardando las salas en un mapa. Los dos repositorios
pasan **la misma batería de pruebas** (`RoomRepositoryContract`), lo que garantiza que son intercambiables.

## 10. Mecanismo de conexión entre usuarios

1. **Ana** escribe su nombre y pulsa *Crear sala*. El servidor genera un **código de 6 caracteres**
   (por ejemplo `7CFXEZ`) con `SecureRandom`, sin caracteres que se confundan (`0/O`, `1/I/L`). Ana juega con blancas.
2. Ana pasa el código a **Luis** (botón *Copiar código*). Si la sala es pública, Luis también la ve en la lista.
3. Luis escribe su nombre y entra con el código: se convierte en el jugador de negras y la partida empieza.
4. Cualquier otra persona que entre en una sala llena lo hace como **espectador**: ve la partida y el chat
   en directo, pero no puede mover.
5. Al abrir la sala, cada cliente abre una conexión de **eventos SSE**. Por esa conexión el servidor avisa
   al instante de jugadas, mensajes, entradas y desconexiones.
6. **Presencia:** el servidor cuenta las conexiones abiertas de cada sala. Si un jugador cierra la ventana
   o pierde la red, su indicador pasa a `○` en la pantalla del rival. Si vuelve a entrar con el mismo nombre,
   recupera su partida tal y como estaba (también tras reiniciar el servidor, porque está guardada).

Un jugador se identifica por su **nombre dentro de la sala** (sin distinguir mayúsculas). Ver la limitación
correspondiente en la sección 16.

## 11. Gestión de errores

Cada problema es una excepción de dominio con un mensaje en español, y `ErrorMapper` la traduce a un código HTTP:

| Situación | Excepción | HTTP |
|---|---|---|
| Datos incompletos o mal formados (falta un campo, casilla `z9`, JSON roto, nombre vacío) | `InvalidInputException` | 400 |
| Mover en una sala de la que no eres jugador | `NotAParticipantException` | 403 |
| La sala no existe | `RoomNotFoundException` | 404 |
| Sala llena, partida sin empezar o ya terminada, no es tu turno | `RoomFullException`, `GameNotStartedException`, `GameOverException`, `NotYourTurnException` | 409 |
| Movimiento ilegal | `IllegalMoveException` | 422 |
| Ruta o método inexistente | — | 404 / 405 |
| Cualquier error inesperado | — | 500 (sin mostrar detalles internos) |

En el frontend:

- Los mensajes del servidor se muestran en un aviso.
- Si el backend no está arrancado, aparece «No se puede conectar con el servidor… ¿Está arrancado el backend?».
- Si se corta la conexión en tiempo real, la barra inferior lo indica y el cliente se reconecta solo cada 3 segundos.
- Las llamadas de red se hacen fuera del hilo de Swing (`SwingWorker`), así que la ventana nunca se congela.

## 12. Idea propia

Además de lo pedido, el proyecto añade:

- **Tiempo real con Server-Sent Events:** el tablero del rival se actualiza al instante sin refrescar.
- **Presencia:** se ve si cada jugador está conectado y cuántos espectadores hay.
- **Modo espectador:** cualquiera puede seguir una partida en directo con el código.
- **Chat por sala**, guardado junto con la partida.
- **Salas privadas:** no aparecen en la lista pública; solo se entra con el código.
- **Reproductor de partidas:** barra deslizante y botones para recorrer la partida jugada a jugada.
- **Ayudas visuales:** al pulsar una pieza se marcan sus casillas legales (las calcula el servidor). También
  se resaltan la última jugada y el rey en jaque, y el tablero se gira para quien juega con negras.
- **Reglas completas:** enroque, captura al paso, promoción a cualquier pieza, jaque mate, rey ahogado,
  material insuficiente, regla de 75 movimientos y quíntuple repetición. También se puede abandonar.
  El generador de jugadas se ha verificado con pruebas *perft* (sección 15).

## 13. Patrones y principios de diseño aplicados

| Patrón / principio | Dónde |
|---|---|
| Arquitectura hexagonal (puertos y adaptadores) | Backend y frontend (secciones 6 y 7) |
| **Strategy** | `PieceMoves` con una implementación por forma de moverse: `StepMoves` (rey, caballo), `SlidingMoves` (torre, alfil, dama), `PawnMoves`, `CastlingMoves` |
| **Observer** | `RoomEventPublisher` → `RoomEventBroadcaster` → clientes SSE; `GameSession.Listener` → `GameWindow` |
| **Adapter** | `ApiRequest`/`ApiResponse` envuelven el `HttpExchange` del JDK; `HttpChessServer` adapta HTTP al puerto `ChessServer` |
| **Command** | El `Router` guarda cada ruta como un objeto `Route` con su manejador y lo ejecuta al llegar una petición |
| **Factory method** | `Room.open`, `Move.parse`, `Square.parse`, `ChessRules.standard()` |
| **Memento / Snapshot** | `RoomSnapshot` para guardar y restaurar salas |
| **Inyección de dependencias** | Todos los servicios reciben sus dependencias por constructor; `ChessBackend` las conecta |
| Objetos de valor inmutables | `Square`, `Piece`, `Move`, `Position`, `Board` (records de Java) |
| SRP | Cada clase de reglas hace una sola cosa: generar, detectar ataques, ejecutar jugadas, evaluar el final |
| OCP | Añadir un tipo de movimiento nuevo es añadir otra `PieceMoves` sin tocar las demás |
| LSP | Los dos repositorios pasan la misma batería de pruebas (`RoomRepositoryContract`) |
| DIP | Los casos de uso dependen de interfaces (`RoomRepository`, `Clock`…), no de SQLite ni de HTTP |

## 14. Capturas

**Lista de salas** (crear sala, entrar por código y salas públicas)

![Lista de salas](docs/capturas/01-salas.png)

**Tablero y sala durante la partida** (vista de las negras, con el rey en jaque marcado en rojo, la lista de
jugadas, el chat y los indicadores de conexión)

![Partida con jaque](docs/capturas/02-partida-jaque.png)

**Historial de la partida** (reproducción jugada a jugada; aquí, el enroque de las blancas)

![Historial](docs/capturas/03-historial.png)

**Modo espectador** (sin botón de abandonar y con el contador de espectadores)

![Espectador](docs/capturas/04-espectador.png)

## 15. Verificación

`mvn test` ejecuta **107 pruebas automáticas** (90 en el backend y 17 en el frontend), todas en verde:

| Qué se prueba | Clases de prueba |
|---|---|
| **Perft**: se cuentan todas las jugadas posibles hasta cierta profundidad en 6 posiciones de referencia y se comparan con los valores publicados (p. ej. 8 902 desde la posición inicial a profundidad 3). Si una sola regla fallara, el número no coincidiría | `PerftTest` |
| Reglas: jaque mate, ahogado, enroques, captura al paso, promoción, material insuficiente, repeticiones | `ChessRulesTest`, `OutcomeEvaluatorTest`, `GameTest` |
| FEN y casillas | `FenTest`, `SquareTest` |
| Salas: unirse, turnos, sala llena, abandonar, chat, restaurar desde snapshot | `RoomTest` |
| Casos de uso con dobles de prueba (reloj fijo, códigos predecibles, publicador falso) | `ApplicationServicesTest` |
| Los dos repositorios cumplen el mismo contrato; SQLite conserva los datos tras reiniciar | `RoomRepositoryContract`, `InMemoryRoomRepositoryTest`, `SqliteRoomRepositoryTest` |
| API completa contra el servidor real: flujo de partida, todos los códigos de error, salas privadas, eventos SSE y presencia | `HttpApiIntegrationTest`, `RouteTest` |
| Frontend: clics, promoción, espectadores, actualización en tiempo real | `GameSessionTest`, `LobbyServiceTest` |
| Conversión del JSON del contrato y mensajes de error del adaptador HTTP | `HttpChessServerTest`, `RoomViewTest` |

**Prueba manual realizada:**

1. Backend arrancado y comprobado con `GET /api/health`.
2. Dos frontends con nombres distintos jugando una partida completa: enroque, capturas, jaque y chat.
3. Un tercer frontend entra como espectador.
4. Se cierra una ventana y el otro jugador ve cómo cambia el indicador de conexión.
5. Se reinicia el backend y la partida sigue disponible con todas sus jugadas.

**Probar la API a mano (PowerShell):**

```powershell
Invoke-RestMethod http://localhost:8080/api/health
$sala = Invoke-RestMethod -Method Post http://localhost:8080/api/rooms -ContentType "application/json" -Body '{"playerName":"Ana"}'
Invoke-RestMethod -Method Post "http://localhost:8080/api/rooms/$($sala.code)/join" -ContentType "application/json" -Body '{"playerName":"Luis"}'
Invoke-RestMethod -Method Post "http://localhost:8080/api/rooms/$($sala.code)/moves" -ContentType "application/json" -Body '{"playerName":"Ana","from":"e2","to":"e4"}'
```

## 16. Limitaciones conocidas

- **No hay cuentas ni contraseñas:** un jugador se identifica por su nombre dentro de la sala, así que
  alguien que conozca el código y el nombre podría hacerse pasar por él. Para un uso real habría que
  añadir autenticación (por ejemplo, un token secreto por jugador al crear o unirse a la sala).
- **Sin reloj de ajedrez** ni ofertas de tablas: la partida termina por las reglas o por abandono.
- **Sin cifrado:** la comunicación es HTTP plano, pensado para uso local o en una red de confianza.
- **Un solo servidor:** los eventos en tiempo real y la presencia se guardan en memoria, así que no se puede
  repartir la carga entre varios servidores.
- **Presencia aproximada:** una desconexión brusca de red puede tardar unos segundos en detectarse
  (lo que tarda en fallar el siguiente `ping`).
- El chat guarda como máximo los 200 últimos mensajes de cada sala.
- No se puede salir de una sala que espera rival; simplemente se queda en la lista hasta que alguien se une.
