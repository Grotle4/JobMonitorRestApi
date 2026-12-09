package com.jobmonitor.jobmonitor.records;


import jakarta.persistence.*;

import javax.print.DocFlavor;
import java.time.LocalTime;
import java.util.Date;

@Entity
@Table(name = "entries")
public class EntryRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int entryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private JobRecord job;

    private LocalTime processedAt;
    private String sourceFile;
    private int customerId;
    private boolean validity;
    private String rejectedReason;

    public void setJob(JobRecord job) {
        this.job = job;
    }

    public void setCustomerId(int id) {
        this.customerId = id;
    }

    public void setValidity(boolean validity){
        this.validity = validity;
    }

    public void setRejectedReason(String rejectedReason){
        this.rejectedReason = rejectedReason;
    }

    public void setProcessedAt(LocalTime processedAt){
        this.processedAt = processedAt;
    }

    public void setSourceFile(String sourceFile){
        this.sourceFile = sourceFile;
    }



}
