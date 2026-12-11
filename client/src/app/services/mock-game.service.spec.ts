import { MockGameService } from './mock-game.service';
import { GameState } from '../models/game.models';

describe('MockGameService', () => {
  let mockGameService: MockGameService;
  let latestGameState: GameState;

  beforeEach(() => {
    mockGameService = new MockGameService();
    mockGameService
      .startGame({ playerName: 'Test', mazeName: 'maze-1', level: 'EASY' })
      .subscribe((state) => (latestGameState = state));
  });

  it('starts a game that is in progress with 3 lives', () => {
    expect(latestGameState.status).toBe('IN_PROGRESS');
    expect(latestGameState.hud.lives).toBe(3);
  });

  it('does not move the hero into a wall and does not use a turn', () => {
    mockGameService.moveHero(latestGameState.gameId, 'UP').subscribe((state) => (latestGameState = state));
    expect(latestGameState.heroPosition).toEqual({ row: 1, column: 1 });
    expect(latestGameState.hud.turnNumber).toBe(0);
  });

  it('moves the hero down one square and uses one turn', () => {
    mockGameService.moveHero(latestGameState.gameId, 'DOWN').subscribe((state) => (latestGameState = state));
    expect(latestGameState.heroPosition).toEqual({ row: 2, column: 1 });
    expect(latestGameState.hud.turnNumber).toBe(1);
  });
});
