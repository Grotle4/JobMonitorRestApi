package com.jobmonitor.jobmonitor.services;

import com.jobmonitor.jobmonitor.dtos.JobRequest;
import com.jobmonitor.jobmonitor.dtos.JobResponse;
import com.jobmonitor.jobmonitor.dtos.JobStatsResponse;
import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.JobRepository;
import engine.BatchProcessingEngine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Objects;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final ProcessingService processingService;

    public JobService(JobRepository repository, ProcessingService processingService){
        this.jobRepository = repository;
        this.processingService = processingService;
    }


    public JobResponse createJob(JobRequest request){

        JobRecord job = new JobRecord();

        job.setStatus("PENDING");
        job.setTotalRecords(0);
        job.setValidRecords(0);
        job.setInvalidRecords(0);
        job.setRejectedEntries(0);
        job.setFilesProcessed(0);
        job.setTimeRan(LocalDateTime.now());


        BatchProcessingEngine.ProcessingSummary summary = new BatchProcessingEngine.ProcessingSummary(
                0,
                0,
                0,
                0,
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>()
        );
        JobRecord savedJob = jobRepository.save(job);

        try {
            summary = processingService.processJob(
                    Path.of(request.getInputDirectory()),
                    Path.of(request.getOutputDirectory()));
        }
        catch (Exception e){
            savedJob.setStatus("ERROR");
        }

        int id = savedJob.getId();
        String status = savedJob.getStatus();

        LocalDateTime completedTime = LocalDateTime.now();

        JobRecord recoveredJob = jobRepository.findByJobId(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        recoveredJob.setStatus(status);


        try {
            recoveredJob.setFilesProcessed(summary.filesProcessed());
            recoveredJob.setTotalRecords(summary.totalEntries());
            recoveredJob.setValidRecords(summary.validEntries());
            recoveredJob.setInvalidRecords(summary.invalidEntries());
            recoveredJob.setRejectedEntries(summary.rejectedEntries().size());
        }
        catch (Exception e){
            recoveredJob.setTotalRecords(0);
            recoveredJob.setValidRecords(0);
            recoveredJob.setInvalidRecords(0);
            recoveredJob.setRejectedEntries(0);
            recoveredJob.setTimeCompleted(completedTime);
            recoveredJob.setStatus("ERROR");
         }
        jobRepository.save(recoveredJob);

        JobResponse response = new JobResponse();

        response.setJobId(recoveredJob.getId());
        response.setStatus(recoveredJob.getStatus());
        response.setTimeStarted(recoveredJob.getTimeRan());
        response.setTimeCompleted(recoveredJob.getTimeCompleted());
        response.setRejectedEntries(recoveredJob.getRejectedEntries());
        response.setValidEntries(recoveredJob.getValidEntries());
        response.setInvalidEntries(recoveredJob.getInvalidEntries());
        response.setRejectedEntries(recoveredJob.getRejectedEntries());
        response.setTotalEntries(recoveredJob.getTotalEntries());
        response.setJob(job);
        response.setAllFiles(summary.passedRows(), summary.failedRows());

        return response;
    }

    public JobResponse jobComplete(JobResponse job, boolean successful){
        LocalDateTime completedTime = LocalDateTime.now();
        JobRecord recoveredJob = jobRepository.findByJobId(job.getJobId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        recoveredJob.setTimeCompleted(completedTime);
        if (successful){
            recoveredJob.setStatus("COMPLETED");
            job.setStatus("COMPLETED");
        }
        else{
            recoveredJob.setStatus("COMPLETED_WITH_ERRORS");
            job.setStatus("COMPLETED_WITH_ERRORS");
        }

        jobRepository.save(recoveredJob);
        return job;
    }

    public Page<JobResponse> getAllJobs(Pageable pageable){
        Page<JobRecord> jobs = jobRepository.findAll(pageable);

        return jobs.map(job -> {
            JobResponse response = new JobResponse();

            response.setJobId(job.getId());
            response.setStatus(job.getStatus());
            response.setTimeStarted(job.getTimeRan());
            response.setTimeCompleted(job.getTimeCompleted());
            response.setRejectedEntries(job.getRejectedEntries());
            response.setValidEntries(job.getValidEntries());
            response.setInvalidEntries(job.getInvalidEntries());
            response.setTotalEntries(job.getTotalEntries());
            return response;
        });
    }


    public JobResponse findJobId(int jobId){
        JobRecord job = jobRepository.findByJobId(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found: " + jobId
                ));

        JobResponse response = new JobResponse();

        response.setJobId(job.getId());
        response.setStatus(job.getStatus());
        response.setTimeStarted(job.getTimeRan());
        response.setTimeCompleted(job.getTimeCompleted());
        response.setRejectedEntries(job.getRejectedEntries());
        response.setValidEntries(job.getValidEntries());
        response.setInvalidEntries(job.getInvalidEntries());
        response.setTotalEntries(job.getTotalEntries());

        return response;
    }

    public JobStatsResponse getJobStats(int jobId){
        JobRecord job = jobRepository.findByJobId(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found: " + jobId
                ));

        int total = job.getTotalEntries();
        double validPercentage = total == 0
                ? 0.0
                : Math.round(job.getValidEntries() * 10000.0 / total) / 100.0;

        Long durationMillis = job.getTimeRan() == null || job.getTimeCompleted() == null
                ? null
                : Duration.between(job.getTimeRan(), job.getTimeCompleted()).toMillis();

        return new JobStatsResponse(
                job.getId(),
                job.getStatus(),
                job.getFilesProcessed(),
                job.getRejectedEntries(),
                total,
                job.getValidEntries(),
                job.getInvalidEntries(),
                validPercentage,
                durationMillis
        );
    }

}
