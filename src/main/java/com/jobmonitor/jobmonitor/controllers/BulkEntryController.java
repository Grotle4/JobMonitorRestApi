package com.jobmonitor.jobmonitor.controllers;

import com.jobmonitor.jobmonitor.dtos.EntryResponse;
import com.jobmonitor.jobmonitor.services.EntryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/entries")
public class BulkEntryController {

    private final EntryService entryService;

    public BulkEntryController(EntryService entryService){
        this.entryService = entryService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntryResponse> getSpecificEntry(@PathVariable int id) {
        EntryResponse entry = entryService.getEntryById(id);
        return ResponseEntity.ok(entry);
    }

    @GetMapping
    public Page<EntryResponse> getEntries(Pageable pageable){
        return entryService.getAllEntries(pageable);
    }

    @GetMapping("/valid")
    public Page<EntryResponse> getValidEntries(Pageable pageable){
        return entryService.getEntryByValidity(true, pageable);
    }

    @GetMapping("/invalid")
    public Page<EntryResponse> getInvalidEntries(Pageable pageable){
        return entryService.getEntryByValidity(false, pageable);
    }

    @GetMapping("/customer/{customerId}")
    public Page<EntryResponse> getSpecificJob(@PathVariable int customerId, Pageable pageable){
        return entryService.getEntryByCustomerId(customerId, pageable);
    }
}

