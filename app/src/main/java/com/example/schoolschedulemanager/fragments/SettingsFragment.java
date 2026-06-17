package com.example.schoolschedulemanager.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import com.example.schoolschedulemanager.ChangePinActivity;
import com.example.schoolschedulemanager.R;

public class SettingsFragment extends Fragment {

    private SwitchCompat switchDarkMode, switchAppLock;
    private SharedPreferences appPrefs;
    private View btnChangePin, btnNotificationSettings, btnAboutApp;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        appPrefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);

        switchDarkMode = view.findViewById(R.id.switch_dark_mode);
        switchAppLock = view.findViewById(R.id.switch_app_lock);
        btnChangePin = view.findViewById(R.id.btn_change_pin);
        btnNotificationSettings = view.findViewById(R.id.btn_notification_settings);
        btnAboutApp = view.findViewById(R.id.btn_about_app);

        // Dark Mode Logic
        boolean isDarkMode = appPrefs.getBoolean("DarkMode", false);
        switchDarkMode.setChecked(isDarkMode);
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            appPrefs.edit().putBoolean("DarkMode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // App Lock Logic
        boolean isAppLockEnabled = appPrefs.getBoolean("AppLockEnabled", false);
        switchAppLock.setChecked(isAppLockEnabled);
        switchAppLock.setOnCheckedChangeListener((buttonView, isChecked) -> {
            appPrefs.edit().putBoolean("AppLockEnabled", isChecked).apply();
            String msg = isChecked ? "App Lock Enabled" : "App Lock Disabled";
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });

        // Change PIN Logic
        btnChangePin.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ChangePinActivity.class);
            startActivity(intent);
        });

        // Notification Settings (placeholder - you can implement later)
        btnNotificationSettings.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Notification Settings (Coming Soon)", Toast.LENGTH_SHORT).show();
        });

        // About App
        btnAboutApp.setOnClickListener(v -> {
            Toast.makeText(getContext(), "School Schedule Manager v1.0\nManage your classes, assignments, and exams efficiently!", Toast.LENGTH_LONG).show();
        });

        return view;
    }
}