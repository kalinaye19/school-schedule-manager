package com.example.schoolschedulemanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.schoolschedulemanager.utils.SecurityUtils;

public class PinLockActivity extends AppCompatActivity {

    private EditText etPin;
    private Button btnUnlock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin_lock);

        etPin = findViewById(R.id.et_pin);
        btnUnlock = findViewById(R.id.btn_unlock);

        btnUnlock.setOnClickListener(v -> {
            String inputPin = etPin.getText().toString();
            
            // Get the saved PIN from secure storage
            SharedPreferences securePrefs = SecurityUtils.getEncryptedPrefs(this);
            String savedPin = securePrefs.getString("AppPin", "1234"); // Default is 1234
            
            if (savedPin.equals(inputPin)) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                etPin.setText("");
            }
        });
    }
}
