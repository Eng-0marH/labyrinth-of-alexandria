# Team Roles

Four people, four parts of similar size. Everyone must still understand the whole project (the TA asks anyone anything), so review each other's pull requests.

Server code lives in `server/labyrinth/src/main/java/com/alexu/cse223/labyrinth/` (tests in the matching `src/test/...`). Each person writes the tests for their own part.

| | Part | Owns |
|---|---|---|
| **A** | Game rules | `domain/model`, `domain/engine` |
| **B** | Enemies & mazes | `domain/strategy`, `domain/creation`, `domain/adapter` |
| **C** | Events, facade & REST API | `domain/events`, `domain/repository`, `facade`, `api`, `config` |
| **D** | Angular client | `client/` |

---

## A — Game rules
Everything that happens when the hero acts.
- Model: `Position`, `Direction`, `Cell`/`CellType`, `Maze`, `Hero`, `Enemy`, `Gem`, `GameState`, `GameStatus`.
- `RandomSource` interface (seeded, no `Math.random()` anywhere).
- `GameEngine`: the turn loop (hero move → cell effects → enemies move → collisions → gem spawn → publish events).
- Rules: wall/off-grid move rejected without using a turn, enemy contact, well, loophole teleport (no re-trigger on arrival), gem pick-up (cap 5), win on exit, loss at 0 lives, no moves after game end, no two enemies in one cell, score counters.
- `GemSpawner` (probability `p`, max `G` gems).
- Tests: every rule above, with a fixed seed.

## B — Enemies & mazes
Everything about how enemies think and how mazes are built and loaded.
- `EnemyMovementStrategy` + `RandomWalk` (easy), `GreedyChase` (medium), `ShortestPathChase` (hard, BFS).
- A level registry that maps level → strategy, so adding a 4th level means one new class + one registration line.
- Creational patterns: `EnemyFactory` (Factory Method) and `MazeBuilder` (Builder).
- `MazeSource` interface, a JSON loader and a legacy-text-format adapter, `MazeValidator` (one entrance, exits reachable via BFS, loopholes paired).
- At least two mazes shipped as resource files.
- Tests: each strategy on a fixed seeded maze, validator accepts/rejects, loader.

## C — Events, facade & REST API
The bridge between the game and the outside world.
- Domain events (`HeroMoved`, `LifeLost`, `GemCollected`, `TeleportedThroughLoophole`, `GameEnded`, …) and the Observer infrastructure (`GameEventListener`, publisher).
- Observers: `HudProjector` (builds the HUD data incl. compass bearing) and an event log.
- `GameRepository` (in-memory) and `GameRegistry` (hand-written Singleton, thread-safe).
- `GameFacade`: `startGame`, `move`, `getHud`, `restart`.
- REST controllers, DTOs, `@RestControllerAdvice` (400 / 404 / 409 with a JSON error body), CORS for `localhost:4200`, bean wiring.
- Add JaCoCo to `pom.xml`.
- Tests: observer receives every event type, facade, controllers with MockMvc, error responses.

## D — Angular client
Everything the player sees. No game rules in TypeScript.
- Typed models matching the API JSON, `GameService` (`HttpClient`).
- Screens: start (name, maze, level), board (maze, hero, enemies, gems), end screen with score.
- Keyboard/arrow input → one `POST .../moves` per key.
- `HudComponent`: lives, position, turn, gems, level, rotating compass arrow — displays only what the server sends.
- Decide fog-of-war or full view (write the choice in the README).
- Start immediately against a fake JSON file/mock service; switch to the real API when C's endpoints are live.

---

## Order of work

**Step 0 — shared contract (everyone, about 2 days, merge before going on).** Only skeletons: interfaces, records, enums, empty classes.
- A pushes the model classes and `RandomSource`.
- B pushes `EnemyMovementStrategy` and `MazeSource`.
- C pushes the event classes, the listener interface, the DTO classes, and an example JSON for each endpoint (put it in the README API section).
- D pushes the TypeScript models from C's example JSON and a mock service.

**Step 1 — in parallel.** Each person builds their own part against the Step 0 interfaces. If a collaborator isn't ready, use a stub or Mockito mock instead of waiting.
- C's `GameFacade` needs A's engine and B's factory/registry to run for real. Until then, test it with mocks.
- A's engine needs at least one working strategy to run full turns. Until B's are done, use a trivial test strategy.

**Step 2 — integration.** Order matters: A + B finish → C wires the facade and API → D switches from mock to the real API. Then play it end to end together and fix mismatches.

**Step 3 — together.** Push coverage past 80% (check the JaCoCo report; each person covers their own part), then clean-up and rehearsal.

## Working rules
- One branch per person (`a/engine`, `b/strategies`, …), small pull requests, someone else reviews before merge.
- Commit tests with the code, not at the end.
- Changing a shared interface or JSON shape? Tell the group first, then edit it in its own small PR.
