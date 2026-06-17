package com.example.schoolschedulemanager.database.dao;

import com.example.schoolschedulemanager.database.entity.StudyMaterial;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface StudyMaterialDao {
    // LiveData queries for UI observation
    @Query("SELECT * FROM study_material_table WHERE username = :username ORDER BY uploadDate DESC")
    LiveData<List<StudyMaterial>> getAllMaterialsLive(String username);

    @Query("SELECT * FROM study_material_table WHERE username = :username AND courseName = :courseName ORDER BY uploadDate DESC")
    LiveData<List<StudyMaterial>> getMaterialsByCourseLive(String username, String courseName);

    @Query("SELECT * FROM study_material_table WHERE username = :username AND title LIKE '%' || :query || '%'")
    LiveData<List<StudyMaterial>> searchMaterialsLive(String username, String query);

    // Regular queries for internal operations
    @Insert
    void insert(StudyMaterial material);

    @Update
    void update(StudyMaterial material);

    @Delete
    void delete(StudyMaterial material);

    @Query("SELECT * FROM study_material_table WHERE username = :username ORDER BY uploadDate DESC")
    List<StudyMaterial> getAllMaterials(String username);

    @Query("SELECT * FROM study_material_table WHERE username = :username ORDER BY uploadDate DESC LIMIT :limit OFFSET :offset")
    List<StudyMaterial> getMaterialsPaged(String username, int limit, int offset);

    @Query("SELECT * FROM study_material_table WHERE username = :username AND courseName = :courseName ORDER BY uploadDate DESC")
    List<StudyMaterial> getMaterialsByCourse(String username, String courseName);

    @Query("SELECT * FROM study_material_table WHERE username = :username AND title LIKE '%' || :query || '%'")
    List<StudyMaterial> searchMaterials(String username, String query);

    @Query("SELECT * FROM study_material_table WHERE id = :id LIMIT 1")
    StudyMaterial getMaterialById(int id);
}
