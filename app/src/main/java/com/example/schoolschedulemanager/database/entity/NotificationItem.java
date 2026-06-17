package com.example.schoolschedulemanager.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notification_table")
public class NotificationItem {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String title;
    public String message;
    public long timestamp;
    public String username;

    public NotificationItem(String title, String message, long timestamp) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
    }
}
