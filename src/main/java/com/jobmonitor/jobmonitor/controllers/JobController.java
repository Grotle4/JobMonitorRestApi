package com.jobmonitor.jobmonitor.controllers;

import com.jobmonitor.jobmonitor.dtos.JobResponse;
import com.jobmonitor.jobmonitor.repositories.JobRepository;
import com.jobmonitor.jobmonitor.services.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public String sendJob() {
        return "creating job";
    }

    @GetMapping
    public String getJobs(){
            return "getting jobs";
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
