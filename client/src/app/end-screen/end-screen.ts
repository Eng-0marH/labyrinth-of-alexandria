import { Component, OnInit, inject } from '@angular/core';
import { Router } from '@angular/router';
import { GameStore } from '../services/game-store';

@Component({
  selector: 'app-end-screen',
  templateUrl: './end-screen.html',
  styleUrl: './end-screen.css',
})
export class EndScreen implements OnInit {
  private gameStore = inject(GameStore);
  private router = inject(Router);

  gameState = this.gameStore.currentGameState;

  ngOnInit() {
    if (this.gameState() === null) {
      this.router.navigate(['/']);
    }
  }

  playAgain() {
    this.gameStore.restartGame().subscribe(() => this.router.navigate(['/game']));
  }

  backToStart() {
    this.router.navigate(['/']);
  }
}
