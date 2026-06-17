package com.example.schoolschedulemanager.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.schoolschedulemanager.database.entity.Exam;
import com.example.schoolschedulemanager.repository.ExamRepository;
import java.util.List;

public class ExamViewModel extends AndroidViewModel {
    private final ExamRepository repository;

    public ExamViewModel(@NonNull Application application) {
        super(application);
        this.repository = new ExamRepository(application);
    }

    // UI observes this LiveData for count and list updates
    public LiveData<List<Exam>> getAllExamsLive(String username) {
        return repository.getAllExamsLive(username);
    }

    public LiveData<List<Exam>> searchExamsLive(String username, String query) {
        return repository.searchExamsLive(username, query);
    }

    public void insert(Exam exam) {
        repository.insert(exam);
    }

    public void update(Exam exam) {
        repository.update(exam);
    }

    public void delete(Exam exam) {
        repository.delete(exam);
    }
}
