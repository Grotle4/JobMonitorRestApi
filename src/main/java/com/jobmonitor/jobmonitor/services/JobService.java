package com.jobmonitor.jobmonitor.services;

import com.jobmonitor.jobmonitor.dtos.JobResponse;
import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.JobRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.function.EntityResponse;

import java.util.Collections;
import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository repository){
        this.jobRepository = repository;
    }


    public void createJob(){
        JobRecord job = new JobRecord();
        System.out.print("This is running");

        job.setStatus("PENDING");
        job.setTotalRecords(7000);
        job.setValidRecords(0);
        job.setRejectedRecords(0);

        JobRecord savedJob = jobRepository.save(job);
    }


    public JobResponse findJobId(int jobId){
        JobRecord job = jobRepository.findByJobId(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        JobResponse response = new JobResponse();

        response.setJobId(job.getId());
        response.setStatus(job.getStatus());
        response.setTimeCompleted(job.getTimeCompleted());
        response.setTimeStarted(job.getTimeRan());
        response.setRejectedEntries(job.getRejectedEntries());
        response.setValidEntries(job.getValidEntries());
        response.setInvalidEntries(job.getInvalidEntries());
        response.setTotalEntries(job.getTotalEntries());

        return response;
    }

}
