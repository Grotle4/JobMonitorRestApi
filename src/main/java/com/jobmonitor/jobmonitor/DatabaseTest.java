package com.jobmonitor.jobmonitor;

import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.JobRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseTest implements CommandLineRunner {

    private final JobRepository jobRepository;

    public DatabaseTest(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Override
    public void run(String... args) {

        JobRecord job = new JobRecord();

        job.setStatus("PENDING");
        job.setId(205);
        job.setTotalRecords(7000);
        job.setValidRecords(0);
        job.setRejectedRecords(0);

        JobRecord savedJob = jobRepository.save(job);

        System.out.println("Saved Job ID: " + savedJob.getId());

    }
}