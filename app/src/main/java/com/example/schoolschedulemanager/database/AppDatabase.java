package com.example.schoolschedulemanager.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.schoolschedulemanager.database.dao.AssignmentDao;
import com.example.schoolschedulemanager.database.dao.ExamDao;
import com.example.schoolschedulemanager.database.dao.NotificationDao;
import com.example.schoolschedulemanager.database.dao.ScheduleDao;
import com.example.schoolschedulemanager.database.dao.StudyMaterialDao;
import com.example.schoolschedulemanager.database.dao.UserDao;
import com.example.schoolschedulemanager.database.entity.Assignment;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.database.entity.Exam;
import com.example.schoolschedulemanager.database.entity.NotificationItem;
import com.example.schoolschedulemanager.database.entity.StudyMaterial;
import com.example.schoolschedulemanager.database.entity.User;

@Database(entities = {ClassSchedule.class, Assignment.class, Exam.class, User.class, StudyMaterial.class, NotificationItem.class}, version = 8)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "school_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }

    public abstract ScheduleDao scheduleDao();
    public abstract AssignmentDao assignmentDao();
    public abstract ExamDao examDao();
    public abstract UserDao userDao();
    public abstract StudyMaterialDao studyMaterialDao();
    public abstract NotificationDao notificationDao();
}
