import { Component, HostListener, OnInit, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { CellType, Direction, GameState, Position } from '../models/game.models';
import { GameStore } from '../services/game-store';
import { Hud } from '../hud/hud';

const KEY_TO_DIRECTION: Record<string, Direction | undefined> = {
  ArrowUp: 'UP',
  ArrowDown: 'DOWN',
  ArrowLeft: 'LEFT',
  ArrowRight: 'RIGHT',
};

const TERRAIN_SYMBOL: Record<CellType, string> = {
  WALL: '',
  FLOOR: '',
  ENTRANCE: '🏁',
  EXIT: '🚪',
  WELL: '🕳️',
  LOOPHOLE: '🌀',
};

type Occupant = 'hero' | 'enemy' | 'gem' | null;

@Component({
  selector: 'app-board-screen',
  imports: [Hud],
  templateUrl: './board-screen.html',
  styleUrl: './board-screen.css',
})
export class BoardScreen implements OnInit {
  private gameStore = inject(GameStore);
  private router = inject(Router);

  gameState = this.gameStore.currentGameState;
  errorMessage = signal('');

  // How many columns the maze has (needed to draw the grid).
  numberOfColumns = computed(() => this.gameState()?.mazeCells[0]?.length ?? 0);

  ngOnInit() {
    // If the page was refreshed there is no game, so go back to the start.
    if (this.gameState() === null) {
      this.router.navigate(['/']);
    }
  }

  // Runs every time the player presses any key.
  @HostListener('window:keydown', ['$event'])
  onKeyPressed(keyboardEvent: KeyboardEvent) {
    const direction = KEY_TO_DIRECTION[keyboardEvent.key];
    if (direction === undefined) {
      return; // not an arrow key
    }
    keyboardEvent.preventDefault(); // stop the page from scrolling
    this.sendMoveToServer(direction);
  }

  sendMoveToServer(direction: Direction) {
    this.errorMessage.set('');
    this.gameStore.moveHero(direction).subscribe({
      next: (newGameState) => {
        if (newGameState.status !== 'IN_PROGRESS') {
          this.router.navigate(['/end']);
        }
      },
      error: (serverError) =>
        this.errorMessage.set(serverError.error?.message ?? 'Could not reach the server.'),
    });
  }

  // What should we draw inside one square? Hero first, then enemy, gem, terrain.
  getSquareSymbol(gameState: GameState, rowIndex: number, columnIndex: number): string {
    const position: Position = { row: rowIndex, column: columnIndex };
    switch (this.occupantAt(gameState, position)) {
      case 'hero':
        return '🧙';
      case 'enemy':
        return '👹';
      case 'gem':
        return '💎';
      default:
        return TERRAIN_SYMBOL[gameState.mazeCells[rowIndex][columnIndex]];
    }
  }

  // CSS classes for one square: its terrain plus a highlight for what stands on it.
  squareClasses(gameState: GameState, rowIndex: number, columnIndex: number, cellType: CellType): string {
    const classes = ['square', 'square-' + cellType.toLowerCase()];
    const occupant = this.occupantAt(gameState, { row: rowIndex, column: columnIndex });
    if (occupant !== null) {
      classes.push('has-' + occupant);
    }
    return classes.join(' ');
  }

  // What is on a cell right now: the hero wins over an enemy, which wins over a gem.
  private occupantAt(gameState: GameState, position: Position): Occupant {
    if (this.isSamePosition(gameState.heroPosition, position)) {
      return 'hero';
    }
    if (gameState.enemyPositions.some((enemyPosition) => this.isSamePosition(enemyPosition, position))) {
      return 'enemy';
    }
    if (gameState.gemPositions.some((gemPosition) => this.isSamePosition(gemPosition, position))) {
      return 'gem';
    }
    return null;
  }

  private isSamePosition(firstPosition: Position, secondPosition: Position): boolean {
    return firstPosition.row === secondPosition.row && firstPosition.column === secondPosition.column;
  }
}
