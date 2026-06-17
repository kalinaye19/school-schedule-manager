package com.example.schoolschedulemanager;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.schoolschedulemanager.utils.SecurityUtils;
import com.google.android.material.button.MaterialButton;

public class SplashActivity extends AppCompatActivity {

    private static final long SESSION_EXPIRATION_TIME = 7L * 24 * 60 * 60 * 1000; // 7 Days in milliseconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply Dark Mode setting before super.onCreate
        SharedPreferences appPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        boolean isDarkMode = appPrefs.getBoolean("DarkMode", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);

        // Session Expiration Logic
        SharedPreferences securePrefs = SecurityUtils.getEncryptedPrefs(this);
        long lastLogin = securePrefs.getLong("login_timestamp", 0);
        String username = securePrefs.getString("username", null);

        if (username != null) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastLogin > SESSION_EXPIRATION_TIME) {
                // Session expired, clear and go to log in
                securePrefs.edit().clear().apply();
                setContentView(R.layout.activity_splash);
            } else {
                // Session valid, Check if App Lock is enabled
                boolean isLockEnabled = appPrefs.getBoolean("AppLockEnabled", false);
                if (isLockEnabled) {
                    startActivity(new Intent(SplashActivity.this, PinLockActivity.class));
                } else {
                    startActivity(new Intent(SplashActivity.this, MainActivity.class));
                }
                finish();
                return;
            }
        } else {
            setContentView(R.layout.activity_splash);
        }

        MaterialButton btnGetStarted = findViewById(R.id.btn_get_started);
        btnGetStarted.setOnClickListener(v -> {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        });
    }
}
