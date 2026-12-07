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
    private int validity;
    private String rejectedReason;

//    public void setStatus(String status) {
//        this.status = status;
//    }
//
//    public void setTotalRecords(int total) {
//        this.totalEntries = total;
//    }
//
//    public void setValidRecords(int valid) {
//        this.validEntries = valid;
//    }
//
//    public void setRejectedRecords(int rejected) {
//        this.invalidEntries = rejected;
//    }

}
