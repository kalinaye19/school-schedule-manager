package com.example.schoolschedulemanager;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.schoolschedulemanager.database.entity.User;
import com.example.schoolschedulemanager.viewmodel.UserViewModel;
import com.example.schoolschedulemanager.utils.SecurityUtils;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etMajor;
    private Button btnSave;
    private String username;
    private User currentUser;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        userViewModel = new androidx.lifecycle.ViewModelProvider(this).get(UserViewModel.class);
        SharedPreferences prefs = SecurityUtils.getEncryptedPrefs(this);
        username = prefs.getString("username", null);

        etFullName = findViewById(R.id.et_edit_fullname);
        etEmail = findViewById(R.id.et_edit_email);
        etMajor = findViewById(R.id.et_edit_major);
        btnSave = findViewById(R.id.btn_save_profile);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        loadUserData();

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadUserData() {
        if (username == null) return;
        // Observe user via ViewModel to avoid direct DB access in Activity
        userViewModel.getUserByUsernameLive(username).observe(this, user -> {
            currentUser = user;
            if (currentUser != null) {
                etFullName.setText(currentUser.fullName);
                etEmail.setText(currentUser.email);
                etMajor.setText(currentUser.major);
            }
        });
    }

    private void saveProfile() {
        if (currentUser == null) return;

        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String major = etMajor.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Name and Email cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUser.fullName = fullName;
        currentUser.email = email;
        currentUser.major = major;

        // Delegate update to ViewModel/Repository which handles background threading
        userViewModel.updateUser(currentUser);

        // Update SharedPreferences session
        SharedPreferences prefs = SecurityUtils.getEncryptedPrefs(this);
        prefs.edit()
                .putString("email", currentUser.email)
                .putString("fullName", currentUser.fullName)
                .apply();

        Toast.makeText(this, "Profile Updated!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
