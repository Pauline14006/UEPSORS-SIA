package com.uep.sors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A file that does not exist (browsers ask for /favicon.ico on their own) answers 404, not a 500 error.
 * A browser asking for a missing page gets a "page not found" page; scripts and the API keep the JSON answer.
 */
class MissingFileTest extends IntegrationTestBase {

    @Test
    @DisplayName("A missing file answers 404 Not found")
    void missingFileIsNotFound() throws Exception {
        mvc.perform(get("/favicon.ico"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("A browser asking for a missing page gets a page, not raw JSON")
    void missingPageShowsTheNotFoundPage() throws Exception {
        mvc.perform(get("/no-such-page.html").accept(MediaType.TEXT_HTML, MediaType.ALL))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("Page Not Found")));
    }
}
