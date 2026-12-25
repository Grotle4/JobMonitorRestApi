package com.jobmonitor.jobmonitor;

import com.jobmonitor.jobmonitor.records.JobRecord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class JobAPITests extends IntegrationTestSupport {

    @Test
    void createJobTest() throws Exception {
        postJob(inputDir.toString(), outputDir.toString())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jobId").isNumber())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.totalEntries").value(TOTAL_ENTRIES))
                .andExpect(jsonPath("$.validEntries").value(VALID_ENTRIES))
                .andExpect(jsonPath("$.invalidEntries").value(INVALID_ENTRIES))
                .andExpect(jsonPath("$.rejectedEntries").value(0))
                .andExpect(jsonPath("$.timeStarted").isNotEmpty())
                .andExpect(jsonPath("$.timeCompleted").isNotEmpty());
    }

    @Test
    void retrieveJobTest() throws Exception {
        int jobId = createJobAndGetId();

        mockMvc.perform(get("/api/jobs/" + jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobId").value(jobId))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.totalEntries").value(TOTAL_ENTRIES))
                .andExpect(jsonPath("$.validEntries").value(VALID_ENTRIES))
                .andExpect(jsonPath("$.invalidEntries").value(INVALID_ENTRIES));
    }

    @Test
    void retrieveAllJobsTest() throws Exception {
        for (int i = 0; i < 3; i++) {
            createJob();
        }

        mockMvc.perform(get("/api/jobs?page=0&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    void retrieveSecondPageOfJobsTest() throws Exception {
        for (int i = 0; i < 3; i++) {
            createJob();
        }

        mockMvc.perform(get("/api/jobs?page=1&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.number").value(1));
    }

    @Test
    void nonexistentJobsTest() throws Exception {
        mockMvc.perform(get("/api/jobs/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Job not found: 999999"));
    }

    @Test
    void databasePersistenceTest() throws Exception {
        createJob();

        List<JobRecord> jobs = jobRepository.findAll();

        assertEquals(1, jobs.size());
        assertEquals("COMPLETED", jobs.getFirst().getStatus());
        assertEquals(TOTAL_ENTRIES, jobs.getFirst().getTotalEntries());
    }

    @Test
    void blankInputDirectoryIsRejectedTest() throws Exception {
        postJob("", outputDir.toString())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Invalid input path")));

        assertEquals(0, jobRepository.count());
    }

    @Test
    void missingOutputDirectoryIsRejectedTest() throws Exception {
        postJob(inputDir.toString(), tempDir.resolve("does-not-exist").toString())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Invalid output path")));

        assertEquals(0, jobRepository.count());
    }

    @Test
    void jobStatsTest() throws Exception {
        int jobId = createJobAndGetId();

        for (String path : List.of("/api/jobs/" + jobId + "/stats",
                                   "/api/jobs/" + jobId + "/entries/stats")) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.jobId").value(jobId))
                    .andExpect(jsonPath("$.filesProcessed").value(1))
                    .andExpect(jsonPath("$.totalEntries").value(TOTAL_ENTRIES))
                    .andExpect(jsonPath("$.validPercentage").value(8.33));
        }

        mockMvc.perform(get("/api/jobs/999999/stats"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownPathsReturnNotFoundTest() throws Exception {
        mockMvc.perform(get("/api/jobs/1/nope"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/entries/nope/nope"))
                .andExpect(status().isNotFound());
    }
}
