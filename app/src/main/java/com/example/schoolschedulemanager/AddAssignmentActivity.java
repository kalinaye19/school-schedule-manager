package com.example.schoolschedulemanager;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.schoolschedulemanager.database.entity.Assignment;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.viewmodel.AssignmentViewModel;
import com.example.schoolschedulemanager.viewmodel.ScheduleViewModel;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddAssignmentActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etDueDate;
    private AutoCompleteTextView spinnerCourse, spinnerPriority;
    private AssignmentViewModel assignmentViewModel;
    private ScheduleViewModel scheduleViewModel;
    private int assignmentId = -1;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_assignment);

        SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(this);
        currentUsername = prefs.getString("username", "Kali");

        etTitle = findViewById(R.id.et_assignment_title);
        etDescription = findViewById(R.id.et_assignment_description);
        etDueDate = findViewById(R.id.et_assignment_due_date);
        spinnerCourse = findViewById(R.id.spinner_course_assignment);
        spinnerPriority = findViewById(R.id.spinner_priority);
        Button btnSave = findViewById(R.id.btn_save_assignment);

        if (getIntent().hasExtra("ASSIGNMENT_ID")) {
            assignmentId = getIntent().getIntExtra("ASSIGNMENT_ID", -1);
            TextView tvTitle = findViewById(R.id.tv_title_assignment);
            if (tvTitle != null) tvTitle.setText("Edit Assignment");
        }

        findViewById(R.id.iv_back_assignment).setOnClickListener(v -> finish());
        etDueDate.setOnClickListener(v -> showDatePicker());

        setupSpinners();

        assignmentViewModel = new ViewModelProvider(this).get(AssignmentViewModel.class);
        scheduleViewModel = new ViewModelProvider(this).get(ScheduleViewModel.class);

        loadCourses();

        if (assignmentId != -1) loadExistingData();

        btnSave.setOnClickListener(v -> saveAssignment());
    }

    private void loadExistingData() {
        // Observe a single assignment via LiveData (repository handles threading)
        assignmentViewModel.getAssignmentByIdLive(assignmentId).observe(this, a -> {
            if (a != null) {
                etTitle.setText(a.title);
                etDescription.setText(a.description);
                etDueDate.setText(a.dueDate);
                spinnerCourse.setText(a.courseName, false);
                spinnerPriority.setText(a.priority, false);
            }
        });
    }

    private void setupSpinners() {
        String[] priorities = {"High", "Medium", "Low"};
        spinnerPriority.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, priorities));
    }

    private void loadCourses() {
        // Observe schedules LiveData and populate spinner (no direct DB access in Activity)
        scheduleViewModel.getAllSchedulesLive(currentUsername).observe(this, schedules -> {
            List<String> courseNames = new ArrayList<>();
            if (schedules != null) {
                for (ClassSchedule s : schedules) {
                    if (!courseNames.contains(s.getCourseName())) courseNames.add(s.getCourseName());
                }
            }
            spinnerCourse.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, courseNames));
        });
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (v, y, m, d) -> etDueDate.setText(String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d)), 
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveAssignment() {
        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String date = etDueDate.getText().toString().trim();
        String course = spinnerCourse.getText().toString().trim();
        String priority = spinnerPriority.getText().toString().trim();

        if (title.isEmpty() || date.isEmpty() || course.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Assignment a = new Assignment(title, course, desc, date, priority, false);
        a.username = currentUsername;
        try {
            if (assignmentId != -1) {
                a.id = assignmentId;
                assignmentViewModel.update(a);
            } else {
                assignmentViewModel.insert(a);
            }

            Toast.makeText(AddAssignmentActivity.this, "Assignment Saved!", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(AddAssignmentActivity.this, "Error saving assignment", Toast.LENGTH_SHORT).show();
        }
    }
}
