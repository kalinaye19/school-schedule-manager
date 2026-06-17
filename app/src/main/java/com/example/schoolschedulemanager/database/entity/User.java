package com.example.schoolschedulemanager.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_table")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String username;
    public String fullName;
    public String email;
    public String password;
    public String major;

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = username; // Default
        this.major = "Computer Science Student"; // Default as per image
    }
}
