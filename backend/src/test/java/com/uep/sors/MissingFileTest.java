package com.uep.sors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** A file that does not exist (browsers ask for /favicon.ico on their own) answers 404, not a 500 error. */
class MissingFileTest extends IntegrationTestBase {

    @Test
    @DisplayName("A missing file answers 404 Not found")
    void missingFileIsNotFound() throws Exception {
        mvc.perform(get("/favicon.ico"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}
