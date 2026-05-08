package com.esprit.social.controller;

import com.esprit.social.dto.request.CreatePostRequest;
import com.esprit.social.dto.request.UpdatePostRequest;
import com.esprit.social.dto.response.PageResponse;
import com.esprit.social.dto.response.PostResponse;
import com.esprit.social.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // =========================================================
    //  FrontOffice – Fil social
    // =========================================================

    /** GET /api/posts?page=0&size=10 → Fil d'actualité paginé */
    @GetMapping
    public ResponseEntity<PageResponse<PostResponse>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(postService.getFeed(page, size));
    }

    /** GET /api/posts/{id} → Détail d'un post */
    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPost(id));
    }

    /** GET /api/posts/user/{userId} → Posts d'un utilisateur */
    @GetMapping("/user/{userId}")
    public ResponseEntity<PageResponse<PostResponse>> getPostsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(postService.getPostsByUser(userId, page, size));
    }

    /** GET /api/posts/search?keyword=java → Recherche */
    @GetMapping("/search")
    public ResponseEntity<PageResponse<PostResponse>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(postService.searchPosts(keyword, page, size));
    }

    /** GET /api/posts/tag/{tagName} → Par hashtag */
    @GetMapping("/tag/{tagName}")
    public ResponseEntity<PageResponse<PostResponse>> getByTag(
            @PathVariable String tagName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(postService.getPostsByTag(tagName, page, size));
    }

    /** POST /api/posts → Créer un post (utilisateur authentifié) */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody CreatePostRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(req));
    }

    /** PUT /api/posts/{id} → Modifier un post (auteur ou admin) */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePostRequest req) {
        return ResponseEntity.ok(postService.updatePost(id, req));
    }

    /** DELETE /api/posts/{id} → Supprimer un post (auteur ou admin) – cascade sur comments + reactions */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.noContent().build();
    }

    // =========================================================
    //  BackOffice – Administration
    // =========================================================

    /** GET /api/posts/admin/all → Tous les posts (ADMIN) */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<PostResponse>> getAllAdmin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(postService.getAllPostsAdmin(page, size));
    }

    /** PATCH /api/posts/admin/{id}/hide → Masquer un post */
    @PatchMapping("/admin/{id}/hide")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PostResponse> hidePost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.hidePost(id));
    }

    /** PATCH /api/posts/admin/{id}/restore → Restaurer un post */
    @PatchMapping("/admin/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PostResponse> restorePost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.restorePost(id));
    }
}
