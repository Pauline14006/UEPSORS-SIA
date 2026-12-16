package com.uep.sors.service;

import com.uep.sors.config.CacheConfig;
import com.uep.sors.dto.ArticleDTO;
import com.uep.sors.dto.ArticleRequest;
import com.uep.sors.entity.Article;
import com.uep.sors.entity.User;
import com.uep.sors.exception.NotFoundException;
import com.uep.sors.repository.ArticleRepository;
import com.uep.sors.repository.OrganizationRepository;
import com.uep.sors.security.CurrentUser;
import com.uep.sors.security.OfficerScope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final OrganizationRepository organizationRepository;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.ARTICLES, unless = "#result.isEmpty()")
    public List<ArticleDTO> getAllArticles() {
        log.info("Cache miss: loading articles from the database");
        return articleRepository.findAllByOrderByPublishedAtDesc().stream().map(ArticleDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public ArticleDTO getArticleById(Long id) {
        return articleRepository.findById(id).map(ArticleDTO::from)
                .orElseThrow(() -> new NotFoundException("Article not found"));
    }

    @Transactional(readOnly = true)
    public List<ArticleDTO> getArticlesByCategory(String category) {
        return articleRepository.findByCategoryOrderByPublishedAtDesc(category).stream().map(ArticleDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ArticleDTO> getArticlesByOrganization(Long organizationId) {
        return articleRepository.findByOrganizationIdOrderByPublishedAtDesc(organizationId).stream().map(ArticleDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ArticleDTO> searchArticles(String query) {
        if (query == null || query.isBlank()) return getAllArticles();
        String q = query.trim();
        return articleRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrderByPublishedAtDesc(q, q)
                .stream().map(ArticleDTO::from).toList();
    }

    @Transactional
    @CacheEvict(value = CacheConfig.ARTICLES, allEntries = true)
    public ArticleDTO createArticle(ArticleRequest request) {
        User author = currentUser.get();
        Article a = new Article();
        a.setAuthor(author);
        apply(a, request, author);
        return ArticleDTO.from(articleRepository.save(a));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.ARTICLES, allEntries = true)
    public ArticleDTO updateArticle(Long id, ArticleRequest request) {
        Article a = articleRepository.findById(id).orElseThrow(() -> new NotFoundException("Article not found"));
        User user = currentUser.get();
        checkOwnership(a, user);
        apply(a, request, user);
        return ArticleDTO.from(articleRepository.save(a));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.ARTICLES, allEntries = true)
    public void deleteArticle(Long id) {
        Article a = articleRepository.findById(id).orElseThrow(() -> new NotFoundException("Article not found"));
        checkOwnership(a, currentUser.get());
        articleRepository.delete(a);
    }

    /** Officers may only change articles within their scope (see OfficerScope). */
    private static void checkOwnership(Article a, User user) {
        OfficerScope.check(user, a.getOrganization() == null ? null : a.getOrganization().getId(), "articles");
    }

    private void apply(Article a, ArticleRequest r, User user) {
        a.setTitle(r.title());
        a.setContent(r.content());
        a.setCategory(r.category());
        a.setImageUrl(r.imageUrl());
        a.setSourceUrl(r.sourceUrl() == null || r.sourceUrl().isBlank() ? null : r.sourceUrl().trim());
        Long orgId = OfficerScope.target(user, r.organizationId(), "articles");
        a.setOrganization(orgId == null ? null : organizationRepository.findById(orgId)
                .orElseThrow(() -> new NotFoundException("Organization not found")));
    }
}
