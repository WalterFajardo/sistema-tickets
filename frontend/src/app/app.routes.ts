import { Routes } from '@angular/router';
import { codigoGuard, invitadoGuard, rolGuard } from './core/guards';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [invitadoGuard],
    loadComponent: () => import('./pages/login/login').then(m => m.Login)
  },
  {
    path: 'registro',
    canActivate: [invitadoGuard],
    loadComponent: () => import('./pages/registro/registro').then(m => m.Registro)
  },
  {
    path: 'codigo',
    canActivate: [codigoGuard],
    loadComponent: () => import('./pages/codigo/codigo').then(m => m.Codigo)
  },
  {
    path: 'panel',
    canActivate: [rolGuard('USER')],
    loadComponent: () => import('./pages/panel/panel').then(m => m.Panel)
  },
  {
    path: 'admin',
    canActivate: [rolGuard('ADMIN')],
    loadComponent: () => import('./pages/admin/admin').then(m => m.Admin)
  },
  { path: '**', redirectTo: 'login' }
];
