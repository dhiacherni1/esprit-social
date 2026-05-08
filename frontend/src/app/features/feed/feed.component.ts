import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Post } from '../../core/models/post.model';
import { PostService } from '../../core/services/post.service';
import { AuthService } from '../../core/services/auth.service';
import { PostCardComponent } from '../../shared/components/post-card.component';
import { CreatePostComponent } from '../../shared/components/create-post.component';

@Component({
  selector: 'app-feed',
  standalone: true,
  imports: [CommonModule, FormsModule, PostCardComponent, CreatePostComponent],
  templateUrl: './feed.component.html'
})
export class FeedComponent implements OnInit {
  posts: Post[] = [];
  page = 0;
  totalPages = 1;
  loading = false;
  searchKeyword = '';
  activeTag = '';

  constructor(
    public postService: PostService,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    this.loadFeed();
  }

  loadFeed(): void {
    this.loading = true;
    this.postService.getFeed(this.page).subscribe({
      next: res => {
        this.posts = res.content;
        this.totalPages = res.totalPages;
        this.loading = false;
      },
      error: () => { this.loading = false; }
    });
  }

  onSearch(): void {
    if (!this.searchKeyword.trim()) {
      this.loadFeed();
      return;
    }
    this.loading = true;
    this.postService.search(this.searchKeyword).subscribe({
      next: res => {
        this.posts = res.content;
        this.totalPages = res.totalPages;
        this.loading = false;
      }
    });
  }

  filterByTag(tag: string): void {
    this.activeTag = tag;
    this.loading = true;
    this.postService.getByTag(tag).subscribe({
      next: res => {
        this.posts = res.content;
        this.totalPages = res.totalPages;
        this.loading = false;
      }
    });
  }

  onPostCreated(newPost: Post): void {
    this.posts.unshift(newPost);
  }

  onPostDeleted(postId: number): void {
    this.posts = this.posts.filter(p => p.id !== postId);
  }

  prevPage(): void {
    if (this.page > 0) { this.page--; this.loadFeed(); }
  }

  nextPage(): void {
    if (this.page < this.totalPages - 1) { this.page++; this.loadFeed(); }
  }
}
