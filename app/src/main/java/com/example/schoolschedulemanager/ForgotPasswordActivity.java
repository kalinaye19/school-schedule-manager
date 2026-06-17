package com.example.schoolschedulemanager;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.schoolschedulemanager.database.entity.User;
import com.example.schoolschedulemanager.viewmodel.UserViewModel;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail, etNewPassword;
    private TextInputLayout tilNewPassword;
    private Button btnAction;
    private UserViewModel userViewModel;
    private User foundUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        userViewModel = new androidx.lifecycle.ViewModelProvider(this).get(UserViewModel.class);

        etEmail = findViewById(R.id.et_forgot_email);
        etNewPassword = findViewById(R.id.et_forgot_new_password);
        tilNewPassword = findViewById(R.id.til_new_password);
        btnAction = findViewById(R.id.btn_forgot_action);

        findViewById(R.id.btn_back_forgot).setOnClickListener(v -> finish());

        btnAction.setOnClickListener(v -> {
            if (foundUser == null) {
                verifyEmail();
            } else {
                resetPassword();
            }
        });
    }

    private void verifyEmail() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
            return;
        }
        userViewModel.verifyEmail(email);
        userViewModel.getEmailCheckResult().observe(this, user -> {
            foundUser = user;
            if (foundUser != null) {
                tilNewPassword.setVisibility(View.VISIBLE);
                etEmail.setEnabled(false);
                btnAction.setText("Reset Password");
                Toast.makeText(this, "Email verified! Enter new password.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Email not found in our records", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resetPassword() {
        String newPass = etNewPassword.getText().toString().trim();
        if (newPass.isEmpty()) {
            Toast.makeText(this, "Please enter a new password", Toast.LENGTH_SHORT).show();
            return;
        }

        foundUser.password = newPass;
        userViewModel.updateUser(foundUser);
        Toast.makeText(this, "Password reset successfully! Please login.", Toast.LENGTH_LONG).show();
        finish();
    }
}
