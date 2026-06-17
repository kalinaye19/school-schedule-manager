package com.example.schoolschedulemanager.database.dao;

import com.example.schoolschedulemanager.database.entity.Assignment;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface AssignmentDao {

    // LiveData queries for UI observation
    @Query("SELECT * FROM assignment_table WHERE username = :username ORDER BY id DESC")
    LiveData<List<Assignment>> getAllAssignmentsLive(String username);

    @Query("SELECT * FROM assignment_table WHERE username = :username AND title LIKE '%' || :searchQuery || '%'")
    LiveData<List<Assignment>> searchAssignmentsLive(String username, String searchQuery);

    // Regular queries for internal operations
    @Query("SELECT * FROM assignment_table WHERE username = :username")
    List<Assignment> getAllAssignments(String username);

    @Query("SELECT * FROM assignment_table WHERE username = :username ORDER BY id DESC LIMIT :limit OFFSET :offset")
    List<Assignment> getAssignmentsPaged(String username, int limit, int offset);

    @Query("SELECT COUNT(*) FROM assignment_table WHERE username = :username")
    int getAssignmentCount(String username);

    @Query("SELECT * FROM assignment_table WHERE username = :username AND title LIKE '%' || :searchQuery || '%'")
    List<Assignment> searchAssignments(String username, String searchQuery);

    @Query("SELECT * FROM assignment_table WHERE id = :id LIMIT 1")
    Assignment getAssignmentById(int id);

    // LiveData variant for UI observation (keep synchronous method for internal use)
    @Query("SELECT * FROM assignment_table WHERE id = :id LIMIT 1")
    androidx.lifecycle.LiveData<Assignment> getAssignmentByIdLive(int id);

    @Update
    void update(Assignment assignment);

    @Insert
    void insert(Assignment assignment);

    @Delete
    void delete(Assignment assignment);
}