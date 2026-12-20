package com.jobmonitor.jobmonitor.services;

import com.jobmonitor.jobmonitor.dtos.EntryResponse;
import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.repositories.EntryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EntryService {
    private final EntryRepository entryRepository;

    public EntryService(EntryRepository entryRepository){
        this.entryRepository = entryRepository;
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

    public EntryResponse getEntryById(){

    }

    public Page<EntryResponse> getAllEntriesInJobId(){

    }

    public EntryResponse getEntryByCustomerId(){

    }



}
