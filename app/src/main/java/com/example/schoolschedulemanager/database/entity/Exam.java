package com.example.schoolschedulemanager.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "exam_table")
public class Exam {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String subject;
    public String examDate;
    public String username;

    public Exam(String subject, String examDate) {
        this.subject = subject;
        this.examDate = examDate;
    }
}