package com.esprit.social.mapper;

import com.esprit.social.dto.response.*;
import com.esprit.social.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper manuel Entity ↔ DTO.
 * Principe : les entités JPA ne sortent jamais du service layer.
 */
@Component
public class SocialMapper {

    // =========================================================
    //  POST
    // =========================================================

    public PostResponse toPostResponse(Post post) {
        return toPostResponse(post, null, Map.of(), 0L);
    }

    public PostResponse toPostResponse(Post post,
                                       String currentUserReaction,
                                       Map<String, Long> reactionSummary,
                                       long commentCount) {
        Set<String> tagNames = post.getTags().stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());

        long totalReactions = reactionSummary.values().stream().mapToLong(Long::longValue).sum();

        return PostResponse.builder()
                .id(post.getId())
                .authorId(post.getAuthor().getId())
                .authorName(post.getAuthor().getFullName())
                .content(post.getContent())
                .mediaUrl(post.getMediaUrl())
                .status(post.getStatus().name())
                .tags(tagNames)
                .commentCount(commentCount)
                .reactionCount(totalReactions)
                .reactionSummary(reactionSummary)
                .currentUserReaction(currentUserReaction)
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }

    public <T> PageResponse<T> toPageResponse(Page<?> page, List<T> content) {
        return PageResponse.<T>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    // =========================================================
    //  COMMENT
    // =========================================================

    public CommentResponse toCommentResponse(Comment comment) {
        List<CommentResponse> replies = comment.getReplies().stream()
                .map(this::toCommentResponse)
                .collect(Collectors.toList());

        return CommentResponse.builder()
                .id(comment.getId())
                .postId(comment.getPost().getId())
                .authorId(comment.getAuthor().getId())
                .authorName(comment.getAuthor().getFullName())
                .content(comment.getContent())
                .parentCommentId(comment.getParentComment() != null ? comment.getParentComment().getId() : null)
                .replies(replies)
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }

    // =========================================================
    //  REACTION
    // =========================================================

    public ReactionResponse toReactionResponse(Reaction reaction) {
        return ReactionResponse.builder()
                .id(reaction.getId())
                .userId(reaction.getUser().getId())
                .userName(reaction.getUser().getFullName())
                .postId(reaction.getPost().getId())
                .type(reaction.getType().name())
                .createdAt(reaction.getCreatedAt())
                .build();
    }

    // =========================================================
    //  REPORT
    // =========================================================

    public ReportResponse toReportResponse(Report report) {
        return ReportResponse.builder()
                .id(report.getId())
                .reporterId(report.getReporter().getId())
                .reporterName(report.getReporter().getFullName())
                .postId(report.getPost() != null ? report.getPost().getId() : null)
                .commentId(report.getComment() != null ? report.getComment().getId() : null)
                .reason(report.getReason().name())
                .description(report.getDescription())
                .status(report.getStatus().name())
                .createdAt(report.getCreatedAt())
                .resolvedAt(report.getResolvedAt())
                .resolvedByName(report.getResolvedBy() != null ? report.getResolvedBy().getFullName() : null)
                .build();
    }
}
