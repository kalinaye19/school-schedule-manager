package com.example.schoolschedulemanager.database.dao;

import com.example.schoolschedulemanager.database.entity.Exam;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface ExamDao {

    // LiveData queries for UI observation
    @Query("SELECT * FROM exam_table WHERE username = :username ORDER BY id DESC")
    LiveData<List<Exam>> getAllExamsLive(String username);

    @Query("SELECT * FROM exam_table WHERE username = :username AND subject LIKE '%' || :query || '%'")
    LiveData<List<Exam>> searchExamsLive(String username, String query);

    // Regular queries for internal operations
    @Query("SELECT * FROM exam_table WHERE username = :username ORDER BY id DESC")
    List<Exam> getAllExams(String username);

    @Query("SELECT COUNT(*) FROM exam_table WHERE username = :username")
    int getExamCount(String username);

    @Query("SELECT * FROM exam_table WHERE id = :id LIMIT 1")
    Exam getExamById(int id);

    @Insert
    void insert(Exam exam);

    @Delete
    void delete(Exam exam);

    @Update
    void update(Exam exam);
}