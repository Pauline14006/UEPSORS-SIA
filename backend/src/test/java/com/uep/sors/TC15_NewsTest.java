package com.uep.sors;

import com.uep.sors.repository.OrganizationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-15 (News): stories keep the date they were first published and are listed newest first;
 * each belongs to the organization that posted it, and a link to the original post is optional
 * but must be a full web address. Each test rolls back.
 */
@Transactional
class TC15_NewsTest extends IntegrationTestBase {

    @Autowired OrganizationRepository organizationRepository;
    @Autowired CacheManager cacheManager;

    /** The rollback undoes database changes but not the article cache, so each test starts and ends with it empty. */
    @BeforeEach
    @AfterEach
    void clearCaches() {
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
    }

    private Long orgId(String name) {
        return organizationRepository.findAll().stream().filter(o -> o.getName().equals(name)).findFirst().orElseThrow().getId();
    }

    @Test
    @DisplayName("TC-15 Seeded stories keep their original dates and are listed newest first")
    void newestFirstByPublishedDate() throws Exception {
        mvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12))
                .andExpect(jsonPath("$[0].title").value("Two Years Later, and We Are Still Waiting"))
                .andExpect(jsonPath("$[0].publishedAt").value(org.hamcrest.Matchers.startsWith("2026-12-08")))
                .andExpect(jsonPath("$[0].organizationName").value("Balangaw"))
                .andExpect(jsonPath("$[0].sourceUrl").value(org.hamcrest.Matchers.startsWith("https://www.facebook.com/")))
                .andExpect(jsonPath("$[9].title").value(org.hamcrest.Matchers.startsWith("Kasaysayan sa UEP")))
                .andExpect(jsonPath("$[9].organizationName").value("The Pillar"))
                .andExpect(jsonPath("$[11].publishedAt").value(org.hamcrest.Matchers.startsWith("2025-10-30")));

        mvc.perform(get("/api/articles/organization/" + orgId("The Pillar")))
                .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/articles/organization/" + orgId("Balangaw")))
                .andExpect(jsonPath("$.length()").value(6));
        mvc.perform(get("/api/articles/organization/" + orgId("Red Cross Youth")))
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    @DisplayName("TC-15 A PIO can credit the original Facebook post; the link must be a full address")
    void sourceLink() throws Exception {
        String pio = bearer("pio@uep.edu.ph");
        mvc.perform(post("/api/articles").header("Authorization", pio).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"General assembly\", \"content\": \"Text\", \"category\": \"Event\", \"sourceUrl\": \"facebook post\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.sourceUrl").value("Enter the full link, starting with https://"));

        mvc.perform(post("/api/articles").header("Authorization", pio).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"General assembly\", \"content\": \"Text\", \"category\": \"Event\","
                                + " \"sourceUrl\": \"https://www.facebook.com/uepbalangaw/posts/1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceUrl").value("https://www.facebook.com/uepbalangaw/posts/1"))
                .andExpect(jsonPath("$.organizationName").value("Balangaw"))
                .andExpect(jsonPath("$.publishedAt").exists());

        // A new story is the newest, so it now leads the list.
        mvc.perform(get("/api/articles")).andExpect(jsonPath("$[0].title").value("General assembly"));
    }
}
