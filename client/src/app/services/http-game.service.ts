import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Direction, GameState, StartGameRequest } from '../models/game.models';
import { GameApi } from './game-api';

// Talks to the real Spring Boot server.
// The URLs below are my guess: compare them with the endpoints in C's README.
@Injectable()
export class HttpGameService extends GameApi {
  private httpClient = inject(HttpClient);
  private serverGamesUrl = 'http://localhost:8080/api/games';

  override startGame(startGameRequest: StartGameRequest): Observable<GameState> {
    return this.httpClient.post<GameState>(this.serverGamesUrl, startGameRequest);
  }

  override moveHero(gameId: string, direction: Direction): Observable<GameState> {
    return this.httpClient.post<GameState>(`${this.serverGamesUrl}/${gameId}/moves`, { direction });
  }

  override restartGame(gameId: string): Observable<GameState> {
    return this.httpClient.post<GameState>(`${this.serverGamesUrl}/${gameId}/restart`, {});
  }
}
