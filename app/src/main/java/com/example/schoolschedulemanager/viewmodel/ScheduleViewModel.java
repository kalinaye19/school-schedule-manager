package com.example.schoolschedulemanager.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.repository.ScheduleRepository;
import java.util.List;

public class ScheduleViewModel extends AndroidViewModel {
    private final ScheduleRepository repository;

    public ScheduleViewModel(@NonNull Application application) {
        super(application);
        this.repository = new ScheduleRepository(application);
    }

    public LiveData<List<ClassSchedule>> getAllSchedulesLive(String username) {
        return repository.getAllSchedulesLive(username);
    }

    public LiveData<List<ClassSchedule>> searchSchedulesLive(String username, String query) {
        return repository.searchSchedulesLive(username, query);
    }

    public void insert(ClassSchedule schedule) {
        repository.insert(schedule);
    }

    // Internal method for edit form - returns a plain list (not for UI binding)
    public List<ClassSchedule> getAllSchedules(String username) {
        return repository.getAllSchedules(username);
    }

    public List<ClassSchedule> getSchedulesPaged(String username, int limit, int offset) {
        return repository.getSchedulesPaged(username, limit, offset);
    }

    public ClassSchedule getScheduleById(int id) {
        return repository.getScheduleById(id);
    }

    public LiveData<ClassSchedule> getScheduleByIdLive(int id) {
        return repository.getScheduleByIdLive(id);
    }

    public void update(ClassSchedule schedule) {
        repository.update(schedule);
    }

    public void delete(ClassSchedule schedule) {
        repository.delete(schedule);
    }

    public void syncScheduleToCloud(ClassSchedule schedule) {
        repository.syncScheduleToCloud(schedule);
    }
}
