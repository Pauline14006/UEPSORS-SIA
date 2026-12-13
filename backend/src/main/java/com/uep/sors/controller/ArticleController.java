package com.uep.sors.controller;

import com.uep.sors.dto.ArticleDTO;
import com.uep.sors.dto.ArticleRequest;
import com.uep.sors.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    public List<ArticleDTO> getAllArticles() {
        return articleService.getAllArticles();
    }

    @GetMapping("/search")
    public List<ArticleDTO> searchArticles(@RequestParam(name = "q", required = false) String q) {
        return articleService.searchArticles(q);
    }

    @GetMapping("/{id}")
    public ArticleDTO getArticleById(@PathVariable Long id) {
        return articleService.getArticleById(id);
    }

    @GetMapping("/category/{category}")
    public List<ArticleDTO> getByCategory(@PathVariable String category) {
        return articleService.getArticlesByCategory(category);
    }

    @GetMapping("/organization/{organizationId}")
    public List<ArticleDTO> getByOrganization(@PathVariable Long organizationId) {
        return articleService.getArticlesByOrganization(organizationId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PIO', 'EDITOR_IN_CHIEF', 'ADMIN')")
    public ArticleDTO createArticle(@Valid @RequestBody ArticleRequest request) {
        return articleService.createArticle(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PIO', 'EDITOR_IN_CHIEF', 'ADMIN')")
    public ArticleDTO updateArticle(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return articleService.updateArticle(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PIO', 'EDITOR_IN_CHIEF', 'ADMIN')")
    public ResponseEntity<Void> deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }
}
