package com.example.schoolschedulemanager.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.example.schoolschedulemanager.repository.AssignmentRepository;
import com.example.schoolschedulemanager.repository.ExamRepository;
import com.example.schoolschedulemanager.repository.ScheduleRepository;

public class HomeViewModel extends AndroidViewModel {
    private final AssignmentRepository assignmentRepository;
    private final ExamRepository examRepository;
    private final ScheduleRepository scheduleRepository;

    private LiveData<Integer> totalAssignments;
    private LiveData<Integer> totalExams;
    private LiveData<Integer> totalClasses;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        this.assignmentRepository = new AssignmentRepository(application);
        this.examRepository = new ExamRepository(application);
        this.scheduleRepository = new ScheduleRepository(application);
    }

    public void init(String username) {
        // Transform LiveData lists into count LiveData
        this.totalAssignments = Transformations.map(
            assignmentRepository.getAllAssignmentsLive(username),
            list -> list != null ? list.size() : 0
        );

        this.totalExams = Transformations.map(
            examRepository.getAllExamsLive(username),
            list -> list != null ? list.size() : 0
        );

        this.totalClasses = Transformations.map(
            scheduleRepository.getAllSchedulesLive(username),
            list -> list != null ? list.size() : 0
        );
    }

    // UI should observe these LiveData counts instead of calling blocking methods
    public LiveData<Integer> getTotalAssignmentsLive() {
        return totalAssignments;
    }

    public LiveData<Integer> getTotalExamsLive() {
        return totalExams;
    }

    public LiveData<Integer> getTotalClassesLive() {
        return totalClasses;
    }
}
