import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { CellType, Direction, GameState, Position, StartGameRequest } from '../models/game.models';
import { GameApi } from './game-api';

// A tiny fake server so we can build the screens before the real one exists.
// It knows only a few rules (walls, gems, exit). The REAL rules live on the server.

// '#' = wall, '.' = floor, 'S' = entrance, 'X' = exit, 'O' = loophole
const MAZE_DRAWING: string[] = [
  '#########',
  '#S..#...#',
  '#.#.#.#.#',
  '#.#...#.#',
  '#.#####.#',
  '#......X#',
];

const LETTER_TO_CELL_TYPE: Record<string, CellType> = {
  '#': 'WALL',
  '.': 'FLOOR',
  'S': 'ENTRANCE',
  'X': 'EXIT',
  'O': 'LOOPHOLE',
};

const DIRECTION_TO_ROW_COLUMN_CHANGE: Record<Direction, Position> = {
  UP: { row: -1, column: 0 },
  DOWN: { row: 1, column: 0 },
  LEFT: { row: 0, column: -1 },
  RIGHT: { row: 0, column: 1 },
};

@Injectable()
export class MockGameService extends GameApi {
  private currentGameState: GameState = this.createFreshGameState('EASY');

  override listLevels(): Observable<string[]> {
    return of(['EASY', 'MEDIUM', 'HARD']);
  }

  override startGame(startGameRequest: StartGameRequest): Observable<GameState> {
    this.currentGameState = this.createFreshGameState(startGameRequest.level);
    return of(this.currentGameState);
  }

  override restartGame(_gameId: string): Observable<GameState> {
    this.currentGameState = this.createFreshGameState(this.currentGameState.hud.levelName);
    return of(this.currentGameState);
  }

  override moveHero(_gameId: string, direction: Direction): Observable<GameState> {
    const oldState = this.currentGameState;
    const change = DIRECTION_TO_ROW_COLUMN_CHANGE[direction];
    const newPosition: Position = {
      row: oldState.heroPosition.row + change.row,
      column: oldState.heroPosition.column + change.column,
    };

    const cellType = oldState.mazeCells[newPosition.row]?.[newPosition.column];

    // Wall or outside the grid: nothing changes and no turn is used.
    if (cellType === undefined || cellType === 'WALL') {
      return of(oldState);
    }

    const gemWasPickedUp = oldState.gemPositions.some((gem) => this.isSamePosition(gem, newPosition));
    const remainingGems = oldState.gemPositions.filter((gem) => !this.isSamePosition(gem, newPosition));
    const gemsCollected = oldState.hud.gemsCollected + (gemWasPickedUp ? 1 : 0);
    const turnNumber = oldState.hud.turnNumber + 1;
    const reachedExit = cellType === 'EXIT';

    this.currentGameState = {
      ...oldState,
      status: reachedExit ? 'WON' : 'IN_PROGRESS',
      score: reachedExit ? gemsCollected * 10 + 100 : oldState.score,
      heroPosition: newPosition,
      gemPositions: remainingGems,
      hud: {
        ...oldState.hud,
        heroPosition: newPosition,
        turnNumber,
        gemsCollected,
        compassBearingDegrees: this.calculateBearingToExit(oldState.mazeCells, newPosition),
      },
    };
    return of(this.currentGameState);
  }

  private createFreshGameState(levelName: string): GameState {
    const mazeCells: CellType[][] = MAZE_DRAWING.map((drawingRow) =>
      drawingRow.split('').map((letter) => LETTER_TO_CELL_TYPE[letter] ?? 'FLOOR'),
    );
    const startPosition: Position = { row: 1, column: 1 };
    return {
      gameId: 'mock-game-1',
      status: 'IN_PROGRESS',
      score: 0,
      mazeCells,
      heroPosition: startPosition,
      enemyPositions: [{ row: 3, column: 5 }],
      gemPositions: [{ row: 1, column: 6 }, { row: 5, column: 4 }],
      hud: {
        lives: 3,
        heroPosition: startPosition,
        turnNumber: 0,
        gemsCollected: 0,
        levelName,
        compassBearingDegrees: this.calculateBearingToExit(mazeCells, startPosition),
      },
    };
  }

  // The real server will calculate the compass. This is only a fake version.
  private calculateBearingToExit(mazeCells: CellType[][], heroPosition: Position): number {
    const exitRow = mazeCells.findIndex((row) => row.includes('EXIT'));
    const exitColumn = mazeCells[exitRow].indexOf('EXIT');
    const rowsToExit = exitRow - heroPosition.row;
    const columnsToExit = exitColumn - heroPosition.column;
    const bearingInDegrees = (Math.atan2(columnsToExit, -rowsToExit) * 180) / Math.PI;
    return (bearingInDegrees + 360) % 360;
  }

  private isSamePosition(firstPosition: Position, secondPosition: Position): boolean {
    return firstPosition.row === secondPosition.row && firstPosition.column === secondPosition.column;
  }
}
