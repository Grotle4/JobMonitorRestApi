package com.jobmonitor.jobmonitor.services;

import com.jobmonitor.jobmonitor.dtos.EntryResponse;
import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.repositories.EntryRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public class EntryService {
    private final EntryRepository entryRepository;

    public EntryService(EntryRepository entryRepository){
        this.entryRepository = entryRepository;
    }

    public Page<EntryResponse> getAllEntries(){

    }

    public EntryResponse getEntryById(){

    }

    public Page<EntryResponse> getAllEntriesInJobId(){

    }

    public EntryResponse getEntryByCustomerId(){

    }



}
