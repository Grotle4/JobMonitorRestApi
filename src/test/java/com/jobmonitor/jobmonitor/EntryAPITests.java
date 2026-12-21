package com.jobmonitor.jobmonitor;

import com.jobmonitor.jobmonitor.dtos.JobRequest;
import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.EntryRepository;
import com.jobmonitor.jobmonitor.repositories.JobRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EntryAPITests {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private EntryRepository entryRepository;


    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

//    @Test
//    void createEntryTest() throws Exception{
//        mockMvc.perform(post("/api/jobs")
//                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
//                        .content("{}"))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.customerId").isNumber())
//                .andExpect(jsonPath("$.jobId").isNumber())
//                .andExpect(jsonPath("$.validity").value(1))
//                .andExpect(jsonPath("$.processedAt").isEmpty())
//                .andExpect(jsonPath("$.sourceFile").isEmpty());
//    }

    @Test
    @Transactional
    void retrieveEntriesTest() throws Exception{
        MvcResult result = mockMvc.perform(post("/api/jobs")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();


        String response = result.getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(response);

        int jobId = json.get("jobId").asInt();
        int entryId = 1;

        mockMvc.perform(get("/api/entries/" + entryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entryId").value(entryId))
                .andExpect(jsonPath("$.jobId").value(jobId));
    }

    @Test
    @Transactional
    void retrieveAllEntriesTest() throws Exception{
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/jobs")
                            .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                            .content("{}"))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/entries?page=0&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(15))
                .andExpect(jsonPath("$.totalPages").value(8))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    @Transactional
    void retrieveSecondPageOfEntriesTest() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/jobs")
                            .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                            .content("{}"))
                    .andExpect(status().isCreated());
        }
        
        mockMvc.perform(get("/api/entries?page=1&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(15))
                .andExpect(jsonPath("$.totalPages").value(8))
                .andExpect(jsonPath("$.number").value(1));
    }

    @Test
    void nonexistentEntriesTest() throws Exception{
        mockMvc.perform(get("/api/entries/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void databasePersistenceTest() throws Exception{
        mockMvc.perform(post("/api/jobs")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content("{}"))
                .andExpect(status().isCreated());

        List<JobRecord> jobs = jobRepository.findAll();
        List<EntryRecord> entries = entryRepository.findAll();

        for(JobRecord job:jobs){
            System.out.println(job.getId());
        }

        for(EntryRecord entry:entries){
            System.out.println(entry.getEntryId());
        }

        assertEquals(5, entries.size());
        assertEquals(jobs.getFirst().getId(), entries.getFirst().getJobId());
        assertEquals(6, entries.getFirst().getEntryId());
    }




}
