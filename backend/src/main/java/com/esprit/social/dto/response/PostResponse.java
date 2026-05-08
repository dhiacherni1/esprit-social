package com.esprit.social.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Data @Builder
public class PostResponse {
    private Long id;
    private Long authorId;
    private String authorName;
    private String content;
    private String mediaUrl;
    private String status;
    private Set<String> tags;
    private long commentCount;
    private long reactionCount;
    /** ex: {"LIKE": 5, "LOVE": 2} */
    private Map<String, Long> reactionSummary;
    /** Type de réaction de l'utilisateur courant (null si pas réagi) */
    private String currentUserReaction;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
