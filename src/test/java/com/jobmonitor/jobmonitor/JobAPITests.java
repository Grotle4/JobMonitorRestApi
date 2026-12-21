package com.jobmonitor.jobmonitor;

import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.records.JobRecord;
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
import org.springframework.test.web.servlet.ResultMatcher;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.print.attribute.standard.Media;

import java.io.UnsupportedEncodingException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class JobAPITests {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createJobTest() throws Exception{
        mockMvc.perform(post("/api/jobs")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jobId").isNumber())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalEntries").value(0))
                .andExpect(jsonPath("$.validEntries").value(0))
                .andExpect(jsonPath("$.rejectedEntries").value(0))
                .andExpect(jsonPath("$.timeStarted").isEmpty())
                .andExpect(jsonPath("$.timeCompleted").isEmpty());
    }

    @Test
    void retrieveJobTest() throws Exception{
        MvcResult result = mockMvc.perform(post("/api/jobs")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(response);

        int jobId = json.get("jobId").asInt();

        mockMvc.perform(get("/api/jobs/" + jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobId").value(jobId))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalEntries").value(0));
    }

    @Test
    void retrieveAllJobsTest() throws Exception{
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/jobs")
                            .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                            .content("{}"))
                    .andExpect(status().isCreated());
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
            mockMvc.perform(post("/api/jobs")
                            .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                            .content("{}"))
                    .andExpect(status().isCreated());
        }
        
        mockMvc.perform(get("/api/jobs?page=1&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.number").value(1));
    }

    @Test
    void nonexistentJobsTest() throws Exception{
        mockMvc.perform(get("/api/jobs/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void databasePersistenceTest() throws Exception{
        mockMvc.perform(post("/api/jobs")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content("{}"))
                .andExpect(status().isCreated());

        List<JobRecord> jobs = jobRepository.findAll();

        assertEquals(1, jobs.size());
        assertEquals("PENDING", jobs.getFirst().getStatus());
        assertEquals(0, jobs.getFirst().getTotalEntries());
    }




}
