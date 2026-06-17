package com.example.schoolschedulemanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.schoolschedulemanager.database.entity.User;
import com.example.schoolschedulemanager.viewmodel.UserViewModel;
import com.example.schoolschedulemanager.utils.SecurityUtils;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userViewModel = new androidx.lifecycle.ViewModelProvider(this).get(UserViewModel.class);

        etUsername = findViewById(R.id.et_login_username);
        etPassword = findViewById(R.id.et_login_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_go_to_register);
        TextView tvForgot = findViewById(R.id.tv_forgot_password);

        // Back button
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Forgot Password
        tvForgot.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

        // Social login buttons
        findViewById(R.id.btn_google).setOnClickListener(v -> 
            Toast.makeText(this, "Google login coming soon!", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btn_microsoft).setOnClickListener(v -> 
            Toast.makeText(this, "Microsoft login coming soon!", Toast.LENGTH_SHORT).show());

        // Click Login Button
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                // Use ViewModel to perform login on background thread and observe result
                userViewModel.login(username, password);
                userViewModel.getLoginResult().observe(this, user -> {
                    if (user != null) {
                        // Save session securely
                        SharedPreferences prefs = SecurityUtils.getEncryptedPrefs(LoginActivity.this);
                        prefs.edit()
                                .putString("username", user.username)
                                .putLong("login_timestamp", System.currentTimeMillis())
                                .apply();

                        Toast.makeText(this, "Welcome " + user.username + "!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Invalid Username or Password", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        // Click text to go to Register Screen
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }
}
