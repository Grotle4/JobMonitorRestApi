package com.jobmonitor.jobmonitor.repositories;

import com.jobmonitor.jobmonitor.records.EntryRecord;
import com.jobmonitor.jobmonitor.records.JobRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EntryRepository extends JpaRepository<EntryRecord, Integer> {
}

