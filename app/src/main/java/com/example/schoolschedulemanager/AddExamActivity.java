package com.example.schoolschedulemanager;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.database.entity.Exam;
import com.example.schoolschedulemanager.viewmodel.ExamViewModel;
import com.example.schoolschedulemanager.viewmodel.ScheduleViewModel;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddExamActivity extends AppCompatActivity {

    private EditText etDate;
    private AutoCompleteTextView spinnerSubject;
    private ExamViewModel examViewModel;
    private ScheduleViewModel scheduleViewModel;
    private boolean isEditMode = false;
    private int editingExamId = -1;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_exam);

        SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(this);
        currentUsername = prefs.getString("username", "Kali");

        examViewModel = new ViewModelProvider(this).get(ExamViewModel.class);
        scheduleViewModel = new ViewModelProvider(this).get(ScheduleViewModel.class);

        spinnerSubject = findViewById(R.id.spinner_subject_exam);
        etDate = findViewById(R.id.et_exam_date);
        Button btnSave = findViewById(R.id.btn_save_exam);

        findViewById(R.id.iv_back_exam).setOnClickListener(v -> finish());

        checkEditMode();
        etDate.setOnClickListener(v -> showDatePicker());
        loadSubjects();
        btnSave.setOnClickListener(v -> saveExam());
    }

    private void checkEditMode() {
        isEditMode = getIntent().getBooleanExtra("is_edit", false);

        if (isEditMode) {
            editingExamId = getIntent().getIntExtra("exam_id", -1);
            String subject = getIntent().getStringExtra("exam_subject");
            String date = getIntent().getStringExtra("exam_date");

            if (subject != null) {
                spinnerSubject.setText(subject, false);
            }
            if (date != null) {
                etDate.setText(date);
            }

            Button btnSave = findViewById(R.id.btn_save_exam);
            btnSave.setText("Update Exam");
        }
    }

    private void loadSubjects() {
        scheduleViewModel.getAllSchedulesLive(currentUsername).observe(this, schedules -> {
            List<String> subjects = new ArrayList<>();
            if (schedules != null) {
                for (ClassSchedule s : schedules) {
                    String courseName = s.getCourseName();
                    if (courseName != null && !subjects.contains(courseName)) {
                        subjects.add(courseName);
                    }
                }
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, subjects);
            spinnerSubject.setAdapter(adapter);
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            etDate.setText(selectedDate);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveExam() {
        String subject = spinnerSubject.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (subject.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isEditMode) {
            Exam exam = new Exam(subject, date);
            exam.username = currentUsername;
            exam.id = editingExamId;
            examViewModel.update(exam);
            Toast.makeText(this, "Exam updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            Exam exam = new Exam(subject, date);
            exam.username = currentUsername;
            examViewModel.insert(exam);
            Toast.makeText(this, "Exam added successfully", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
