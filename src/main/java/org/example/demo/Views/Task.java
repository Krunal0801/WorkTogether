package org.example.demo.Views;

public class Task {
    private String taskId;
    private String taskName;
    private String startDate;
    private String endDate;
    private String submissionDate;

    public Task(String taskId, String taskName, String startDate, String endDate, String submissionDate) {
        this.taskId = taskId;
        this.taskName = taskName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.submissionDate = submissionDate;
    }

    // Getters
    public String getTaskId() {
        return taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getSubmissionDate() {
        return submissionDate;
    }
}
