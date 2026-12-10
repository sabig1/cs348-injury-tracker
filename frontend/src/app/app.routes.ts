import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'injuries', pathMatch: 'full' },
  {
    path: 'injuries',
    title: 'Injuries',
    loadComponent: () => import('./injuries/injuries').then((m) => m.Injuries),
  },
  {
    path: 'report',
    title: 'Report',
    loadComponent: () => import('./report/report').then((m) => m.Report),
  },
  { path: '**', redirectTo: 'injuries' },
];
