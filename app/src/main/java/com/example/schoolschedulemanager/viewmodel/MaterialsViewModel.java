package com.example.schoolschedulemanager.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.schoolschedulemanager.database.entity.StudyMaterial;
import com.example.schoolschedulemanager.repository.StudyMaterialRepository;
import java.util.List;

public class MaterialsViewModel extends AndroidViewModel {
    private final StudyMaterialRepository repository;

    public MaterialsViewModel(@NonNull Application application) {
        super(application);
        this.repository = new StudyMaterialRepository(application);
    }

    public LiveData<List<StudyMaterial>> getAllMaterialsLive(String username) {
        return repository.getAllMaterialsLive(username);
    }

    public LiveData<List<StudyMaterial>> getMaterialsByCourseLive(String username, String courseName) {
        return repository.getMaterialsByCourseLive(username, courseName);
    }

    public LiveData<List<StudyMaterial>> searchMaterialsLive(String username, String query) {
        return repository.searchMaterialsLive(username, query);
    }

    public StudyMaterial getMaterialById(int id) {
        return repository.getMaterialById(id);
    }

    public void insert(StudyMaterial material) {
        repository.insert(material);
    }

    public void insertWithFile(android.net.Uri fileUri, String title, String description, String course, String username) {
        repository.insertWithFile(fileUri, title, description, course, username);
    }

    public void update(StudyMaterial material) {
        repository.update(material);
    }

    public void delete(StudyMaterial material) {
        repository.delete(material);
    }

    // Internal methods - return plain lists (not for UI binding)
    public List<StudyMaterial> getAllMaterials(String username) {
        return repository.getAllMaterials(username);
    }

    public List<StudyMaterial> getMaterialsByCourse(String username, String courseName) {
        return repository.getMaterialsByCourse(username, courseName);
    }

    public List<StudyMaterial> searchMaterials(String username, String query) {
        return repository.searchMaterials(username, query);
    }
}

