package com.example.schoolschedulemanager.database.dao;

import com.example.schoolschedulemanager.database.entity.ClassSchedule;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface ScheduleDao {
    // LiveData queries for UI observation
    @Query("SELECT * FROM schedule_table WHERE username = :username ORDER BY id DESC")
    LiveData<List<ClassSchedule>> getAllSchedulesLive(String username);

    @Query("SELECT * FROM schedule_table WHERE username = :username AND (course_name LIKE '%' || :query || '%' OR course_code LIKE '%' || :query || '%')")
    LiveData<List<ClassSchedule>> searchSchedulesLive(String username, String query);

    // Regular queries for internal operations
    @Insert
    void insert(ClassSchedule schedule);

    @Query("SELECT COUNT(*) FROM schedule_table WHERE username = :username")
    int getClassCount(String username);

    @Update
    void update(ClassSchedule schedule);

    @Delete
    void delete(ClassSchedule schedule);

    @Query("SELECT * FROM schedule_table WHERE username = :username ORDER BY id DESC")
    List<ClassSchedule> getAllSchedules(String username);

    @Query("SELECT * FROM schedule_table WHERE username = :username ORDER BY id DESC LIMIT :limit OFFSET :offset")
    List<ClassSchedule> getSchedulesPaged(String username, int limit, int offset);

    @Query("SELECT * FROM schedule_table WHERE id = :id LIMIT 1")
    ClassSchedule getScheduleById(int id);

    // LiveData variant for UI observation
    @Query("SELECT * FROM schedule_table WHERE id = :id LIMIT 1")
    androidx.lifecycle.LiveData<ClassSchedule> getScheduleByIdLive(int id);

    @Query("SELECT * FROM schedule_table WHERE username = :username AND (course_name LIKE '%' || :query || '%' OR course_code LIKE '%' || :query || '%')")
    List<ClassSchedule> searchSchedules(String username, String query);
}