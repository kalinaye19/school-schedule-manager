package com.example.schoolschedulemanager.database.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "assignment_table", 
        indices = {@Index("courseName"), @Index("priority")})
public class Assignment {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String courseName;
    public String description;
    public String dueDate;
    public String priority; // High, Medium, Low
    public boolean isCompleted;
    public String username;

    public Assignment(String title, String courseName, String description, String dueDate, String priority, boolean isCompleted) {
        this.title = title;
        this.courseName = courseName;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.isCompleted = isCompleted;
    }
}
