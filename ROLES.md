# Team Roles

Four people, four roles. Everyone must still be able to explain the whole project to the TA, so review each other's work.

## Words you will hear

|  |  |
|---|---|
| Server / Spring Boot | The Java program that holds ALL the game rules and answers requests |
| Client / Angular | The web page in the browser. It only draws things and sends key presses |
| REST API / endpoint | A URL the client calls, e.g. `POST /api/games/5/moves`. Request and answer are JSON text |
| Controller | Java class that receives the HTTP request. Does no thinking, only forwards |
| Facade | One small class (`GameFacade`) the controller talks to. It hides the engine, maze, enemies |
| DTO | A plain data box sent to the client (we never send our internal objects) |
| Domain | The pure game: maze, hero, enemies, rules. Knows nothing about HTTP |
| Strategy | One interchangeable "how an enemy moves" class per level |
| Observer | The engine shouts "a life was lost!"; anyone listening (the HUD) reacts. Engine does not know who listens |
| Factory / Builder | One place that creates enemies / mazes, so a change happens in one spot |
| Singleton | A class that has exactly one instance (`GameRegistry`) |
| Seed | A number that makes "random" repeat identically — needed for testing |
| JUnit / JaCoCo | Tests / a report saying what percent of code the tests ran (need ≥ 80%) |
| Javadoc | Comments above public methods that become an HTML manual |
| UML | The diagrams: use-case (who does what) and sequence (who calls whom, in order) |

##which folder

| Role | Folders |
|---|---|
| 1 Rules  | `domain/model`, `domain/engine` |
| 2 Behaviour & Maze  | `domain/strategy`, `domain/creation`, `domain/adapter`, `domain/repository` |
| 3 API & Integration  | `api`, `facade`, `domain/events`, `config` |
| 4 Client & Documentation  | `client/`, `docs/`, `README.md` |

(all server folders are under `server/src/main/java/com/alexu/cse223/labyrinth/`; each role also writes the tests in the matching `server/src/test/...` folder)

---

## Role 1 — Rules  (the game's brain)
- **You own:** `domain/model`, `domain/engine`.
- **In plain words:** you decide what happens when the hero steps somewhere.
- **Learn first (~4 h):** Java `record`, `enum`, `interface`, `List`/`Map`; JUnit 5 (`@Test`, `assertEquals`, `assertThrows`).
- **First 3 days:** (1) read `Position`, `Maze`, `Hero`, `GameState`, then `GameEngine.playTurn` line by line and explain it to the team. (2) Run `GameEngineTest`; change an expected number and watch it fail. (3) Write your first new test yourself.

## Role 2 — Behaviour & Maze  (enemies, mazes, storage)
- **You own:** `domain/strategy`, `domain/creation`, `domain/adapter`, `domain/repository`.
- **In plain words:** you make enemies smart, make mazes loadable, and keep games stored.
- **Learn first (~5 h):** Strategy, Factory, Builder, Singleton on refactoring.guru (read, don't memorise); BFS from your Data Structures course; `Optional`; `volatile` / `synchronized` basics.
- **First 3 days:** (1) read the three strategy classes and `EnemyFactory`. (2) Draw a 5×5 grid on paper and walk BFS by hand. (3) Add a second maze in `GameRegistry` (the spec needs two) and see it load.

## Role 3 — API & Integration  (the bridge)
- **You own:** `api`, `facade`, `domain/events`, `config`.
- **In plain words:** you connect the browser to the game and turn game happenings into HUD updates.
- **Learn first (~5 h):** HTTP basics (GET/POST, status codes 200/201/400/404/409, JSON); Spring Boot `@RestController`, `@RequestBody`, `@PathVariable`, `@Bean`, `@RestControllerAdvice`; Postman or curl.
- **First 3 days:** (1) call the running API with curl: start a game, make moves, provoke a 400, a 404, a 409. (2) Read `GameController`, `GameFacade`, `AppConfig`, `ApiExceptionHandler`. (3) Draw one request's path through the layers on paper and compare with the sequence diagram.

## Role 4 — Client & Documentation  (what the player sees, what the TA reads)
- **You own:** `client/`, `docs/`, `README.md`.
- **In plain words:** you make it playable and make sure everything required is submitted.
- **Learn first (~6 h):** the official Angular "Getting started" tutorial (components, templates, `@if`/`@for`, services, `HttpClient`); the browser Network tab; draw.io basics.
- **First 3 days:** (1) run the client; change a color, add a word to the title. (2) Read `AppComponent`, `GameService`, `HudComponent`. (3) Open the Network tab, press an arrow key, and look at the request and response JSON.
