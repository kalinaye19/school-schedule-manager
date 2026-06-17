package com.example.schoolschedulemanager.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.lifecycle.LiveData;
import com.example.schoolschedulemanager.database.entity.NotificationItem;
import java.util.List;

@Dao
public interface NotificationDao {
    // LiveData queries for UI observation
    @Query("SELECT * FROM notification_table WHERE username = :username ORDER BY timestamp DESC")
    LiveData<List<NotificationItem>> getAllNotificationsLive(String username);

    // Regular queries for internal operations
    @Insert
    void insert(NotificationItem item);

    @Query("SELECT * FROM notification_table WHERE username = :username ORDER BY timestamp DESC")
    List<NotificationItem> getAllNotifications(String username);

    @Delete
    void delete(NotificationItem item);

    @Query("DELETE FROM notification_table WHERE username = :username")
    void clearAll(String username);

    @Query("SELECT * FROM notification_table WHERE id = :id LIMIT 1")
    NotificationItem getNotificationById(int id);
}
