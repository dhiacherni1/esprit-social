package com.esprit.social.controller;

import com.esprit.social.dto.request.CreateCommentRequest;
import com.esprit.social.dto.response.CommentResponse;
import com.esprit.social.dto.response.PageResponse;
import com.esprit.social.service.CommentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /** GET /api/posts/{postId}/comments?page=0&size=20 → Commentaires d'un post */
    @GetMapping
    public ResponseEntity<PageResponse<CommentResponse>> getComments(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(commentService.getCommentsForPost(postId, page, size));
    }

    /** GET /api/posts/{postId}/comments/{commentId} → Détail d'un commentaire */
    @GetMapping("/{commentId}")
    public ResponseEntity<CommentResponse> getComment(@PathVariable Long postId,
                                                       @PathVariable Long commentId) {
        return ResponseEntity.ok(commentService.getComment(commentId));
    }

    /** POST /api/posts/{postId}/comments → Ajouter un commentaire */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long postId,
            @Valid @RequestBody CreateCommentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.addComment(postId, req));
    }

    /** PUT /api/posts/{postId}/comments/{commentId} → Modifier (auteur seulement) */
    @PutMapping("/{commentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @Valid @RequestBody UpdateCommentBody body) {
        return ResponseEntity.ok(commentService.updateComment(commentId, body.getContent()));
    }

    /** DELETE /api/posts/{postId}/comments/{commentId} → Supprimer (auteur ou admin) */
    @DeleteMapping("/{commentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteComment(@PathVariable Long postId,
                                               @PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.noContent().build();
    }

    @Data
    static class UpdateCommentBody {
        @NotBlank(message = "Le contenu est obligatoire")
        @Size(min = 1, max = 1000)
        private String content;
    }
}
