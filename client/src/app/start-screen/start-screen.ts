import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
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

  // Ask B for the real maze file names and put them here.
  availableMazeNames = ['maze-1', 'maze-2'];
  // The server is the only place that knows which levels exist.
  availableLevels = signal<string[]>([]);

  playerName = '';
  selectedMazeName = 'maze-1';
  selectedLevel = '';
  errorMessage = signal('');

  ngOnInit() {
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
        mazeName: this.selectedMazeName,
        level: this.selectedLevel,
      })
      .subscribe({
        next: () => this.router.navigate(['/game']),
        error: (serverError) =>
          this.errorMessage.set(serverError.error?.message ?? 'Could not reach the server.'),
      });
  }
}
