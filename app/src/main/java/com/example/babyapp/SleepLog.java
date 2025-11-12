package com.example.babyapp;

public class SleepLog {

    private String key;
    private long startTimeStamp;
    private long endTimeStamp;
    private String formattedDuration;
    private String formattedDate;
    private String formattedTimeRange;
    private String notes;


    public SleepLog() {
    }


    public SleepLog(long startTimeStamp, long endTimeStamp, String formattedDuration, String formattedDate, String formattedTimeRange, String notes) {
        this.startTimeStamp = startTimeStamp;
        this.endTimeStamp = endTimeStamp;
        this.formattedDuration = formattedDuration;
        this.formattedDate = formattedDate;
        this.formattedTimeRange = formattedTimeRange;
        this.notes = notes;
    }



    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public long getStartTimeStamp() {
        return startTimeStamp;
    }

    public void setStartTimeStamp(long startTimeStamp) {
        this.startTimeStamp = startTimeStamp;
    }

    public long getEndTimeStamp() {
        return endTimeStamp;
    }

    public void setEndTimeStamp(long endTimeStamp) {
        this.endTimeStamp = endTimeStamp;
    }

    public String getFormattedDuration() {
        return formattedDuration;
    }

    public void setFormattedDuration(String formattedDuration) {
        this.formattedDuration = formattedDuration;
    }

    public String getFormattedDate() {
        return formattedDate;
    }

    public void setFormattedDate(String formattedDate) {
        this.formattedDate = formattedDate;
    }

    public String getFormattedTimeRange() {
        return formattedTimeRange;
    }

    public void setFormattedTimeRange(String formattedTimeRange) {
        this.formattedTimeRange = formattedTimeRange;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}