package com.jobmonitor.jobmonitor.repositories;

import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.records.JobRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EntryRepository extends JpaRepository<EntryRecord, Integer> {
    Optional<EntryRecord> findByEntryId(int entryId);

    Page<EntryRecord> findByJob_JobId(int jobId, Pageable pageable);

    Page<EntryRecord> findByCustomerId(int customerId, Pageable pageable);

    Page<EntryRecord> findByValidity(boolean validity, Pageable pageable);

    Page<EntryRecord> findByValidityAndJob_JobId(boolean validity, int jobId, Pageable pageable);
}

