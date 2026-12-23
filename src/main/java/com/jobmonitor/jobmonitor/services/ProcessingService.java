package com.jobmonitor.jobmonitor.services;

import org.hibernate.engine.jdbc.batch.spi.Batch;
import org.springframework.stereotype.Service;
import engine.BatchProcessingEngine;

import java.nio.file.Path;

@Service
public class ProcessingService {
    BatchProcessingEngine engine = new BatchProcessingEngine();

    public BatchProcessingEngine.ProcessingSummary processJob(Path inputDirectory, Path outputDirectory){

        return engine.process(inputDirectory, outputDirectory);
    }
}
