package com.uep.sors.dto;

import com.uep.sors.entity.Article;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Read model for articles. authorName is joined from users through author_id. */
public record ArticleDTO(Long id, String title, String content, String category, String imageUrl,
                         Long organizationId, String organizationName, Long authorId, String authorName,
                         LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime publishedAt,
                         String sourceUrl) implements Serializable {

    public static ArticleDTO from(Article a) {
        return new ArticleDTO(a.getId(), a.getTitle(), a.getContent(), a.getCategory(), a.getImageUrl(),
                a.getOrganization() == null ? null : a.getOrganization().getId(),
                a.getOrganization() == null ? null : a.getOrganization().getName(),
                a.getAuthor() == null ? null : a.getAuthor().getId(),
                a.getAuthor() == null ? null : a.getAuthor().getFullName(),
                a.getCreatedAt(), a.getUpdatedAt(), a.getPublishedAt(), a.getSourceUrl());
    }
}
