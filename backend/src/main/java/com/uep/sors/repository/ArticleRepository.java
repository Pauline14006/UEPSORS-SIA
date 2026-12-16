package com.uep.sors.repository;

import com.uep.sors.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    // Newest first, by the date each story was first published.
    List<Article> findByCategoryOrderByPublishedAtDesc(String category);
    List<Article> findByOrganizationIdOrderByPublishedAtDesc(Long organizationId);
    List<Article> findAllByOrderByPublishedAtDesc();
    List<Article> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrderByPublishedAtDesc(String title, String content);
}