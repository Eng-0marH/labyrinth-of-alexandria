import { Observable } from 'rxjs';
import { Direction, GameState, StartGameRequest } from '../models/game.models';

// This is the "menu" of things the client can ask the server to do.
// There are two kitchens that can cook it:
//   - MockGameService  (fake data, works without the server)
//   - HttpGameService  (the real server)
// The choice is made in one place: app.config.ts
export abstract class GameApi {
  abstract listLevels(): Observable<string[]>;
  abstract startGame(startGameRequest: StartGameRequest): Observable<GameState>;
  abstract moveHero(gameId: string, direction: Direction): Observable<GameState>;
  abstract restartGame(gameId: string): Observable<GameState>;
}
