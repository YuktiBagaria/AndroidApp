package com.example.babyapp;

public class Vaccine {

    private String key;
    private String name;
    private String dueDate;
    private String status;
    private long reminderTimestamp = 0;


    public Vaccine() {
    }

    public Vaccine(String name, String dueDate, String status) {
        this.name = name;
        this.dueDate = dueDate;
        this.status = status;
        this.reminderTimestamp = 0;
    }



    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getReminderTimestamp() {
        return reminderTimestamp;
    }

    public void setReminderTimestamp(long reminderTimestamp) {
        this.reminderTimestamp = reminderTimestamp;
    }
}