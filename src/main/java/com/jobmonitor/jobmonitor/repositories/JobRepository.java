package com.jobmonitor.jobmonitor.repositories;

import com.jobmonitor.jobmonitor.records.JobRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobRepository extends JpaRepository<JobRecord, Integer> {
}
