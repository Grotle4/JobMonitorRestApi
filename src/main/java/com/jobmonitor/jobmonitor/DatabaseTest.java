package com.jobmonitor.jobmonitor;

import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.EntryRepository;
import com.jobmonitor.jobmonitor.repositories.JobRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DatabaseTest implements CommandLineRunner {

    private final JobRepository jobRepository;
    private final EntryRepository entryRepository;

    public DatabaseTest(JobRepository jobRepository, EntryRepository entryRepository) {
        this.jobRepository = jobRepository;
        this.entryRepository = entryRepository;
    }

    @Override
    public void run(String... args) {

        JobRecord job = new JobRecord();

        job.setStatus("PENDING");
        job.setTotalRecords(7000);
        job.setValidRecords(0);
        job.setRejectedRecords(0);

        JobRecord savedJob = jobRepository.save(job);

        EntryRecord entry = new EntryRecord();

        entry.setCustomerId(302);
        entry.setJob(job);

        EntryRecord savedEntry = entryRepository.save(entry);

        System.out.println("Saved Job ID: " + savedJob.getId());

    }
}