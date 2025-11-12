package com.example.babyapp;

public class FeedingLog {

    private String key;
    private long timestamp;
    private String formattedDateTime;
    private String type;
    private String amount;
    private String notes;


    public FeedingLog() {
    }


    public FeedingLog(long timestamp, String formattedDateTime, String type, String amount, String notes) {
        this.timestamp = timestamp;
        this.formattedDateTime = formattedDateTime;
        this.type = type;
        this.amount = amount;
        this.notes = notes;
    }



    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getFormattedDateTime() {
        return formattedDateTime;
    }

    public void setFormattedDateTime(String formattedDateTime) {
        this.formattedDateTime = formattedDateTime;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}