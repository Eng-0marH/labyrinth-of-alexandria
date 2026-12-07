import { provideHttpClient } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { GameApi } from './services/game-api';
import { HttpGameService } from './services/http-game.service';
import { MockGameService } from './services/mock-game.service';

// >>> THE SWITCH <<<
// While the server is not ready, keep this on 'mock'.
// When C's API is running, change it to 'real'.
const WHICH_SERVER: 'mock' | 'real' = 'mock';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(),
    { provide: GameApi, useClass: WHICH_SERVER === 'mock' ? MockGameService : HttpGameService },
  ],
};
