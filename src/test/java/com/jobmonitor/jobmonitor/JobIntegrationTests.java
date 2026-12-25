package com.jobmonitor.jobmonitor;

import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.EntryBatchRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doReturn;

class JobIntegrationTests extends IntegrationTestSupport {

    // Behaves like the real repository unless a test stubs it
    @MockitoSpyBean
    private EntryBatchRepository entryBatchRepository;

    @Test
    void createJobTest() throws Exception {
        JobRecord job = findJob(createJobAndGetId());

        assertEquals("COMPLETED", job.getStatus());
        assertNotNull(job.getTimeRan());
        assertNotNull(job.getTimeCompleted());
        assertFalse(job.getTimeCompleted().isBefore(job.getTimeRan()));

        assertEquals(TOTAL_ENTRIES, job.getTotalEntries());
        assertEquals(job.getTotalEntries(), job.getValidEntries() + job.getInvalidEntries());

        assertEquals(job.getTotalEntries(), findEntries(job).getTotalElements());

        assertHasFile(outputDir.resolve("passed"));
        assertHasFile(outputDir.resolve("failed"));
        assertHasFile(outputDir.resolve("summary"));
    }

    @Test
    void filesWithBadStructureAreRejectedTest() throws Exception {
        Files.writeString(inputDir.resolve("bad_header.csv"), "id|name\n1|Dylan\n");
        Files.writeString(inputDir.resolve("blank.csv"), "");

        JsonNode response = createJob();
        JobRecord job = findJob(response.get("jobId").asInt());

        assertEquals(2, job.getRejectedEntries());
        assertEquals(TOTAL_ENTRIES, job.getTotalEntries()); // only the good file contributes rows
        assertEquals("COMPLETED", job.getStatus());
        assertHasFile(outputDir.resolve("invalid"));
    }

    @Test
    void emptyInputDirectoryCompletesWithNoEntriesTest() throws Exception {
        Files.delete(inputDir.resolve("customers_A.csv"));

        JobRecord job = findJob(createJobAndGetId());

        assertEquals("COMPLETED", job.getStatus());
        assertEquals(0, job.getTotalEntries());
        assertEquals(0, entryRepository.count());
    }

    @Test
    void failedBatchInsertMarksJobCompletedWithErrorsTest() throws Exception {
        doReturn(false).when(entryBatchRepository).batchInsert(anyList());

        JobRecord job = findJob(createJobAndGetId());

        assertEquals("COMPLETED_WITH_ERRORS", job.getStatus());
        assertEquals(0, entryRepository.count());
    }

    @Test
    void failedBatchInsertSavesNothingTest() {
        JobRecord job = jobRepository.save(new JobRecord());
        EntryRecord good = entryFor(job, "[]");
        EntryRecord tooLong = entryFor(job, "x".repeat(1000)); // column limit is 900

        assertFalse(entryBatchRepository.batchInsert(List.of(good, tooLong)));
        assertEquals(0, entryRepository.count());
    }

    private EntryRecord entryFor(JobRecord job, String rejectedReason) {
        EntryRecord entry = new EntryRecord();
        entry.setJob(job);
        entry.setRejectedReason(rejectedReason);
        entry.setProcessedAt(java.time.LocalDateTime.now());
        return entry;
    }

    private JobRecord findJob(int jobId) {
        return jobRepository.findById(jobId).orElseThrow();
    }

    private Page<EntryRecord> findEntries(JobRecord job) {
        return entryRepository.findByJob_JobId(job.getId(), Pageable.unpaged());
    }

    private void assertHasFile(Path directory) throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            assertTrue(files.findAny().isPresent(), "No report written to " + directory);
        }
    }
}