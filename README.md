# Labyrinth of Alexandria

A maze-escape game made for **CSE 223: Programming II** (Faculty of Engineering, Alexandria University).

A **Spring Boot REST server** owns the game rules. An **Angular single-page client** owns the presentation.
The explorer enters the labyrinth with three lives: guardians patrol, wells swallow, loopholes teleport,
gems restore a life, and a compass points to the nearest exit. Reach an exit to win; lose all lives and
the labyrinth keeps you.

## Contents

- [Game rules](#game-rules)
- [Architecture](#architecture)
- [Design patterns](#design-patterns)
- [Run](#run)
- [API](#api)
- [Mazes and levels](#mazes-and-levels)
- [Approaches and decisions](#approaches-and-decisions)
- [Testing and coverage](#testing-and-coverage)
- [Documentation](#documentation)


## Game rules

- The hero starts on the `ENTRANCE` with **3 lives** and moves one cell per turn: `UP`, `DOWN`, `LEFT`, `RIGHT`.
- A move into a wall or off the grid is rejected and **does not use a turn**.
- **Enemy contact** and **wells** cost one life and send the hero back to the entrance.
- **Loopholes** teleport the hero to their pair; no life is lost, and the partner does not trigger again.
- **Gems** give one life (maximum 5) and disappear.
- **Exit** reached → `WON`. **Lives 0** → `LOST`. A finished game accepts no more moves.
- One turn: hero moves → cell effect → enemies move → collisions checked → a gem may spawn → events announced.

The end screen shows the score, turns, gems, lives left and elapsed time.

## Architecture

Three layers on the server, with a strict dependency direction:

```
Angular SPA  ──HTTP/JSON──>  api  ──>  facade  ──>  domain
 (client)                  (REST + DTOs)  (GameFacade)   (rules, no Spring)
```

| Layer | Package | Responsibility |
|---|---|---|
| Presentation | `api` | `@RestController`, DTOs, `@RestControllerAdvice` error handling, CORS |
| Service | `facade` | `GameFacade`: the single entry point for starting, moving, HUD, restart, delete |
| Domain | `domain.*` | Model, engine, strategies, events, maze loading, in-memory repository |

Domain packages: `model`, `engine`, `strategy`, `events`, `creation`, `adapter`, `repository`.
The domain has **no Spring imports** and is playable/testable with no server running.

Client (Angular MVC): `components` are the view, `services` handle model access (`GameStore` → `GameApi`
→ `HttpGameService`), and `models` are typed TypeScript mirrors of the API JSON. **No game rule lives in
TypeScript.**

Persistence is in memory behind `GameRepository`; `GameRegistry` is the singleton that holds live sessions
and the maze catalogue. Games are lost when the server stops, which the spec allows.

## Design patterns

| Mandatory pattern | Where in our code | Change it makes cheap |
|---|---|---|
| **Factory Method** | `EnemyFactory` (abstract) → `GuardianEnemyFactory` | A new enemy type is a new subclass; placement code is untouched |
| **Builder** | `MazeBuilder`, used by both maze loaders | Assemble a maze step by step and validate once at `build()` |
| **Singleton** | `GameRegistry` (initialization-on-demand holder), exposed as a Spring bean in `AppConfig` | One live game store for the whole server |
| **Facade** | `GameFacade` | The REST layer asks the facade to start, move, read the HUD or restart, instead of wiring the engine, maze, strategies or spawner itself |
| **Observer** | `GameEngine` (subject) → `GameEventListener`; `HudProjector` and `GameEventLog` observe | A new HUD, log or achievement tracker needs no change to the engine |
| **Strategy** | `EnemyMovementStrategy` + `RandomWalkStrategy`, `GreedyChaseStrategy`, `ShortestPathChaseStrategy` | A new difficulty is a new class plus one registration line |
| **Adapter** | `MazeSource` + `JsonMazeSource` / `LegacyTextMazeAdapter`; `GameDtoMapper` at the API boundary | A new maze format, or a changed JSON shape, does not touch the domain |

The **Singleton vs Spring bean** question: `GameRegistry` implements the pattern itself (private
constructor, one controlled instance), and `AppConfig` also exposes that same instance as a Spring bean.
Spring's singleton *scope* is not the pattern; it is a container feature that reuses one object.

## Run

Prerequisites: **JDK 17+**, **Node.js + npm**.

Windows (PowerShell):

```powershell
# 1 - start the server
cd server/labyrinth; .\mvnw.cmd spring-boot:run

# 2 - install the client dependencies (first time only)
cd client; npm install

# 3 - start the client
npm start
```

Linux / macOS: use `./mvnw` instead of `.\mvnw.cmd` and `&&` instead of `;`.

Then open **http://localhost:4200**. The API is at **http://localhost:8080/api**.

## API

Base URL: `http://localhost:8080/api`

| Method | Path | Body / params | Returns |
|---|---|---|---|
| `GET` | `/mazes` | — | `MazeInfo[]`: `{ id, name }` |
| `GET` | `/levels` | — | `string[]`, e.g. `["EASY","MEDIUM","HARD"]` |
| `POST` | `/games` | `{ playerName, mazeId, level, seed? }` | `201` + `GameStateDto` |
| `GET` | `/games/{id}` | — | `GameStateDto` |
| `POST` | `/games/{id}/moves` | `{ direction }` | `GameStateDto` + this turn's events |
| `GET` | `/games/{id}/hud` | — | `HudDto` |
| `POST` | `/games/{id}/restart` | — | `GameStateDto` |
| `DELETE` | `/games/{id}` | — | `204 No Content` |

`direction` is one of `UP`, `DOWN`, `LEFT`, `RIGHT`. `level` is a name from `GET /levels`.
`seed` is optional; it makes a game replayable.

**`GameStateDto`**: `gameId`, `status` (`IN_PROGRESS` / `WON` / `LOST`), `score`, `elapsedSeconds`,
`mazeCells[row][column]`, `heroPosition {row,column}`, `enemyPositions[]`, `gemPositions[]`, `hud`, `events[]`.

**`HudDto`**: `lives`, `heroPosition`, `turnNumber`, `gemsCollected`, `levelName`, `compassBearingDegrees`
(0 = north, 90 = east).

**Errors** use a structured body, never a stack trace:

```json
{ "status": 409, "error": "Conflict", "message": "The game is already over (WON)", "timestamp": "2026-12-11T20:00:00Z" }
```

| Code | When |
|---|---|
| `400 Bad Request` | wall/off-grid move, unknown level, malformed body |
| `404 Not Found` | unknown game id or maze id |
| `409 Conflict` | move on a finished game |

Example:

```http
POST /api/games
Content-Type: application/json

{ "playerName": "Omar", "mazeId": "catacombs", "level": "HARD", "seed": 42 }
```

## Mazes and levels

| Maze id | Name | Format | Size | Wells | Loophole pairs |
|---|---|---|---|---|---|
| `catacombs` | Catacombs of Kom El-Shoqafa | JSON | 27 × 17 | 2 | 3 |
| `serapeum` | The Serapeum | legacy text | 33 × 15 | 1 | 2 |
| `pharos` | Under the Pharos | JSON | 21 × 25 | 3 | 2 |

Each maze is braided (loops, not one single corridor), and a test removes every corridor one at a time to
prove the exit stays reachable. The whole maze is visible; there is no fog of war.

| Level | Enemies | Enemy behaviour |
|---|---|---|
| `EASY` | 2 | random walk among legal neighbours |
| `MEDIUM` | 3 | greedy chase within a sensing radius, random outside it |
| `HARD` | 3 | shortest path to the hero (BFS), recomputed every turn |

Adding a level = a new strategy class + one `register` line in `DefaultLevels`; `GET /api/levels` and the
Angular dropdown pick it up automatically. Adding a maze = a new resource file + one `register` line in
`MazeCatalog.shipped()`.

## Approaches and decisions

### Architecture approach
- **Server-authoritative rules.** The client sends a direction and draws what the server returns; it never
  decides that a life was lost. This keeps the domain testable in milliseconds and the UI replaceable.
- **Domain isolation.** No Spring in `domain`; the REST layer adapts domain objects to DTOs with
  `GameDtoMapper` (an Adapter at the boundary).
- **State vs rules.** `GameState`, `Hero` and `Enemy` hold data; `GameEngine` holds the rules.
- **In-memory persistence** behind `GameRepository`, so a database can replace it later.

### Design-pattern approach
Every mandatory pattern sits where a plausible change would otherwise force edits: a new enemy type, a
new maze format, a new difficulty, a new HUD, a new game store, a new API shape. Patterns were not added
to classes that do not need them.

### Testability approach
- All randomness goes through an injected `RandomSource`; **no `Math.random()`** anywhere.
- The same seed replays the same game exactly.
- Seeded tests, fake strategies and fake random sources cover every rule without a running server.

### Simplicity choices
1. **No `Cell` class**: a cell is only its `CellType`, so the maze is a `CellType[][]`.
2. **No `Gem` class**: a gem is a position, so `GameState` keeps a `Set<Position>`.
3. **`Maze` only stores and answers**; `MazeValidator` is the one place that judges a maze.
4. **Loophole pairs are a `Map<Position, Position>` stored both ways.**
5. **`null` means "not found"** for `Maze.entrance()` and `Maze.partnerOf()`.
6. **Position, events and DTOs are records**; `Hero`, `Enemy` and `GameState` are normal classes because
   their state changes.
7. **`Direction` is an enum with `dx`/`dy`**, so moving needs no if-chain.
8. **No maze generator**: the spec only requires shipped mazes plus validation.

### Rules decisions
1. A turn is counted only after a legal move.
2. Reaching the exit ends the turn immediately; enemies do not move afterwards.
3. Collisions are checked after the hero moves **and** after enemies move.
4. Enemies walk only on `FLOOR`: the entrance and exit are safe cells. This prevents losing two lives in
   one turn when an enemy waits at the entrance.
5. The engine validates each strategy answer (no wall, well, loophole or occupied cell), so the
   "no two enemies in one cell" invariant does not depend on a strategy being correct.
6. Loopholes do not chain: the partner is not applied again.
7. Gems spawn after collision checks, only on free `FLOOR` cells (`p = 0.15`, `G = 3` by default).
8. A gem picked up at 5 lives still counts, but lives stay at 5.
9. After `WON` or `LOST`, every move is rejected.

### Assumptions
- Positions outside the grid are treated as walls.
- Gems appear only on free `FLOOR` cells, so a gem and a loophole never share a cell.
- Enemies are never on a loophole, well, entrance or exit.
- The whole maze is visible (no fog of war).
- Games live in memory and disappear when the server restarts.
- Coordinates: `x` is the column, `y` is the row, `(0,0)` is top-left, and `y` grows downwards.

## Testing and coverage

- **JUnit 5**, **Mockito** for collaborators, **MockMvc** for the REST layer, **JaCoCo 0.8.16** for coverage.
- **159 server tests** across 29 classes; **4 client tests** (HUD).
- **98.6% line coverage** on server code, above the required 80%.

Covered at minimum: legal/illegal moves, enemy and well life loss, loophole and its non-retriggering, gem
pickup and the 5-life cap, win on exit, loss at zero lives, moves after game end, all three strategies on
fixed seeded mazes, observer events, and API error responses.

```powershell
cd server/labyrinth; .\mvnw.cmd test     # server tests + coverage
cd client; npm test -- --watch=false     # client tests
```

## Documentation

| Deliverable | Location | 
|---|---|
| UML diagrams (use case, sequences, class) + exports + source | [`docs/uml`](docs/uml) |
| Javadoc HTML | [`docs/javadoc/index.html`](docs/javadoc/index.html) | 
| JaCoCo HTML report | [`docs/coverage/index.html`](docs/coverage/index.html) | |
| Report PDF | `docs/report.pdf` |
| Demo video | https://drive.google.com/file/d/1ni2ND1J3DX_tX3k5Vdcz-XKH-4YxhNxV/view?usp=sharing|
