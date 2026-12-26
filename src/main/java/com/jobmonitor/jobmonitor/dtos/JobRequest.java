package com.jobmonitor.jobmonitor.dtos;

public class JobRequest {
    private String sourceFile;
    private String inputDirectory;
    private String outputDirectory;

    public String getInputDirectory(){
        return inputDirectory;
    }
    public String getOutputDirectory(){
        return outputDirectory;
    }

    public void setInputDirectory(String inputDirectory){
        this.inputDirectory = inputDirectory;
    }
    public void setOutputDirectory(String outputDirectory){
        this.outputDirectory = outputDirectory;
    }
}
