import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <!-- Navbar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
      <div class="container">
        <a class="navbar-brand fw-bold" routerLink="/feed">
          <i class="bi bi-people-fill me-2"></i>Esprit Connect
        </a>
        <div class="navbar-nav ms-auto d-flex flex-row gap-2 align-items-center">
          <a class="nav-link text-white" routerLink="/feed">Fil</a>
          <a class="nav-link text-white" routerLink="/admin/reports" *ngIf="auth.isAdmin()">
            Admin
          </a>
          <ng-container *ngIf="auth.isLoggedIn(); else guestLinks">
            <span class="text-white small me-2">{{ auth.getCurrentUser()?.fullName }}</span>
            <button class="btn btn-outline-light btn-sm" (click)="auth.logout()">Déconnexion</button>
          </ng-container>
          <ng-template #guestLinks>
            <a class="btn btn-outline-light btn-sm" routerLink="/login">Connexion</a>
            <a class="btn btn-light btn-sm text-primary" routerLink="/register">Inscription</a>
          </ng-template>
        </div>
      </div>
    </nav>

    <!-- Contenu -->
    <main>
      <router-outlet></router-outlet>
    </main>
  `
})
export class AppComponent {
  constructor(public auth: AuthService) {}
}
