package com.example.schoolschedulemanager.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.schoolschedulemanager.EditProfileActivity;
import com.example.schoolschedulemanager.LoginActivity;
import com.example.schoolschedulemanager.R;

import com.example.schoolschedulemanager.repository.AssignmentRepository;
import com.example.schoolschedulemanager.utils.SecurityUtils;
import com.example.schoolschedulemanager.viewmodel.UserViewModel;

public class ProfileFragment extends Fragment {

    private View btnLogout, btnEditProfile, btnBackupSync;
    private TextView tvName, tvEmail, tvMajor;
    private SharedPreferences userSession;
    private UserViewModel userViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        tvName = view.findViewById(R.id.tv_profile_name);
        tvEmail = view.findViewById(R.id.tv_profile_email);
        tvMajor = view.findViewById(R.id.tv_profile_major);
        btnLogout = view.findViewById(R.id.btn_logout);
        btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        btnBackupSync = view.findViewById(R.id.btn_backup_sync);

        userSession = SecurityUtils.getEncryptedPrefs(requireContext());
        String currentUsername = userSession.getString("username", "Kali");

        // Backup & Sync
        btnBackupSync.setOnClickListener(v -> {
            new AssignmentRepository(requireActivity().getApplication()).pushRoomDataToBackend(currentUsername);
            Toast.makeText(getContext(), "Cloud sync started...", Toast.LENGTH_SHORT).show();
        });

        // Edit Profile
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            userSession.edit().clear().apply();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void loadUserProfile() {
        String username = userSession.getString("username", "Kali");
        userViewModel.getUserByUsernameLive(username).observe(getViewLifecycleOwner(), user -> {
            if (isAdded() && user != null) {
                tvName.setText(user.username);
                tvEmail.setText(user.email);
                tvMajor.setText(user.major != null ? user.major : "Computer Science Student");
            } else if (isAdded()) {
                tvName.setText(username);
            }
        });
    }
}