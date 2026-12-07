# Design notes

Living document: decisions, conventions and notes between team members.
Each part has its own top-level section. Edit your own section, and add notes for others where they need them.

# Part A: Game rules (`domain/model`, `domain/engine`)

Everything here is plain Java with no Spring.
Paths below are relative to `server/labyrinth/src/main/java/com/alexu/cse223/labyrinth/`.
Tests are in the same package path under `src/test/java/...`.

## 1. Status

| File (`domain/model/`) | Kind | What it is | Test |
|---|---|---|---|
| `Position` | record | A cell coordinate `(x, y)`. Has `translate(dx, dy)` and `manhattanDistance(other)` | `PositionTest` |
| `Direction` | enum | `UP, DOWN, LEFT, RIGHT`. `move(position)` gives the next cell | `DirectionTest` |
| `CellType` | enum | `WALL, FLOOR, ENTRANCE, EXIT, WELL, LOOPHOLE` | none (no logic) |
| `Maze` | class | The grid and the loophole pairs, plus lookups | `MazeTest` |
| `Hero` | class | Position, lives (start 3, max 5), gems collected | `HeroTest` |
| `Enemy` | class | Just a position | `EnemyTest` |
| `GameStatus` | enum | `PLAYING, WON, LOST` | none (no logic) |
| `GameState` | class | One whole game: maze, hero, enemies, gems, status, turns | `GameStateTest` |
| `RandomSource` | interface | Where all randomness comes from: `nextInt(bound)`, `nextDouble()` | none |
| `SeededRandomSource` | class | Real `RandomSource`. Same seed gives the same numbers | `SeededRandomSourceTest` |
| `GemSpawner` (`domain/engine`) | class | Maybe puts a gem on a free FLOOR cell after a turn | `GemSpawnerTest` |
| `GameEngine` (`domain/engine`) | class | The turn loop and the rules: hero move, cell effects, enemies, collisions, gem spawn, events | `GameEngineTest` |
| `IllegalMoveException` (`domain/engine`) | exception | A move the rules reject (wall or off the grid); C maps it to 400 | `GameEngineTest` |
| `GameOverException` (`domain/engine`) | exception | A move on a finished game; C maps it to 409 | `GameEngineTest` |

Run `./mvnw test`. Expected: 38 tests pass (37 ours plus the Spring context test).

Still to do: score and elapsed time, determinism test, coverage, Javadoc.

## 2. Conventions everyone must follow

- **Coordinates:** `x` is the column, `y` is the row. `(0, 0)` is the top-left cell. **`y` grows downwards**, so UP is `y - 1`.
- **The grid is indexed `grid[y][x]`** (row first, then column).
- The client (D) must draw the grid the same way, and the compass bearing (C) must respect that `y` points down.
- No `Math.random()` anywhere. Randomness only comes through `RandomSource`.
- No Spring imports in the domain.

## 3. Decisions we made (and why)

1. **No `Cell` class.** A cell is only its type, so the maze is a `CellType[][]`. Less code, nothing lost.
2. **No `Gem` class.** A gem is only a position, so `GameState` keeps a `Set<Position>` of gems. A set cannot hold two gems on one cell.
3. **Positions outside the grid count as `WALL`** (`Maze.typeAt`). "Off the grid" and "into a wall" are the same check, so the rules need no separate bounds test.
4. **`Maze` only stores and answers.** It does not check that a maze is valid. B's `MazeValidator` does that (one entrance, exits reachable, loopholes paired).
5. **Loophole pairs are a `Map<Position, Position>` stored in both directions** (A to B and B to A). `partnerOf(pos)` works from either end.
6. **`null` means "not found"** for `Maze.entrance()` and `Maze.partnerOf()`. The validator guarantees an entrance exists, so the engine can rely on it.
7. **`Hero`, `Enemy`, `GameState` only store state.** They contain no rules. The engine decides when to lose a life, teleport, and so on, and calls their small methods.
8. **`Hero.moveTo` is used for three things:** a normal step, a loophole jump, and going back to the entrance.
9. **A gem picked up at 5 lives still counts in `gemsCollected`**, but lives stay at 5 (cap in `Hero.collectGem`).
10. **Lives are not checked against zero inside `Hero`.** The engine ends the game when lives reach 0 and then refuses all moves.
11. **`GameState`'s constructor puts the hero on `maze.entrance()`.** Starting or restarting a game means creating a new `GameState`.
12. **`gems()` and `enemies()` return the real collections** (no copies), so the engine can add and remove items. Only the engine should change them.
13. **Level and seed are not in `GameState`.** The level only picks the strategy at creation, and the seed belongs to the `RandomSource`. C's facade can keep the level if the HUD needs it.
14. **Elapsed time is not in `GameState` yet.** It will use an injected `Clock` (week 3).
15. **Kept the name `GameStatus`** (not `GameStage`): it is the usual name and it will appear in the JSON.
16. **`Position`, events and DTOs are records** (immutable data). **`Hero`, `Enemy`, `GameState` are normal classes** because their state changes.
17. **`Direction` is an enum with fields** (`dx`, `dy`) instead of a `switch`, so there is no branching and a new direction is one line.
18. **`RandomSource` is an interface** so tests can use a seeded or a fake source. Both it and `SeededRandomSource` live in `domain/model` so everyone can import them from the same place.
19. **No maze generator.** The spec only requires two shipped mazes plus validation. Extras earn no points.
20. **A turn is counted only after a legal move.** `nextTurn()` runs after the wall/off-grid check, so a rejected move changes nothing (no turn, no events).
21. **Reaching the EXIT ends the turn at once.** The game becomes WON and the enemies do not move afterwards.
22. **Collisions are checked twice per turn:** after the hero's move and cell effects (the hero walked into an enemy), and again after the enemies move (an enemy walked into the hero). Each contact costs one life and sends the hero back to the entrance.
23. **A second contact in the same turn is possible** if an enemy reaches the entrance right after a reset. The spec says collisions are re-checked and the entrance is a normal cell, so we apply that literally.
24. **The engine validates the strategy's answer.** If a strategy returns a WALL, WELL, LOOPHOLE, or a cell taken by another enemy, that enemy stays put. This keeps "no two enemies in one cell" true even with a buggy strategy.
25. **Loopholes do not chain.** The cell effect is applied once per turn; arriving on the partner does not trigger it again.
26. **Gems spawn after the collision checks**, and the `GemSpawner` already excludes the hero, enemies and existing gems, so a gem never appears under a figure.
27. **Events are the engine's only output.** It holds a list of `GameEventListener`s and knows nothing about the HUD, HTTP or Angular.

