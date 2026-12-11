# Use case 1 - Play one turn

**Actor:** Player
**Trigger:** the player presses an arrow key on the board screen.

## Main scenario

1. The player presses an arrow key.
2. The Angular board screen asks `GameStore` to move the hero, and `HttpGameService` sends `POST /api/games/{id}/moves` with the direction.
3. `GameController` calls `GameFacade.move(id, direction)`.
4. `GameFacade` finds the session and calls `GameEngine.move(direction)`.
5. The engine checks the move and the game status.
6. The hero moves one cell; the engine publishes `HeroMoved`.
7. The engine applies the effect of the new cell.
8. Every enemy moves once using the level's `EnemyMovementStrategy`.
9. The engine checks collisions again, may spawn a gem, and counts the turn.
10. `HudProjector` and `GameEventLog` (observers) receive the events; the HUD is updated from them.
11. The controller maps the session and this turn's events to `GameStateDto` and returns `200 OK`.
12. The Angular HUD re-renders, and the board shows the new positions.

## Alternative flows

- **A1 - wall or outside the grid:** the engine throws `IllegalMoveException`. The API returns `400`, no turn is consumed, nothing moves.
- **A2 - game already finished:** the engine throws `GameOverException`. The API returns `409`.
- **A3 - well:** the hero loses one life and returns to the entrance (`LifeLost`). If lives reach 0, the game ends `LOST` (`GameEnded`).
- **A4 - enemy contact:** same as A3: one life, back to the entrance, possibly `LOST`.
- **A5 - loophole:** the hero is moved to the paired loophole (`TeleportedThroughLoophole`); the partner is not applied again; no life is lost.
- **A6 - gem:** the hero gains one life (maximum 5), the gem disappears (`GemCollected`).
- **A7 - exit:** the game ends `WON` (`GameEnded`); no enemy moves afterwards.
- **A8 - unknown game id:** the API returns `404`.

## Postconditions

- On success, the hero has moved, the enemies have moved, the turn counter is one higher, and the HUD reflects the new state.
- On A1 or A2, the game state is unchanged.
