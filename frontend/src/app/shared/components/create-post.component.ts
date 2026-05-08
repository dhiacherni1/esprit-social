import { Component, EventEmitter, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Post } from '../../core/models/post.model';
import { PostService } from '../../core/services/post.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-create-post',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card mb-4 shadow-sm">
      <div class="card-body">
        <div class="d-flex gap-3">
          <div class="flex-shrink-0">
            <div class="avatar-circle bg-primary text-white">
              {{ authService.getCurrentUser()?.fullName?.charAt(0) | uppercase }}
            </div>
          </div>
          <div class="flex-grow-1">
            <textarea
              class="form-control border-0 resize-none"
              rows="3"
              placeholder="Partagez quelque chose avec la communauté Esprit..."
              [(ngModel)]="content"
              maxlength="3000"
            ></textarea>
            <div class="text-muted small text-end mt-1">{{ content.length }}/3000</div>

            <!-- URL media optionnelle -->
            <input
              *ngIf="showMediaInput"
              type="url"
              class="form-control mt-2"
              placeholder="URL de l'image ou vidéo (optionnel)"
              [(ngModel)]="mediaUrl"
            />

            <!-- Aperçu tags extraits -->
            <div *ngIf="previewTags.length > 0" class="mt-2">
              <span class="badge bg-light text-primary me-1" *ngFor="let tag of previewTags">
                #{{ tag }}
              </span>
            </div>

            <!-- Barre d'actions -->
            <div class="d-flex justify-content-between align-items-center mt-3">
              <div class="d-flex gap-2">
                <button class="btn btn-sm btn-outline-secondary" (click)="showMediaInput = !showMediaInput">
                  <i class="bi bi-image"></i> Image/Vidéo
                </button>
              </div>
              <button
                class="btn btn-primary px-4"
                [disabled]="!content.trim() || submitting"
                (click)="submit()"
              >
                <span *ngIf="submitting" class="spinner-border spinner-border-sm me-1"></span>
                Publier
              </button>
            </div>

            <div *ngIf="error" class="alert alert-danger mt-2 py-2 small">{{ error }}</div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .avatar-circle {
      width: 40px; height: 40px;
      border-radius: 50%;
      display: flex; align-items: center; justify-content: center;
      font-weight: bold; font-size: 1.1rem;
    }
    .resize-none { resize: none; }
  `]
})
export class CreatePostComponent {
  @Output() postCreated = new EventEmitter<Post>();

  content = '';
  mediaUrl = '';
  showMediaInput = false;
  submitting = false;
  error = '';

  get previewTags(): string[] {
    const matches = this.content.match(/#(\w+)/g) || [];
    return matches.map(t => t.slice(1).toLowerCase());
  }

  constructor(
    private postService: PostService,
    public authService: AuthService
  ) {}

  submit(): void {
    if (!this.content.trim()) return;
    this.submitting = true;
    this.error = '';

    this.postService.createPost({
      content: this.content,
      mediaUrl: this.mediaUrl || undefined
    }).subscribe({
      next: post => {
        this.postCreated.emit(post);
        this.content = '';
        this.mediaUrl = '';
        this.showMediaInput = false;
        this.submitting = false;
      },
      error: err => {
        this.error = err.error?.error || 'Erreur lors de la publication';
        this.submitting = false;
      }
    });
  }
}
