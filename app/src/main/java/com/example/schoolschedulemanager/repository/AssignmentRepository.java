package com.example.schoolschedulemanager.repository;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.schoolschedulemanager.database.AppDatabase;
import com.example.schoolschedulemanager.database.dao.AssignmentDao;
import com.example.schoolschedulemanager.database.entity.Assignment;
import com.example.schoolschedulemanager.network.ApiService;
import com.example.schoolschedulemanager.network.RetrofitClient;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AssignmentRepository {

    private final AssignmentDao assignmentDao;
    private final ApiService apiService;
    private final ExecutorService executorService;

    public AssignmentRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.assignmentDao = db.assignmentDao();
        this.apiService = RetrofitClient.getApiService();
        this.executorService = Executors.newSingleThreadExecutor();
    }

    // Live data for UI observation
    public LiveData<List<Assignment>> getAllAssignmentsLive(String username) {
        return assignmentDao.getAllAssignmentsLive(username);
    }

    public LiveData<List<Assignment>> searchAssignmentsLive(String username, String query) {
        return assignmentDao.searchAssignmentsLive(username, query);
    }

    // Regular queries for internal operations
    public List<Assignment> getAllAssignments(String username) {
        return assignmentDao.getAllAssignments(username);
    }

    public Assignment getAssignmentById(int id) {
        return assignmentDao.getAssignmentById(id);
    }

    // LiveData variant for UI to observe a single assignment
    public LiveData<Assignment> getAssignmentByIdLive(int id) {
        return assignmentDao.getAssignmentByIdLive(id);
    }

    public void insert(Assignment assignment) {
        executorService.execute(() -> {
            assignmentDao.insert(assignment);
            Log.d("CloudSync", "Attempting to sync assignment online: " + assignment.title);
            apiService.syncAssignmentOnline(assignment).enqueue(new Callback<Assignment>() {
                @Override
                public void onResponse(Call<Assignment> call, Response<Assignment> response) {
                    if (response.isSuccessful()) {
                        Log.d("CloudSync", "SUCCESS: Cloud infrastructure responded! Data backed up.");
                    } else {
                        Log.e("CloudSync", "FAILED: Server reached but returned error code: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Assignment> call, Throwable t) {
                    Log.e("CloudSync", "FAILED: Could not reach external infrastructure: " + t.getMessage());
                }
            });
        });
    }

    public void delete(Assignment assignment) {
        executorService.execute(() -> {
            assignmentDao.delete(assignment);
        });
    }

    public void update(Assignment assignment) {
        executorService.execute(() -> {
            assignmentDao.update(assignment);
        });
    }

    public void insertAndSync(Assignment assignment) {
        executorService.execute(() -> {
            assignmentDao.insert(assignment);
            apiService.syncAssignmentOnline(assignment).enqueue(new Callback<Assignment>() {
                @Override
                public void onResponse(Call<Assignment> call, Response<Assignment> response) {
                    Log.d("SyncSystem", "Synced to Cloud: " + assignment.title);
                }

                @Override
                public void onFailure(Call<Assignment> call, Throwable t) {
                    Log.e("SyncSystem", "Cloud Sync Failed: " + t.getMessage());
                }
            });
        });
    }

    public void pushRoomDataToBackend(String username) {
        executorService.execute(() -> {
            List<Assignment> localData = assignmentDao.getAllAssignments(username);
            for (Assignment assignment : localData) {
                apiService.syncAssignmentOnline(assignment).enqueue(new Callback<Assignment>() {
                    @Override
                    public void onResponse(Call<Assignment> call, Response<Assignment> response) {
                        Log.d("SyncSystem", "Backed up to Cloud: " + assignment.title);
                    }

                    @Override
                    public void onFailure(Call<Assignment> call, Throwable t) {
                        Log.e("SyncSystem", "Cloud Backup Failed: " + t.getMessage());
                    }
                });
            }
        });
    }

    public void fetchBackendDataToRoom() {
        apiService.getOnlineAssignments().enqueue(new Callback<List<Assignment>>() {
            @Override
            public void onResponse(Call<List<Assignment>> call, Response<List<Assignment>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Assignment> cloudData = response.body();
                    executorService.execute(() -> {
                        for (Assignment assignment : cloudData) {
                            assignmentDao.insert(assignment);
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<List<Assignment>> call, Throwable t) {
                Log.e("SyncSystem", "Failed to download from Cloud: " + t.getMessage());
            }
        });
    }
}
