package com.jobmonitor.jobmonitor.controllers;

import com.jobmonitor.jobmonitor.dtos.JobRequest;
import com.jobmonitor.jobmonitor.dtos.JobResponse;
import com.jobmonitor.jobmonitor.dtos.JobStatsResponse;
import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.services.EntryService;
import com.jobmonitor.jobmonitor.services.JobService;
import engine.Row;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final EntryService entryService;

    private final String allowedBaseDir;

    public JobController(JobService jobService, EntryService entryService,
                         @Value("${jobmonitor.allowed-base-dir:}") String allowedBaseDir){
        this.allowedBaseDir = allowedBaseDir;
        this.jobService = jobService;
        this.entryService = entryService;
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @RequestBody JobRequest request){

        validatePath(request.getInputDirectory(), "input");
        validatePath(request.getOutputDirectory(), "output");

        JobResponse response = jobService.createJob(request);
        List<EntryRecord> entries = new ArrayList<>();
        for (Row row:response.getAllFiles()){
            EntryRecord entry = entryService.createEntry(response.getJob(), row);
            entries.add(entry);
        }

        boolean entriesComplete = entryService.insertEntries(entries);

        JobResponse completedResponse = jobService.jobComplete(response, entriesComplete);
        completedResponse.setTimeCompleted(LocalDateTime.now());


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(completedResponse);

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
    public JobStatsResponse getJobStats(@PathVariable int id){
        return jobService.getJobStats(id);
    }

    private void validatePath(String pathStr, String type){
        if (pathStr == null || pathStr.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + type + " path. Path is blank: " + pathStr);
        }
        try{
            Path path = Path.of(pathStr);
            if(!Files.isDirectory(path)){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + type + " path. Path does not exist: " + pathStr);
            }
            if (!isAllowed(path)){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + type + " path. Path is outside the allowed directory: " + pathStr);
            }
        }
        catch (InvalidPathException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + type + " path. Path is not formatted properly: " + pathStr);
        }
    }

    // toRealPath resolves ".." and symlinks before comparing
    private boolean isAllowed(Path path){
        if (allowedBaseDir.isBlank()){
            return true;
        }
        try{
            return path.toRealPath().startsWith(Path.of(allowedBaseDir).toRealPath());
        }
        catch (IOException e){
            return false;
        }
    }
}
