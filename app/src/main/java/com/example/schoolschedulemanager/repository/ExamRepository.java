package com.example.schoolschedulemanager.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.schoolschedulemanager.database.AppDatabase;
import com.example.schoolschedulemanager.database.dao.ExamDao;
import com.example.schoolschedulemanager.database.entity.Exam;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExamRepository {

    private final ExamDao examDao;
    private final ExecutorService executorService;

    public ExamRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.examDao = db.examDao();
        this.executorService = Executors.newSingleThreadExecutor();
    }

    // Live data for UI observation
    public LiveData<List<Exam>> getAllExamsLive(String username) {
        return examDao.getAllExamsLive(username);
    }

    public LiveData<List<Exam>> searchExamsLive(String username, String query) {
        return examDao.searchExamsLive(username, query);
    }

    // Regular queries for internal operations
    public List<Exam> getAllExams(String username) {
        return examDao.getAllExams(username);
    }

    public Exam getExamById(int id) {
        return examDao.getExamById(id);
    }

    public void insert(Exam exam) {
        executorService.execute(() -> examDao.insert(exam));
    }

    public void update(Exam exam) {
        executorService.execute(() -> examDao.update(exam));
    }

    public void delete(Exam exam) {
        executorService.execute(() -> examDao.delete(exam));
    }

    public int getExamCount(String username) {
        return examDao.getExamCount(username);
    }
}

