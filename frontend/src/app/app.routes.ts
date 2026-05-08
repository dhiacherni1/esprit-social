import { Routes } from '@angular/router';
import { authGuard, adminGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  // Redirection par défaut
  { path: '', redirectTo: '/feed', pathMatch: 'full' },

  // ===================== FRONT OFFICE (/app) =====================
  {
    path: 'feed',
    loadComponent: () =>
      import('./features/feed/feed.component').then(m => m.FeedComponent)
  },
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./features/auth/register.component').then(m => m.RegisterComponent)
  },

  // ===================== BACK OFFICE (/admin) =====================
  {
    path: 'admin',
    canActivate: [authGuard, adminGuard],
    children: [
      { path: '', redirectTo: 'reports', pathMatch: 'full' },
      {
        path: 'reports',
        loadComponent: () =>
          import('./features/admin/admin-reports.component').then(m => m.AdminReportsComponent)
      }
    ]
  },

  // Fallback
  { path: '**', redirectTo: '/feed' }
];
