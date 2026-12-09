package com.jobmonitor.jobmonitor.services;

import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.JobRepository;
import org.springframework.stereotype.Service;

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

        job.setStatus("PENDING");
        job.setTotalRecords(7000);
        job.setValidRecords(0);
        job.setRejectedRecords(0);

        JobRecord savedJob = jobRepository.save(job);
    }


    public List<JobRecord> findJobId(int jobId){
        return Collections.singletonList(jobRepository.findByJobId(jobId)
                .orElseThrow(() -> new RuntimeException("Job Id not found")));
    }
}
