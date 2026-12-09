package com.jobmonitor.jobmonitor.repositories;

import com.jobmonitor.jobmonitor.records.JobRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<JobRecord, Integer> {
    Optional<JobRecord> findByJobId(int jobId);
}
