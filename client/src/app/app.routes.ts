import { Routes } from '@angular/router';
import { BoardScreen } from './board-screen/board-screen';
import { EndScreen } from './end-screen/end-screen';
import { StartScreen } from './start-screen/start-screen';

export const routes: Routes = [
  { path: '', component: StartScreen },
  { path: 'game', component: BoardScreen },
  { path: 'end', component: EndScreen },
  { path: '**', redirectTo: '' },
];
