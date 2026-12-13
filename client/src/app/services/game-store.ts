import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { Direction, GameState, MazeInfo, StartGameRequest } from '../models/game.models';
import { GameApi } from './game-api';

// Remembers the current game so all three screens can share it.
@Injectable({ providedIn: 'root' })
export class GameStore {
  private gameApi = inject(GameApi);

  // null means "no game started yet"
  readonly currentGameState = signal<GameState | null>(null);

  listLevels(): Observable<string[]> {
    return this.gameApi.listLevels();
  }

  listMazes(): Observable<MazeInfo[]> {
    return this.gameApi.listMazes();
  }

  startGame(startGameRequest: StartGameRequest): Observable<GameState> {
    return this.gameApi.startGame(startGameRequest).pipe(tap((state) => this.currentGameState.set(state)));
  }

  moveHero(direction: Direction): Observable<GameState> {
    const gameId = this.getCurrentGameId();
    return this.gameApi.moveHero(gameId, direction).pipe(tap((state) => this.currentGameState.set(state)));
  }

  restartGame(): Observable<GameState> {
    const gameId = this.getCurrentGameId();
    return this.gameApi.restartGame(gameId).pipe(tap((state) => this.currentGameState.set(state)));
  }

  private getCurrentGameId(): string {
    const gameState = this.currentGameState();
    if (gameState === null) {
      throw new Error('There is no game yet. Start a game first.');
    }
    return gameState.gameId;
  }
}
