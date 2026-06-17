package com.example.schoolschedulemanager.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.schoolschedulemanager.database.entity.Assignment;
import com.example.schoolschedulemanager.repository.AssignmentRepository;
import java.util.List;

public class AssignmentViewModel extends AndroidViewModel {

    private final AssignmentRepository repository;

    public AssignmentViewModel(@NonNull Application application) {
        super(application);
        this.repository = new AssignmentRepository(application);
    }

    public LiveData<List<Assignment>> getAllAssignmentsLive(String username) {
        return repository.getAllAssignmentsLive(username);
    }

    public LiveData<Assignment> getAssignmentByIdLive(int id) {
        return repository.getAssignmentByIdLive(id);
    }

    public LiveData<List<Assignment>> searchAssignmentsLive(String username, String query) {
        return repository.searchAssignmentsLive(username, query);
    }

    public Assignment getAssignmentById(int id) {
        return repository.getAssignmentById(id);
    }

    // Internal method - for use in fragments/viewmodels that need plain list (NOT UI binding)
    public List<Assignment> getAllAssignments(String username) {
        return repository.getAllAssignments(username);
    }

    public void insert(Assignment assignment) {
        repository.insertAndSync(assignment);
    }

    public void delete(Assignment assignment) {
        repository.delete(assignment);
    }

    public void update(Assignment assignment) {
        repository.update(assignment);
    }
}
