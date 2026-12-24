package com.jobmonitor.jobmonitor.services;

import com.jobmonitor.jobmonitor.dtos.EntryRequest;
import com.jobmonitor.jobmonitor.dtos.EntryResponse;
import com.jobmonitor.jobmonitor.dtos.JobRequest;
import com.jobmonitor.jobmonitor.dtos.JobResponse;
import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.records.JobRecord;
import com.jobmonitor.jobmonitor.repositories.EntryBatchRepository;
import com.jobmonitor.jobmonitor.repositories.EntryRepository;
import engine.Row;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class EntryService {
    private final EntryRepository entryRepository;
    private final EntryBatchRepository entryBatchRepository;

    public EntryService(EntryRepository entryRepository, EntryBatchRepository entryBatchRepository){
        this.entryRepository = entryRepository;
        this.entryBatchRepository = entryBatchRepository;
    }

    public EntryRecord createEntry(JobRecord job, Row currentRow){
        EntryRecord entry = new EntryRecord();

        entry.setJob(job);
        try {
            entry.setCustomerId(Integer.parseInt(currentRow.getRow()[0]));
        }
        catch (NumberFormatException e){
            entry.setCustomerId(0);
        }
        entry.setSourceFile(currentRow.getSourceFile());
        entry.setValidity(currentRow.getValidity());
        entry.setRejectedReason(currentRow.getFailureReasons().toString());

        entry.setProcessedAt(LocalDateTime.now());

        return entry;
    }


    public boolean insertEntries(List<EntryRecord> entries){
        return entryBatchRepository.batchInsert(entries);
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

    public Page<EntryResponse> getEntryByValidity(boolean validity, Pageable pageable){
        Page<EntryRecord> entries = entryRepository.findByValidity(validity, pageable);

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

    public Page<EntryResponse> getEntryByValidityAndJobId(boolean validity, int jobId, Pageable pageable){
        Page<EntryRecord> entries = entryRepository.findByValidityAndJob_JobId(validity, jobId, pageable);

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



    public Page<EntryResponse> getAllEntriesInJobId(int jobId, Pageable pageable){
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
