package com.jobmonitor.jobmonitor;

import com.jobmonitor.jobmonitor.dtos.JobRequest;
import com.jobmonitor.jobmonitor.repositories.EntryRepository;
import com.jobmonitor.jobmonitor.repositories.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class IntegrationTestSupport {

    // Expected results for one job run against src/test/resources/test1.csv
    static final int TOTAL_ENTRIES = 12;
    static final int VALID_ENTRIES = 1;
    static final int INVALID_ENTRIES = 11;
    static final int CUSTOMER_ID = 4304;
    static final int CUSTOMER_ENTRIES = 11;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    JobRepository jobRepository;

    @Autowired
    EntryRepository entryRepository;

    @TempDir
    Path tempDir;

    Path inputDir;
    Path outputDir;

    @BeforeEach
    void setUpWorkspace() throws IOException {
        entryRepository.deleteAllInBatch();
        jobRepository.deleteAllInBatch();

        inputDir = Files.createDirectory(tempDir.resolve("input"));
        outputDir = Files.createDirectory(tempDir.resolve("output"));
        Files.copy(Path.of("src/test/resources/test1.csv"), inputDir.resolve("customers_A.csv"));
    }

    ResultActions postJob(String inputDirectory, String outputDirectory) throws Exception {
        JobRequest request = new JobRequest();
        request.setInputDirectory(inputDirectory);
        request.setOutputDirectory(outputDirectory);

        return mockMvc.perform(post("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    JsonNode createJob() throws Exception {
        String body = postJob(inputDir.toString(), outputDir.toString())
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(body);
    }

    int createJobAndGetId() throws Exception {
        return createJob().get("jobId").asInt();
    }
}