export interface Post {
  id: number;
  authorId: number;
  authorName: string;
  content: string;
  mediaUrl?: string;
  status: 'ACTIVE' | 'HIDDEN' | 'DELETED';
  tags: string[];
  commentCount: number;
  reactionCount: number;
  reactionSummary: Record<string, number>;
  currentUserReaction?: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreatePostRequest {
  content: string;
  mediaUrl?: string;
  tags?: string[];
}

export interface UpdatePostRequest {
  content: string;
  mediaUrl?: string;
  tags?: string[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}
