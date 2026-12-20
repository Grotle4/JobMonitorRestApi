package com.jobmonitor.jobmonitor.services;

import com.jobmonitor.jobmonitor.dtos.EntryRequest;
import com.jobmonitor.jobmonitor.dtos.EntryResponse;
import com.jobmonitor.jobmonitor.dtos.JobRequest;
import com.jobmonitor.jobmonitor.dtos.JobResponse;
import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.EntryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


@Service
public class EntryService {
    private final EntryRepository entryRepository;

    public EntryService(EntryRepository entryRepository){
        this.entryRepository = entryRepository;
    }

    public EntryResponse createEntry(JobRecord job, JobRequest request){
        EntryRecord entry = new EntryRecord();
        System.out.print("This is running");

        entry.setJob(job);
        entry.setCustomerId(22);
        entry.setSourceFile(request.getSourceFile());
        entry.setValidity(true);
        entry.setRejectedReason("");

        EntryRecord savedEntry = entryRepository.save(entry);

        EntryResponse response = new EntryResponse();

        response.setCustomerId(entry.getCustomerId());
        response.setEntryId(entry.getEntryId());
        response.setJobId(entry.getJobId());
        response.setProcessedAt(entry.getProcessedAt());
        response.setRejectedReason(entry.getRejectedReason());
        response.setSourceFile(entry.getSourceFile());
        response.setValidity(entry.getValidity());

        return response;
    }


    public Page<EntryResponse> getAllEntries(Pageable pageable){
        Page<EntryRecord> entries = entryRepository.findAll(pageable);

        return entries.map(entry -> {
            EntryResponse response = new EntryResponse();

            response.setCustomerId(entry.getCustomerId());
            response.setEntryId(entry.getEntryId());
            response.setJobId(entry.getJobId());
            response.setProcessedAt(entry.getProcessedAt());
            response.setRejectedReason(entry.getRejectedReason());
            response.setSourceFile(entry.getSourceFile());
            response.setValidity(entry.getValidity());

            return response;
        });
    }

    public EntryResponse getEntryById(int entryId){
        EntryRecord entry = entryRepository.findByEntryId(entryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entry not found: " + entryId
                ));

        EntryResponse response = new EntryResponse();

        response.setCustomerId(entry.getCustomerId());
        response.setEntryId(entry.getEntryId());
        response.setJobId(entry.getJobId());
        response.setProcessedAt(entry.getProcessedAt());
        response.setRejectedReason(entry.getRejectedReason());
        response.setSourceFile(entry.getSourceFile());
        response.setValidity(entry.getValidity());

        return response;
    }

    public Page<EntryResponse> getAllEntriesInJobId(int jobId, Pageable pageable){
        System.out.print(jobId);
        Page<EntryRecord> entries = entryRepository.findByJob_JobId(jobId, pageable);

        return entries.map(entry -> {
            EntryResponse response = new EntryResponse();

            response.setCustomerId(entry.getCustomerId());
            response.setEntryId(entry.getEntryId());
            response.setJobId(entry.getJobId());
            response.setProcessedAt(entry.getProcessedAt());
            response.setRejectedReason(entry.getRejectedReason());
            response.setSourceFile(entry.getSourceFile());
            response.setValidity(entry.getValidity());

            return response;
        });
    }


    public Page<EntryResponse> getEntryByCustomerId(int customerId, Pageable pageable){
        Page<EntryRecord> entries = entryRepository.findByCustomerId(customerId, pageable);

        return entries.map(entry -> {
            EntryResponse response = new EntryResponse();

            response.setCustomerId(entry.getCustomerId());
            response.setEntryId(entry.getEntryId());
            response.setJobId(entry.getJobId());
            response.setProcessedAt(entry.getProcessedAt());
            response.setRejectedReason(entry.getRejectedReason());
            response.setSourceFile(entry.getSourceFile());
            response.setValidity(entry.getValidity());

            return response;
        });
    }



}
