package com.example.schoolschedulemanager.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.schoolschedulemanager.database.entity.User;
import com.example.schoolschedulemanager.repository.UserRepository;

public class UserViewModel extends AndroidViewModel {

    private final UserRepository repository;
    private final MutableLiveData<com.example.schoolschedulemanager.database.entity.User> loginResult = new MutableLiveData<>();
    private final MutableLiveData<com.example.schoolschedulemanager.database.entity.User> emailCheckResult = new MutableLiveData<>();

    public UserViewModel(@NonNull Application application) {
        super(application);
        this.repository = new UserRepository(application);
    }

    public LiveData<User> getUserByIdLive(int id) {
        return repository.getUserByIdLive(id);
    }

    public LiveData<User> getUserByUsernameLive(String username) {
        return repository.getUserByUsernameLive(username);
    }

    // Internal synchronous methods for background use (kept for legacy code)
    public User getUserByUsername(String username) {
        return repository.getUserByUsername(username);
    }

    public void updateUser(User user) {
        repository.updateUser(user);
    }

    public void registerUser(User user) {
        repository.registerUser(user);
    }

    // Login flow: repository handles background check and posts to loginResult
    public void login(String username, String password) {
        repository.loginAsync(username, password, loginResult);
    }

    public LiveData<com.example.schoolschedulemanager.database.entity.User> getLoginResult() {
        return loginResult;
    }

    public void verifyEmail(String email) {
        repository.getUserByEmailAsync(email, emailCheckResult);
    }

    public LiveData<com.example.schoolschedulemanager.database.entity.User> getEmailCheckResult() {
        return emailCheckResult;
    }
    public LiveData<Boolean> checkEmailExists(String email) {
        return repository.doesEmailExist(email);
    }
}

