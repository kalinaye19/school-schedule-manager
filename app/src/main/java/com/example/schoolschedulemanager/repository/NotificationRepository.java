package com.example.schoolschedulemanager.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.schoolschedulemanager.database.AppDatabase;
import com.example.schoolschedulemanager.database.dao.NotificationDao;
import com.example.schoolschedulemanager.database.entity.NotificationItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotificationRepository {

    private final NotificationDao notificationDao;
    private final ExecutorService executorService;

    public NotificationRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.notificationDao = db.notificationDao();
        this.executorService = Executors.newSingleThreadExecutor();
    }

    // Live data for UI observation
    public LiveData<List<NotificationItem>> getAllNotificationsLive(String username) {
        return notificationDao.getAllNotificationsLive(username);
    }

    // Regular queries for internal operations
    public List<NotificationItem> getAllNotifications(String username) {
        return notificationDao.getAllNotifications(username);
    }

    public NotificationItem getNotificationById(int id) {
        return notificationDao.getNotificationById(id);
    }

    public void insert(NotificationItem item) {
        executorService.execute(() -> notificationDao.insert(item));
    }

    public void delete(NotificationItem item) {
        executorService.execute(() -> notificationDao.delete(item));
    }

    public void clearAll(String username) {
        executorService.execute(() -> notificationDao.clearAll(username));
    }
}

