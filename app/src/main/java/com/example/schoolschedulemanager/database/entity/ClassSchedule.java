package com.example.schoolschedulemanager.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "schedule_table", 
        indices = {@Index("course_name"), @Index("day_of_week"), @Index("classroom_location")})
public class ClassSchedule {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "course_name")
    private String courseName;

    @ColumnInfo(name = "course_code")
    private String courseCode;

    @ColumnInfo(name = "lecturer_name")
    private String lecturerName;

    @ColumnInfo(name = "day_of_week")
    private String dayOfWeek;

    @ColumnInfo(name = "start_time")
    private String startTime;

    @ColumnInfo(name = "end_time")
    private String endTime;

    @ColumnInfo(name = "classroom_location")
    private String classroomLocation;

    @ColumnInfo(name = "color_hex")
    private String colorHex;

    @ColumnInfo(name = "username")
    private String username;

    public ClassSchedule(String courseName, String courseCode, String lecturerName, String dayOfWeek, String startTime, String endTime, String classroomLocation, String colorHex) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.lecturerName = lecturerName;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.classroomLocation = classroomLocation;
        this.colorHex = colorHex;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getLecturerName() { return lecturerName; }
    public void setLecturerName(String lecturerName) { this.lecturerName = lecturerName; }
    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getClassroomLocation() { return classroomLocation; }
    public void setClassroomLocation(String classroomLocation) { this.classroomLocation = classroomLocation; }
    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
