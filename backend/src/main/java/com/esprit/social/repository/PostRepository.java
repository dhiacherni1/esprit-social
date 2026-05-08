package com.esprit.social.repository;

import com.esprit.social.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    /** Fil principal : tous les posts ACTIVE, triés du plus récent */
    Page<Post> findByStatusOrderByCreatedAtDesc(Post.PostStatus status, Pageable pageable);

    /** Posts d'un auteur précis */
    Page<Post> findByAuthorIdAndStatusOrderByCreatedAtDesc(Long authorId, Post.PostStatus status, Pageable pageable);

    /** Recherche full-text simple dans le contenu */
    @Query("SELECT p FROM Post p WHERE p.status = 'ACTIVE' AND LOWER(p.content) LIKE LOWER(CONCAT('%',:keyword,'%')) ORDER BY p.createdAt DESC")
    Page<Post> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /** Posts contenant un tag précis */
    @Query("SELECT p FROM Post p JOIN p.tags t WHERE t.name = :tagName AND p.status = 'ACTIVE' ORDER BY p.createdAt DESC")
    Page<Post> findByTagName(@Param("tagName") String tagName, Pageable pageable);

    /** Comptage des posts d'un user dans une fenêtre de temps (rate limiting) */
    long countByAuthorIdAndCreatedAtAfter(Long authorId, LocalDateTime since);

    /** Tous les posts (admin) */
    Page<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
