package com.uep.sors;

import com.uep.sors.repository.OrganizationRepository;
import com.uep.sors.service.OrganizationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.cache.CacheManager;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-07 (Performance): the second organization list request is served from the cache, not the database. */
class TC07_CacheTest extends IntegrationTestBase {

    @SpyBean OrganizationRepository organizationRepository;
    @Autowired CacheManager cacheManager;
    @Autowired OrganizationService organizationService;

    @Test
    @DisplayName("TC-07 Second GET /api/organizations is served from cache")
    void secondRequestHitsCache() throws Exception {
        cacheManager.getCacheNames().forEach(n -> cacheManager.getCache(n).clear());
        clearInvocations(organizationRepository);

        long start = System.nanoTime();
        mvc.perform(get("/api/organizations")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(12));
        long firstMs = (System.nanoTime() - start) / 1_000_000;

        start = System.nanoTime();
        for (int i = 0; i < 50; i++) {
            mvc.perform(get("/api/organizations")).andExpect(status().isOk());
        }
        long cachedAvgMs = (System.nanoTime() - start) / 1_000_000 / 50;

        verify(organizationRepository, times(1)).findAll();
        System.out.printf("TC-07 first request: %d ms, cached average over 50 requests: %d ms%n", firstMs, cachedAvgMs);
    }
}
