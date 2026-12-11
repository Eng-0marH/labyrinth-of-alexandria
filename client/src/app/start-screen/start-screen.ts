import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MazeInfo } from '../models/game.models';
import { GameStore } from '../services/game-store';

@Component({
  selector: 'app-start-screen',
  imports: [FormsModule],
  templateUrl: './start-screen.html',
  styleUrl: './start-screen.css',
})
export class StartScreen implements OnInit {
  private gameStore = inject(GameStore);
  private router = inject(Router);

  // The server is the only place that knows which mazes and levels exist.
  availableMazes = signal<MazeInfo[]>([]);
  availableLevels = signal<string[]>([]);

  playerName = '';
  selectedMazeId = '';
  selectedLevel = '';
  errorMessage = signal('');

  ngOnInit() {
    this.loadMazes();
    this.loadLevels();
  }

  private loadMazes() {
    this.gameStore.listMazes().subscribe({
      next: (mazes) => {
        this.availableMazes.set(mazes);
        this.selectedMazeId = mazes[0]?.id ?? '';
      },
      error: () => this.errorMessage.set('Could not load the mazes. Is the server running?'),
    });
  }

  private loadLevels() {
    this.gameStore.listLevels().subscribe({
      next: (levels) => {
        this.availableLevels.set(levels);
        this.selectedLevel = levels[0] ?? '';
      },
      error: () => this.errorMessage.set('Could not load the levels. Is the server running?'),
    });
  }

  startGame() {
    if (this.playerName.trim() === '') {
      this.errorMessage.set('Please write your name first.');
      return;
    }

    this.errorMessage.set('');
    this.gameStore
      .startGame({
        playerName: this.playerName.trim(),
        mazeId: this.selectedMazeId,
        level: this.selectedLevel,
      })
      .subscribe({
        next: () => this.router.navigate(['/game']),
        error: (serverError) =>
          this.errorMessage.set(serverError.error?.message ?? 'Could not reach the server.'),
      });
  }
}
