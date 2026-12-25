package com.jobmonitor.jobmonitor;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestPropertySource(properties = {
        "jobmonitor.api-key=test-key",
        "jobmonitor.allowed-base-dir=src/test/resources"
})
class SecurityTests extends IntegrationTestSupport {

    @Test
    void requestWithoutValidKeyIsRejectedTest() throws Exception {
        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/jobs").header("X-API-Key", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithKeyIsAcceptedTest() throws Exception {
        mockMvc.perform(get("/api/jobs").header("X-API-Key", "test-key"))
                .andExpect(status().isOk());
    }

    @Test
    void directoryOutsideAllowedBaseIsRejectedTest() throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "inputDirectory", inputDir.toString(),
                "outputDirectory", outputDir.toString()));

        mockMvc.perform(post("/api/jobs")
                        .header("X-API-Key", "test-key")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("outside the allowed directory")));

        assertEquals(0, jobRepository.count());
    }
}
