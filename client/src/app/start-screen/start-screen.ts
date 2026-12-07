import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { GameStore } from '../services/game-store';

@Component({
  selector: 'app-start-screen',
  imports: [FormsModule],
  templateUrl: './start-screen.html',
  styleUrl: './start-screen.css',
})
export class StartScreen {
  private gameStore = inject(GameStore);
  private router = inject(Router);

  // Ask B for the real maze file names and put them here.
  availableMazeNames = ['maze-1', 'maze-2'];
  availableLevels = [
    { levelNumber: 1, levelName: 'Easy' },
    { levelNumber: 2, levelName: 'Medium' },
    { levelNumber: 3, levelName: 'Hard' },
  ];

  playerName = '';
  selectedMazeName = 'maze-1';
  selectedLevelNumber = 1;
  errorMessage = signal('');

  startGame() {
    if (this.playerName.trim() === '') {
      this.errorMessage.set('Please write your name first.');
      return;
    }

    this.errorMessage.set('');
    this.gameStore
      .startGame({
        playerName: this.playerName.trim(),
        mazeName: this.selectedMazeName,
        level: this.selectedLevelNumber,
      })
      .subscribe({
        next: () => this.router.navigate(['/game']),
        error: (serverError) =>
          this.errorMessage.set(serverError.error?.message ?? 'Could not reach the server.'),
      });
  }
}
