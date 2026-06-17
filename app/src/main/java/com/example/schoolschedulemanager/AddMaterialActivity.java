package com.example.schoolschedulemanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.database.entity.StudyMaterial;


import java.util.ArrayList;
import java.util.List;


public class AddMaterialActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etLink;
    private AutoCompleteTextView spinnerCourse;
    private Button btnPickFile, btnSave;
    private com.example.schoolschedulemanager.viewmodel.MaterialsViewModel materialsViewModel;
    private com.example.schoolschedulemanager.viewmodel.ScheduleViewModel scheduleViewModel;
    private Uri selectedFileUri;
    private String currentUsername;

    private final ActivityResultLauncher<String> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedFileUri = uri;
                    etLink.setText("File selected: " + uri.getLastPathSegment());
                    Toast.makeText(this, "File ready for upload", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_material);

        SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(this);
        currentUsername = prefs.getString("username", "Kali");

        materialsViewModel = new ViewModelProvider(this).get(com.example.schoolschedulemanager.viewmodel.MaterialsViewModel.class);
        scheduleViewModel = new ViewModelProvider(this).get(com.example.schoolschedulemanager.viewmodel.ScheduleViewModel.class);

        etTitle = findViewById(R.id.et_material_title);
        etDescription = findViewById(R.id.et_material_description);
        etLink = findViewById(R.id.et_material_link);
        spinnerCourse = findViewById(R.id.spinner_course_material);
        btnPickFile = findViewById(R.id.btn_pick_file);
        btnSave = findViewById(R.id.btn_save_material);

        findViewById(R.id.iv_back_material).setOnClickListener(v -> finish());

        btnPickFile.setOnClickListener(v -> filePickerLauncher.launch("*/*"));

        loadCourses();

        btnSave.setOnClickListener(v -> saveMaterial());
    }

    private void loadCourses() {
        scheduleViewModel.getAllSchedulesLive(currentUsername).observe(this, schedules -> {
            List<String> courseNames = new ArrayList<>();
            if (schedules != null) {
                for (ClassSchedule s : schedules) {
                    if (!courseNames.contains(s.getCourseName())) {
                        courseNames.add(s.getCourseName());
                    }
                }
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, courseNames);
            spinnerCourse.setAdapter(adapter);
        });
    }

    private void saveMaterial() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String link = etLink.getText().toString().trim();
        String course = spinnerCourse.getText().toString().trim();

        if (title.isEmpty() || course.isEmpty()) {
            Toast.makeText(this, "Please fill in title and course", Toast.LENGTH_SHORT).show();
            return;
        }

        // Delegate file handling and insertion to Repository via ViewModel (runs on background executor)
        if (selectedFileUri != null) {
            materialsViewModel.insertWithFile(selectedFileUri, title, description, course, currentUsername);
        } else {
            com.example.schoolschedulemanager.database.entity.StudyMaterial material = new StudyMaterial(title, description, link, course, System.currentTimeMillis());
            material.username = currentUsername;
            materialsViewModel.insert(material);
        }

        Toast.makeText(this, "Material added successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}
