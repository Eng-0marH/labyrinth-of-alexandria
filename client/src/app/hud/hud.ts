import { Component, input } from '@angular/core';
import { HudInfo } from '../models/game.models';

// Only shows what the server sends. No calculations here.
@Component({
  selector: 'app-hud',
  templateUrl: './hud.html',
  styleUrl: './hud.css',
})
export class Hud {
  hudInfo = input.required<HudInfo>();
  elapsedSeconds = input(0);
}
