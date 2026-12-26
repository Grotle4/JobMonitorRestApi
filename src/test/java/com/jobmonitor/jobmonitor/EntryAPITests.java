package com.jobmonitor.jobmonitor;

import com.jobmonitor.jobmonitor.records.EntryRecord;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EntryAPITests extends IntegrationTestSupport {

    @Test
    void createEntryTest() throws Exception {
        createJob();

        mockMvc.perform(get("/api/entries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(TOTAL_ENTRIES));
    }

    @Test
    void retrieveEntriesTest() throws Exception {
        int jobId = createJobAndGetId();

        int entryId = entryRepository.findAll().getFirst().getEntryId();

        mockMvc.perform(get("/api/entries/" + entryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entryId").value(entryId))
                .andExpect(jsonPath("$.jobId").value(jobId));
    }

    @Test
    void retrieveAllEntriesTest() throws Exception {
        for (int i = 0; i < 3; i++) {
            createJob();
        }

        mockMvc.perform(get("/api/entries?page=0&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3 * TOTAL_ENTRIES))
                .andExpect(jsonPath("$.totalPages").value(18))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    void retrieveSecondPageOfEntriesTest() throws Exception {
        for (int i = 0; i < 3; i++) {
            createJob();
        }

        mockMvc.perform(get("/api/entries?page=1&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3 * TOTAL_ENTRIES))
                .andExpect(jsonPath("$.totalPages").value(18))
                .andExpect(jsonPath("$.number").value(1));
    }

    @Test
    void nonexistentEntriesTest() throws Exception {
        mockMvc.perform(get("/api/entries/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Entry not found: 999999"));
    }

    @Test
    void databasePersistenceTest() throws Exception {
        int jobId = createJobAndGetId();

        List<EntryRecord> entries = entryRepository
                .findByJob_JobId(jobId, Pageable.unpaged())
                .getContent();

        assertEquals(TOTAL_ENTRIES, entries.size());
        assertEquals(VALID_ENTRIES, entries.stream().filter(EntryRecord::getValidity).count());

        EntryRecord valid = entries.stream()
                .filter(EntryRecord::getValidity)
                .findFirst()
                .orElseThrow();

        assertEquals(CUSTOMER_ID, valid.getCustomerId());
        assertEquals("[]", valid.getRejectedReason());
        assertEquals(inputDir.resolve("customers_A.csv").toString(), valid.getSourceFile());
    }

    @Test
    void retrieveEntriesTestByCustomerId() throws Exception {
        createJob();

        mockMvc.perform(get("/api/entries/customer/" + CUSTOMER_ID + "?page=0&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(CUSTOMER_ENTRIES))
                .andExpect(jsonPath("$.totalPages").value(6))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    void filterEntriesByValidityTest() throws Exception {
        createJob();
        createJob();

        mockMvc.perform(get("/api/entries/valid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2 * VALID_ENTRIES));

        mockMvc.perform(get("/api/entries/invalid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2 * INVALID_ENTRIES));
    }

    @Test
    void retrieveEntriesScopedToJobTest() throws Exception {
        int jobId = createJobAndGetId();
        createJob(); // a second job whose entries must not leak into the first

        String base = "/api/jobs/" + jobId + "/entries";

        mockMvc.perform(get(base))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(TOTAL_ENTRIES));

        mockMvc.perform(get(base + "/valid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(VALID_ENTRIES));

        mockMvc.perform(get(base + "/invalid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(INVALID_ENTRIES));
    }
}