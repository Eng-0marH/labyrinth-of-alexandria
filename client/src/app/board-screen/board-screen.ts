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
  ENTRANCE: '',
  EXIT: '🚪',
  WELL: '🕳️',
  LOOPHOLE: '🌀',
};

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
    const squarePosition: Position = { row: rowIndex, column: columnIndex };

    if (this.isSamePosition(gameState.heroPosition, squarePosition)) {
      return '🧙';
    }
    if (gameState.enemyPositions.some((enemyPosition) => this.isSamePosition(enemyPosition, squarePosition))) {
      return '👹';
    }
    if (gameState.gemPositions.some((gemPosition) => this.isSamePosition(gemPosition, squarePosition))) {
      return '💎';
    }
    return TERRAIN_SYMBOL[gameState.mazeCells[rowIndex][columnIndex]];
  }

  private isSamePosition(firstPosition: Position, secondPosition: Position): boolean {
    return firstPosition.row === secondPosition.row && firstPosition.column === secondPosition.column;
  }
}
