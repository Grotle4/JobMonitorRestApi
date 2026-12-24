package engine;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

public class BatchProcessingEngine {

    public record ProcessingSummary(
            int totalEntries,
            int validEntries,
            int invalidEntries,
            int filesProcessed,
            List<Row> passedRows,
            List<Row> failedRows,
            List<Entry> rejectedEntries
    ){}


    public ProcessingSummary process (Path inputDirectory,
                                      Path outputDirectory){

        FileSearcher searcher = new FileSearcher(inputDirectory.toString());
        FileValidator validator = new FileValidator();
        ProcessingResult processor = new ProcessingResult();
        OutputWriter writer = new OutputWriter();

        List<Path> files = searcher.findCsvFiles();

        FileValidator.completedEntries entries = validator.readCsvFiles(files);

        ProcessingResult.compiledResults results = processor.processResult(entries);

        writer.validateDirectories(outputDirectory);

        writer.writeCSVFiles(results, outputDirectory.resolve("passed"), outputDirectory.resolve("failed"));
        writer.writeInvalidFilesCSV(entries.invalidEntries(), outputDirectory.resolve("invalid"));
        writer.writeSummaryReport(entries, results, outputDirectory.resolve("summary"));

        ProcessingSummary summary = new ProcessingSummary(
                results.passedRows().size() + results.failedRows().size(),
                results.passedRows().size(),
                results.failedRows().size(),
                files.size(),
                results.passedRows(),
                results.failedRows(),
                entries.invalidEntries()
        );

        return summary;
    }
}
