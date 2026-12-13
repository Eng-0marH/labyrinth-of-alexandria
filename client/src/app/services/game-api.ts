import { Observable } from 'rxjs';
import { Direction, GameState, MazeInfo, StartGameRequest } from '../models/game.models';

// This is the "menu" of things the client can ask the server to do.
// The real implementation is HttpGameService; tests can provide a fake one.
export abstract class GameApi {
  abstract listMazes(): Observable<MazeInfo[]>;
  abstract listLevels(): Observable<string[]>;
  abstract startGame(startGameRequest: StartGameRequest): Observable<GameState>;
  abstract moveHero(gameId: string, direction: Direction): Observable<GameState>;
  abstract restartGame(gameId: string): Observable<GameState>;
}
