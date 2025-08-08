package com.example.databasetodolist;

import java.io.Serializable;
import java.util.Date;

public class Task implements Serializable {
    private long id;
    private String name;
    private Date deadline;
    private int duration;
    private String descriptions;
    private boolean completed;

    public Task(String name, Date deadline, int duration, String descriptions, boolean completed) {
        this.name = name;
        this.deadline = deadline;
        this.duration = duration;
        this.descriptions = descriptions;
        this.completed = completed;
    }

    public Task(long id, String name, Date deadline, int duration, String descriptions, boolean completed) {
        this.id = id;
        this.name = name;
        this.deadline = deadline;
        this.duration = duration;
        this.descriptions = descriptions;
        this.completed = completed;
    }

    // Getters
    public long getId() { return id; }
    public String getName() { return name; }
    public Date getDeadline() { return deadline; }
    public int getDuration() { return duration; }
    public String getDescriptions() { return descriptions; }
    public boolean isCompleted() { return completed; }

    // Setters
    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDeadline(Date deadline) { this.deadline = deadline; }
    public void setDuration(int duration) { this.duration = duration; }
    public void setDescriptions(String descriptions) { this.descriptions = descriptions; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}