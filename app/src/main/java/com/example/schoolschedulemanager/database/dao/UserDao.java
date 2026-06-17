package com.example.schoolschedulemanager.database.dao;

import com.example.schoolschedulemanager.database.entity.User;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;

@Dao
public interface UserDao {

    @Insert
    void registerUser(User user);

    @Update
    void updateUser(User user);

    @Query("SELECT * FROM user_table WHERE username = :username AND password = :password LIMIT 1")
    User loginCheck(String username, String password);

    @Query("SELECT * FROM user_table WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    // LiveData variant for UI observation (keeps original synchronous method for internal use)
    @Query("SELECT * FROM user_table WHERE username = :username LIMIT 1")
    LiveData<User> getUserByUsernameLive(String username);

    @Query("SELECT * FROM user_table WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    @Query("SELECT * FROM user_table WHERE id = :id LIMIT 1")
    User getUserById(int id);

    @Query("SELECT * FROM user_table WHERE id = :id LIMIT 1")
    LiveData<User> getUserByIdLive(int id);
    @Query("SELECT COUNT(*) > 0 FROM user_table WHERE email = :email")
    LiveData<Boolean> doesEmailExist(String email);
}
