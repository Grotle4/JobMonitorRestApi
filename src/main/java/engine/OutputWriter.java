package engine;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class OutputWriter {

    private Instant timestamp = Instant.now();
    private String filenameTimestamp = generateTimestamp(1) + "_" + UUID.randomUUID().toString().substring(0, 8);
    private String reportTimestamp = generateTimestamp(2);

    public void validateDirectories(Path output){
        try{
            Files.createDirectories(output);
            Files.createDirectories(Path.of(String.valueOf(output),"passed"));
            Files.createDirectories(Path.of(String.valueOf(output),"failed"));
            Files.createDirectories(Path.of(String.valueOf(output),"summary"));
            Files.createDirectories(Path.of(String.valueOf(output),"invalid"));
        }
        catch (IOException e){
            System.err.println("Failed to create directories");
        }
    }


    public void writeCSVFiles(ProcessingResult.compiledResults results,
                              Path passed,
                              Path failed){

        Path passedCsv = Path.of(String.valueOf(passed), "PassedRecords_" + filenameTimestamp + ".csv");
        Path failedCsv = Path.of(String.valueOf(failed),"FailedRecords_" + filenameTimestamp + ".csv");


        try (BufferedWriter writer = Files.newBufferedWriter(passedCsv, StandardCharsets.UTF_8)){
            String[] header = {"Customer ID", "First Name", "Last Name", "Email", "Account Balance"};
            writer.write(toCsvLine(header));
            writer.newLine();
            for (Row row:results.passedRows()){
                String[] writtenRow = row.getRow();

                writer.write(toCsvLine(writtenRow));
                writer.newLine();
            }
        }
        catch (IOException e) {
                e.printStackTrace();
        }

        try (BufferedWriter writer = Files.newBufferedWriter(failedCsv, StandardCharsets.UTF_8)){
            String[] header = {"Customer ID", "First Name", "Last Name", "Email", "Account Balance","Failure Reasons"};
            writer.write(toCsvLine(header));
            writer.newLine();
            for (Row row:results.failedRows()){
                // Always five data columns, then all the reasons in one column
                String[] combined = Arrays.copyOf(fitToColumns(row.getRow(), 5), 6);
                combined[5] = String.join("; ", row.getFailureReasons());

                writer.write(toCsvLine(combined));
                writer.newLine();
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void writeInvalidFilesCSV(List<Entry> entries, Path invalid){
        if (!entries.isEmpty()){
            Path invalidFilesCsv = Path.of(String.valueOf(invalid), "InvalidFiles_" + filenameTimestamp + ".csv");
            try (BufferedWriter writer = Files.newBufferedWriter(invalidFilesCsv, StandardCharsets.UTF_8)) {
                String[] header = {"Filename", "Failure Reasons"};
                writer.write(toCsvLine(header));
                writer.newLine();
                for (Entry entry:entries) {
                    String[] csvRow = {entry.getOriginalFile().toString(), entry.getHeaderFailureReason()};

                    writer.write(toCsvLine(csvRow));
                    writer.newLine();
                }
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Pads short rows; keeps any extra values together in the last column
    private static String[] fitToColumns(String[] row, int columns){
        String[] fitted = Arrays.copyOf(row, columns);
        for (int i = row.length; i < columns; i++){
            fitted[i] = "";
        }
        if (row.length > columns){
            fitted[columns - 1] = String.join("|", Arrays.copyOfRange(row, columns - 1, row.length));
        }
        return fitted;
    }

    private static String toCsvLine(String[] values){
        return Arrays.stream(values)
                .map(OutputWriter::escapeCsv)
                .collect(Collectors.joining(","));
    }

    private static String escapeCsv(String value){
        if (value == null){
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")){
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public enum Status {
        COMPLETE("Complete"), COMPLETE_WITH_ERRORS("Completed with errors"), ERROR("Error"), NO_FILES_FOUND("No files found");

        private final String statusMessage;

        Status(String statusMessage) {

            this.statusMessage = statusMessage;
        }
    }

    public void writeSummaryReport(FileValidator.completedEntries entries, ProcessingResult.compiledResults results, Path summary){
        Path summaryPath = Path.of(String.valueOf(summary), "SummaryReport_" + filenameTimestamp + ".txt");
        int successfulFiles = entries.validEntries().size();
        int failedFiles = entries.invalidEntries().size();
        int totalFiles =  successfulFiles + failedFiles;
        int totalRecords = results.failedRows().size() + results.passedRows().size();

        try (BufferedWriter writer = Files.newBufferedWriter(summaryPath, StandardCharsets.UTF_8)){
            String[] content = {
                    "REPORT FOR " + reportTimestamp.toUpperCase(),
                    "",
                    "Total found files: " + totalFiles,
                    "Total successful files: " + successfulFiles,
                    "Total rejected files: " + failedFiles,
                    "",
                    "Total records found: " + totalRecords,
                    "Total successful records: " + results.passedRows().size(),
                    "Total failed records: " + results.failedRows().size(),
                    "",
                    "Status: " + getReportStatus(successfulFiles, failedFiles, results)
            };
            for (String row:content){
                writer.write(row);
                writer.newLine();
            }
        }


        catch (IOException e){
            e.printStackTrace();
        }
    }

    private String getReportStatus(int passedFiles, int failedFiles, ProcessingResult.compiledResults results){
        int passedRows = results.passedRows().size();
        int failedRows = results.failedRows().size();

        if (passedFiles == 0 && failedFiles == 0){
            return Status.NO_FILES_FOUND.statusMessage;
        }

        if (passedFiles == 0 && failedFiles > 0){
            return Status.ERROR.statusMessage;
        }
        else if (passedFiles > 0 && failedFiles == 0){
            if (passedRows == 0 && failedRows > 0){
                return Status.COMPLETE_WITH_ERRORS.statusMessage;
            }
            else if (passedRows > 0 && failedRows == 0){
                return Status.COMPLETE.statusMessage;
            }
            else if (passedRows > 0){
                return Status.COMPLETE_WITH_ERRORS.statusMessage;
            }
        }
        else{
            return Status.COMPLETE_WITH_ERRORS.statusMessage;
        }
        return Status.NO_FILES_FOUND.statusMessage;
    }

    private String generateTimestamp(int idx){

        if (idx == 1){ // Get string for our filename
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMddyyHHmmss")
                    .withZone(ZoneId.systemDefault());
            return formatter.format(timestamp);
        }
        else if (idx == 2){ // Get string for the report
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy hh:mm:ss a")
                    .withZone(ZoneId.systemDefault());
            return formatter.format(timestamp);
        }
        return "Invalid return code";
    }


}
