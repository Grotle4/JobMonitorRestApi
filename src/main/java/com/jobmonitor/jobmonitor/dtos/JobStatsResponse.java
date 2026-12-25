package com.jobmonitor.jobmonitor.dtos;

public record JobStatsResponse(
        int jobId,
        String status,
        int filesProcessed,
        int rejectedFiles,
        int totalEntries,
        int validEntries,
        int invalidEntries,
        double validPercentage,
        Long durationMillis
){}