## 4. Notes for the others

### B (strategies, mazes)
- Build a maze with `new Maze(grid, loopholePairs)`. The grid is `CellType[][]` indexed `[y][x]`, and the pair map must contain both directions.
- Useful `Maze` methods: `width()`, `height()`, `typeAt(pos)`, `entrance()`, `exits()`, `partnerOf(pos)`.
- Legal neighbours for an enemy: loop over `Direction.values()`, use `direction.move(pos)`, and keep cells whose `typeAt` is not `WALL`, `WELL` or `LOOPHOLE`. Positions outside the grid already come back as `WALL`.
- Use `RandomSource` (`nextInt(bound)` to pick from a list) for the random walk.
- **Proposed strategy signature (please confirm):**
  `Position nextMove(Enemy enemy, Maze maze, Position heroPosition, RandomSource random)`
- The engine calls `nextMove` once per enemy per turn, in list order. It ignores an answer that is a WALL, WELL, LOOPHOLE, or a cell occupied by another enemy (that enemy stays). Returning the enemy's own position is a legal "stay".
- **Proposed maze text format** (for the loader and the "legacy text" adapter):
  `#` wall, `.` floor, `E` entrance, `X` exit, `W` well, digits `1`-`9` for loophole pairs (the same digit appears exactly twice). The validator should check that.
  ```
  ########
  #E..#.X#
  #.#.#..#
  #.#1#.##
  #.#...W#
  #.####.#
  #1.....#
  ########
  ```
- The engine only receives a ready `Maze`. It does not care how it was made.

### C (events, facade, API)
- `GameState` is the one object that holds the whole game. The facade keeps one per game id. `status()`, `turns()`, `hero().lives()`, `hero().position()`, `hero().gemsCollected()` are what the DTOs need.
- `GameEngine.move(Direction)` throws `IllegalMoveException` (map to **400**) for a wall/off-grid move, and `GameOverException` (map to **409**) for a move after WON/LOST.
- The engine constructor is `GameEngine(GameState, EnemyMovementStrategy, GemSpawner, RandomSource)`. Pass the **same** `SeededRandomSource` to the engine and to the `GemSpawner`; if the request has no seed, generate one and keep it so the game can be replayed.
- The engine announces events through `addListener(GameEventListener)`. It only holds the list, never a HUD. Today it publishes `HeroMoved`, `LifeLost`, `GemCollected`, `TeleportedThroughLoophole` and `GameEnded`. If the HUD needs `EnemyMoved`, `GemSpawned` or `TurnEnded`, add them in `domain/events` and tell A.
- Compass bearing: remember `y` grows downwards.
- Add JaCoCo to the pom early.

### D (client)
- Draw the grid with `(0, 0)` at the top-left and `y` growing downwards. `UP` is `y - 1`.
- Cell types arrive as names: `WALL`, `FLOOR`, `ENTRANCE`, `EXIT`, `WELL`, `LOOPHOLE`.
- Status arrives as `PLAYING`, `WON` or `LOST`. After `WON` or `LOST` the server rejects moves. Show the end screen and do not decide anything yourself.

## 5. Assumptions to copy into the README

- Positions outside the grid are treated as walls.
- A gem picked up at full lives (5) still counts in "gems collected", and lives stay at 5.
- Gems appear only on free `FLOOR` cells, so a gem and a loophole never share a cell.
- Enemies never enter `WALL`, `WELL` or `LOOPHOLE` cells, so no enemy is ever on a loophole.
- A game is replayable: the same seed gives the same sequence of random choices.
- Mazes are stored as readable text files (format above) and validated on load.

## 6. Q&A one-liners

- **Why a record for `Position`?** An immutable value compared by content, with no boilerplate.
- **Why an enum with fields for `Direction`?** Each direction knows its own offset, so moving needs no if-chain.
- **Where is randomness injected?** The engine receives a `RandomSource` from outside. The same seed replays the same game.
- **Why is `GameState` separate from the engine?** The state is just data. The engine holds the rules, so each can be tested alone.
- **Why check collisions twice?** An enemy and the hero can meet in two ways: the hero walks into the enemy, or the enemy walks into the hero after moving. One check after each phase covers both.
- **Why does the engine validate the strategy's answer?** "Two enemies never share a cell" is a domain invariant; it must not depend on every strategy being correct.
- **Why is the turn counted after validation?** A move into a wall is rejected and must not consume a turn, as the spec says.
- **Why is `Maze` not validating?** One class, one job. Building and checking is B's job, using the maze is the engine's job.
