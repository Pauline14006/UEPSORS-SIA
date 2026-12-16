package com.uep.sors.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** An article written by a user, optionally on behalf of an organization. */
@Getter
@Setter
@Entity
@Table(name = "articles")
@org.hibernate.annotations.Check(name = "chk_articles_category",
        constraints = "category IN ('News', 'Event', 'Achievement', 'Announcement')")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, length = 20)
    private String category;

    @Column(length = 500)
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "organization_id", foreignKey = @ForeignKey(name = "fk_articles_organization"))
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "author_id", foreignKey = @ForeignKey(name = "fk_articles_author"))
    private User author;

    /** When the story was first published: the original post date for stories taken from Facebook. Lists sort by it. */
    @Column(name = "published_at", nullable = false)
    @org.hibernate.annotations.ColumnDefault("CURRENT_TIMESTAMP")
    private LocalDateTime publishedAt;

    /** Link to the original post (for example on the organization’s Facebook page); null for stories written here. */
    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (publishedAt == null) {
            publishedAt = createdAt;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
