import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Post } from '../../core/models/post.model';
import { Comment } from '../../core/models/comment.model';
import { PostService } from '../../core/services/post.service';
import { CommentService } from '../../core/services/comment.service';
import { AuthService } from '../../core/services/auth.service';

const REACTION_EMOJIS: Record<string, string> = {
  LIKE: '👍', LOVE: '❤️', HAHA: '😄', WOW: '😮', SAD: '😢', ANGRY: '😠'
};

@Component({
  selector: 'app-post-card',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './post-card.component.html'
})
export class PostCardComponent implements OnInit {
  @Input() post!: Post;
  @Output() tagClicked = new EventEmitter<string>();
  @Output() postDeleted = new EventEmitter<number>();

  comments: Comment[] = [];
  showComments = false;
  showReactionPicker = false;
  newComment = '';
  editMode = false;
  editContent = '';
  loadingComments = false;
  submittingComment = false;
  reportReason = '';
  showReportModal = false;

  readonly reactionEmojis = REACTION_EMOJIS;
  readonly reactionTypes = Object.keys(REACTION_EMOJIS);

  constructor(
    private postService: PostService,
    private commentService: CommentService,
    public authService: AuthService
  ) {}

  ngOnInit(): void {}

  get isOwner(): boolean {
    return this.authService.getCurrentUser()?.userId === this.post.authorId;
  }

  get isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  // --- Réactions ---

  react(type: string): void {
    this.showReactionPicker = false;
    this.postService.react(this.post.id, type).subscribe({
      next: res => {
        if (!res) {
          // Toggle off
          this.post.currentUserReaction = undefined;
        } else {
          this.post.currentUserReaction = res.type;
        }
        this.reloadPost();
      }
    });
  }

  currentReactionEmoji(): string {
    return this.post.currentUserReaction
      ? REACTION_EMOJIS[this.post.currentUserReaction] || '👍'
      : '👍';
  }

  // --- Commentaires ---

  toggleComments(): void {
    this.showComments = !this.showComments;
    if (this.showComments && this.comments.length === 0) {
      this.loadComments();
    }
  }

  loadComments(): void {
    this.loadingComments = true;
    this.commentService.getComments(this.post.id).subscribe({
      next: res => {
        this.comments = res.content;
        this.loadingComments = false;
      }
    });
  }

  addComment(): void {
    if (!this.newComment.trim()) return;
    this.submittingComment = true;
    this.commentService.addComment(this.post.id, { content: this.newComment }).subscribe({
      next: comment => {
        this.comments.unshift(comment);
        this.post.commentCount++;
        this.newComment = '';
        this.submittingComment = false;
      }
    });
  }

  deleteComment(comment: Comment): void {
    if (!confirm('Supprimer ce commentaire ?')) return;
    this.commentService.deleteComment(this.post.id, comment.id).subscribe({
      next: () => {
        this.comments = this.comments.filter(c => c.id !== comment.id);
        this.post.commentCount--;
      }
    });
  }

  // --- Edition du post ---

  startEdit(): void {
    this.editContent = this.post.content;
    this.editMode = true;
  }

  saveEdit(): void {
    this.postService.updatePost(this.post.id, {
      content: this.editContent,
      mediaUrl: this.post.mediaUrl
    }).subscribe({
      next: updated => {
        this.post.content = updated.content;
        this.editMode = false;
      }
    });
  }

  // --- Suppression ---

  deletePost(): void {
    if (!confirm('Supprimer cette publication et tous ses commentaires ?')) return;
    this.postService.deletePost(this.post.id).subscribe({
      next: () => this.postDeleted.emit(this.post.id)
    });
  }

  // --- Signalement ---

  submitReport(): void {
    if (!this.reportReason) return;
    this.postService.react(this.post.id, this.reportReason).subscribe(); // placeholder
    // Utiliser ReportService dans un vrai projet
    this.showReportModal = false;
    this.reportReason = '';
    alert('Signalement envoyé. Merci !');
  }

  // --- Helpers ---

  private reloadPost(): void {
    this.postService.getPost(this.post.id).subscribe(p => { this.post = p; });
  }

  onTagClick(tag: string): void {
    this.tagClicked.emit(tag);
  }

  formatCount(n: number): string {
    if (n >= 1000) return (n / 1000).toFixed(1) + 'k';
    return n.toString();
  }
}
