import { Routes } from '@angular/router';
import { authGuard } from './auth/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./components/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: '',
    loadComponent: () =>
      import('./components/lottery/lottery.component').then((m) => m.LotteryComponent),
    canActivate: [authGuard],
  },
  { path: '**', redirectTo: '' },
];
