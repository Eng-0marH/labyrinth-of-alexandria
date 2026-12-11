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
  private serverApiUrl = 'http://localhost:8080/api';
  private serverGamesUrl = `${this.serverApiUrl}/games`;

  override listLevels(): Observable<string[]> {
    return this.httpClient.get<string[]>(`${this.serverApiUrl}/levels`);
  }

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
