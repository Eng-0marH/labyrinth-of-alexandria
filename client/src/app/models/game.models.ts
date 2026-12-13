// These types describe the JSON that the server sends us.
// If C changes the JSON, change the names here (and only here).

export type CellType = 'WALL' | 'FLOOR' | 'ENTRANCE' | 'EXIT' | 'WELL' | 'LOOPHOLE';

export type GameStatus = 'IN_PROGRESS' | 'WON' | 'LOST';

export type Direction = 'UP' | 'DOWN' | 'LEFT' | 'RIGHT';

export interface Position {
  row: number;
  column: number;
}

// Everything the HUD shows. The server calculates it, we only display it.
export interface HudInfo {
  lives: number;
  heroPosition: Position;
  turnNumber: number;
  gemsCollected: number;
  levelName: string;
  compassBearingDegrees: number; // 0 = north, 90 = east, 180 = south, 270 = west
}

// The full picture of the game after every request.
export interface GameState {
  gameId: string;
  status: GameStatus;
  score: number;
  elapsedSeconds: number;
  mazeCells: CellType[][]; // mazeCells[row][column]
  heroPosition: Position;
  enemyPositions: Position[];
  gemPositions: Position[];
  hud: HudInfo;
}

// One entry from GET /api/mazes.
export interface MazeInfo {
  id: string;
  name: string;
}

// What we send when the player presses "Start game".
export interface StartGameRequest {
  playerName: string;
  mazeId: string;
  level: string;
}
