package com.jobmonitor.jobmonitor.records;


import jakarta.persistence.*;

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

    private Date processedAt;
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

//    public void setRejectedRecords(int rejected) {
//        this.invalidEntries = rejected;
//    }

}
