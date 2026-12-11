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


 availableMazeNames = ['catacombs', 'serapeum', 'pharos'];
  availableLevels = [
    { levelNumber: 1, levelName: 'Easy' },
    { levelNumber: 2, levelName: 'Medium' },
    { levelNumber: 3, levelName: 'Hard' },
  ];

  playerName = '';
selectedMazeName = 'catacombs';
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
