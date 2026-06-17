package com.example.schoolschedulemanager.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "study_material_table")
public class StudyMaterial {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String title;
    public String description;
    public String filePathOrUrl;
    public String courseName;
    public long uploadDate;
    public String username;

    public StudyMaterial(String title, String description, String filePathOrUrl, String courseName, long uploadDate) {
        this.title = title;
        this.description = description;
        this.filePathOrUrl = filePathOrUrl;
        this.courseName = courseName;
        this.uploadDate = uploadDate;
    }
}
