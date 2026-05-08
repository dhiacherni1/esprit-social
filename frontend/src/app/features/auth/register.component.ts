import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  template: `
    <div class="container mt-5">
      <div class="row justify-content-center">
        <div class="col-md-5">
          <div class="card shadow-sm">
            <div class="card-body p-4">
              <h3 class="text-center mb-4 text-primary">Créer un compte</h3>
              <form (ngSubmit)="register()">
                <div class="mb-3">
                  <label class="form-label">Nom complet</label>
                  <input type="text" class="form-control" [(ngModel)]="fullName" name="fullName" required minlength="2" />
                </div>
                <div class="mb-3">
                  <label class="form-label">Email</label>
                  <input type="email" class="form-control" [(ngModel)]="email" name="email" required />
                </div>
                <div class="mb-3">
                  <label class="form-label">Mot de passe</label>
                  <input type="password" class="form-control" [(ngModel)]="password" name="password" required minlength="8" />
                </div>
                <div class="mb-3">
                  <label class="form-label">Rôle</label>
                  <select class="form-select" [(ngModel)]="role" name="role">
                    <option value="STUDENT">Étudiant</option>
                    <option value="ALUMNI">Alumni</option>
                    <option value="RECRUITER">Recruteur</option>
                  </select>
                </div>
                <div *ngIf="error" class="alert alert-danger py-2">{{ error }}</div>
                <button type="submit" class="btn btn-primary w-100" [disabled]="loading">
                  <span *ngIf="loading" class="spinner-border spinner-border-sm me-1"></span>
                  S'inscrire
                </button>
              </form>
              <p class="text-center mt-3 mb-0">
                Déjà un compte ? <a routerLink="/login">Se connecter</a>
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  `
})
export class RegisterComponent {
  fullName = '';
  email = '';
  password = '';
  role = 'STUDENT';
  error = '';
  loading = false;

  constructor(private auth: AuthService, private router: Router) {}

  register(): void {
    this.loading = true;
    this.error = '';
    this.auth.register({
      fullName: this.fullName,
      email: this.email,
      password: this.password,
      role: this.role
    }).subscribe({
      next: () => this.router.navigate(['/feed']),
      error: err => {
        this.error = err.error?.error || 'Erreur lors de l\'inscription';
        this.loading = false;
      }
    });
  }
}
