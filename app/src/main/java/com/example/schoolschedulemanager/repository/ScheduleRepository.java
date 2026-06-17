package com.example.schoolschedulemanager.repository;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.schoolschedulemanager.database.AppDatabase;
import com.example.schoolschedulemanager.database.dao.ScheduleDao;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.network.ApiService;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ScheduleRepository {

    private final ScheduleDao scheduleDao;
    private final ExecutorService executorService;
    private final ApiService apiService;

    public ScheduleRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        this.scheduleDao = database.scheduleDao();
        this.executorService = Executors.newSingleThreadExecutor();

        // Initialize Retrofit with a free mock cloud REST API
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://jsonplaceholder.typicode.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        this.apiService = retrofit.create(ApiService.class);
    }

    // Live data for UI observation
    public LiveData<List<ClassSchedule>> getAllSchedulesLive(String username) {
        return scheduleDao.getAllSchedulesLive(username);
    }

    public LiveData<List<ClassSchedule>> searchSchedulesLive(String username, String query) {
        return scheduleDao.searchSchedulesLive(username, query);
    }

    // --- LOCAL DATABASE OPERATIONS ---
    public void insert(ClassSchedule schedule) {
        executorService.execute(() -> {
            scheduleDao.insert(schedule);
        });
    }

    public List<ClassSchedule> getAllSchedules(String username) {
        return scheduleDao.getAllSchedules(username);
    }

    public List<ClassSchedule> getSchedulesPaged(String username, int limit, int offset) {
        return scheduleDao.getSchedulesPaged(username, limit, offset);
    }

    public List<ClassSchedule> searchSchedules(String username, String query) {
        return scheduleDao.searchSchedules(username, query);
    }

    public ClassSchedule getScheduleById(int id) {
        return scheduleDao.getScheduleById(id);
    }

    // LiveData variant for UI to observe a single schedule
    public LiveData<ClassSchedule> getScheduleByIdLive(int id) {
        return scheduleDao.getScheduleByIdLive(id);
    }

    public void update(ClassSchedule schedule) {
        executorService.execute(() -> {
            scheduleDao.update(schedule);
        });
    }

    public void delete(ClassSchedule schedule) {
        executorService.execute(() -> {
            scheduleDao.delete(schedule);
        });
    }

    public int getClassCount(String username) {
        return scheduleDao.getClassCount(username);
    }

    // --- ONLINE NETWORK SYNCING (RETROFIT) ---
    public void syncScheduleToCloud(ClassSchedule schedule) {
        // .enqueue() runs the network request asynchronously in the background
        apiService.syncScheduleOnline(schedule).enqueue(new Callback<ClassSchedule>() {
            @Override
            public void onResponse(Call<ClassSchedule> call, Response<ClassSchedule> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d("RetrofitSync", "Success! Course backed up online: " + response.body().getCourseName());
                }
            }

            @Override
            public void onFailure(Call<ClassSchedule> call, Throwable t) {
                Log.e("RetrofitSync", "Network Backup Failed: " + t.getMessage());
            }
        });
    }
}
