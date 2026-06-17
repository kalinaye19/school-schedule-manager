package com.example.schoolschedulemanager;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.schoolschedulemanager.utils.SecurityUtils;

public class ChangePinActivity extends AppCompatActivity {

    private EditText etCurrent, etNew, etConfirm;
    private SharedPreferences securePrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_pin);

        securePrefs = SecurityUtils.getEncryptedPrefs(this);

        etCurrent = findViewById(R.id.et_current_pin);
        etNew = findViewById(R.id.et_new_pin);
        etConfirm = findViewById(R.id.et_confirm_pin);
        Button btnSave = findViewById(R.id.btn_save_pin);

        findViewById(R.id.btn_back_pin).setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String current = etCurrent.getText().toString();
            String newPin = etNew.getText().toString();
            String confirm = etConfirm.getText().toString();

            String savedPin = securePrefs.getString("AppPin", "1234");

            if (!savedPin.equals(current)) {
                Toast.makeText(this, "Current PIN is incorrect", Toast.LENGTH_SHORT).show();
            } else if (newPin.length() != 4) {
                Toast.makeText(this, "New PIN must be 4 digits", Toast.LENGTH_SHORT).show();
            } else if (!newPin.equals(confirm)) {
                Toast.makeText(this, "New PINs do not match", Toast.LENGTH_SHORT).show();
            } else {
                securePrefs.edit().putString("AppPin", newPin).apply();
                Toast.makeText(this, "PIN Updated Successfully!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
