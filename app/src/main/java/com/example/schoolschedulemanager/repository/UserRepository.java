package com.example.schoolschedulemanager.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.schoolschedulemanager.database.AppDatabase;
import com.example.schoolschedulemanager.database.dao.UserDao;
import com.example.schoolschedulemanager.database.entity.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import androidx.lifecycle.MutableLiveData;

public class UserRepository {

    private final UserDao userDao;
    private final ExecutorService executorService;

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.userDao = db.userDao();
        this.executorService = Executors.newSingleThreadExecutor();
    }

    // Live data for UI observation
    public LiveData<User> getUserByIdLive(int id) {
        return userDao.getUserByIdLive(id);
    }

    public LiveData<User> getUserByUsernameLive(String username) {
        return userDao.getUserByUsernameLive(username);
    }

    // Regular queries for internal operations
    public User loginCheck(String username, String password) {
        return userDao.loginCheck(username, password);
    }

    public User getUserByUsername(String username) {
        return userDao.getUserByUsername(username);
    }

    public User getUserByEmail(String email) {
        return userDao.getUserByEmail(email);
    }

    public User getUserById(int id) {
        return userDao.getUserById(id);
    }

    public void registerUser(User user) {
        executorService.execute(() -> userDao.registerUser(user));
    }

    public void updateUser(User user) {
        executorService.execute(() -> userDao.updateUser(user));
    }

    // Asynchronous login helper that posts result to provided MutableLiveData
    public void loginAsync(String username, String password, MutableLiveData<User> result) {
        executorService.execute(() -> {
            User user = userDao.loginCheck(username, password);
            result.postValue(user);
        });
    }
    public LiveData<Boolean> doesEmailExist(String email) {
        return userDao.doesEmailExist(email);
    }
    // Async fetch by email, posts result to provided MutableLiveData
    public void getUserByEmailAsync(String email, MutableLiveData<User> result) {
        executorService.execute(() -> {
            User user = userDao.getUserByEmail(email);
            result.postValue(user);
        });
    }
}

