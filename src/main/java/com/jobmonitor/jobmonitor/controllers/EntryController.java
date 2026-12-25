package com.jobmonitor.jobmonitor.controllers;

import com.jobmonitor.jobmonitor.dtos.EntryResponse;
import com.jobmonitor.jobmonitor.dtos.JobStatsResponse;
import com.jobmonitor.jobmonitor.services.EntryService;
import com.jobmonitor.jobmonitor.services.JobService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs/{jobId}/entries")
public class EntryController {

    private final EntryService entryService;

    private final JobService jobService;

    public EntryController(EntryService entryService, JobService jobService){
        this.jobService = jobService;
        this.entryService = entryService;
    }

    @GetMapping("/valid")
    public Page<EntryResponse> getValidEntries(@PathVariable int jobId,Pageable pageable){
        return entryService.getEntryByValidityAndJobId(true, jobId, pageable);
    }

    @GetMapping("/invalid")
    public Page<EntryResponse> getInvalidEntries(@PathVariable int jobId, Pageable pageable){
        return entryService.getEntryByValidityAndJobId(false, jobId, pageable);
    }

    @GetMapping()
    public Page<EntryResponse> getEntriesByJobId(@PathVariable int jobId, Pageable pageable){
        return entryService.getAllEntriesInJobId(jobId, pageable);
    }

    @GetMapping("/stats")
    public JobStatsResponse getJobStats(@PathVariable int jobId){
        return jobService.getJobStats(jobId);
    }
}
