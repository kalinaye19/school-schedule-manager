package com.example.schoolschedulemanager.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.schoolschedulemanager.database.entity.NotificationItem;
import com.example.schoolschedulemanager.repository.NotificationRepository;
import java.util.List;

public class NotificationViewModel extends AndroidViewModel {
    private final NotificationRepository repository;

    public NotificationViewModel(@NonNull Application application) {
        super(application);
        repository = new NotificationRepository(application);
    }

    public LiveData<List<NotificationItem>> getAllNotificationsLive(String username) {
        return repository.getAllNotificationsLive(username);
    }

    public void delete(NotificationItem item) {
        repository.delete(item);
    }

    public void insert(NotificationItem item) {
        repository.insert(item);
    }

    public void clearAll(String username) {
        repository.clearAll(username);
    }
}
