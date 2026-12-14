package com.jobmonitor.jobmonitor.controllers;

import com.jobmonitor.jobmonitor.dtos.JobRequest;
import com.jobmonitor.jobmonitor.dtos.JobResponse;
import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.JobRepository;
import com.jobmonitor.jobmonitor.services.JobService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService){
        this.jobService = jobService;
    }

    @RequestMapping("/**")
    public String catchAll(){
        return "not a valid endpoint";
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @RequestBody JobRequest request){

        JobResponse response = jobService.createJob(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);

    }

    @GetMapping
    public Page<JobResponse> getJobs(Pageable pageable){
        return jobService.getAllJobs(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getSpecificJob(@PathVariable int id){
        JobResponse job = jobService.findJobId(id);
        return ResponseEntity.ok(job);
    }

    @GetMapping("/{id}/stats")
        public String getJobStats(@PathVariable int id){
            return "getting job stats for job: " + id;
    }


}
