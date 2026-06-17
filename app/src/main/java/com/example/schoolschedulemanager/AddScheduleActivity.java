package com.example.schoolschedulemanager;

import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.viewmodel.ScheduleViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class AddScheduleActivity extends AppCompatActivity {

    private EditText etCourseName, etCourseCode, etLecturerName, etLocation;
    private LinearLayout llTimesContainer;
    private ChipGroup cgDays;
    private ScheduleViewModel viewModel;
    private String selectedColorHex = "#6200EE"; // Default purple
    private int scheduleId = -1;
    private String currentUsername;
    private Map<String, View> dayTimeRows = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_schedule);

        SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(this);
        currentUsername = prefs.getString("username", "Kali");

        // Link UI
        etCourseName = findViewById(R.id.et_course_name);
        etCourseCode = findViewById(R.id.et_course_code);
        etLecturerName = findViewById(R.id.et_lecturer_name);
        etLocation = findViewById(R.id.et_location);
        cgDays = findViewById(R.id.cg_days);
        llTimesContainer = findViewById(R.id.ll_times_container);
        Button btnSave = findViewById(R.id.btn_save_schedule);
        ImageView ivBack = findViewById(R.id.iv_back);

        // Check Mode
        if (getIntent().hasExtra("SCHEDULE_ID")) {
            scheduleId = getIntent().getIntExtra("SCHEDULE_ID", -1);
            TextView tvTitle = findViewById(R.id.tv_title_schedule);
            if (tvTitle != null) tvTitle.setText(R.string.edit_schedule);
        }

        ivBack.setOnClickListener(v -> finish());
        setupColorPickers();
        setupDayChips();

        viewModel = new ViewModelProvider(this).get(ScheduleViewModel.class);

        if (scheduleId != -1) loadExistingData();

        btnSave.setOnClickListener(v -> saveSchedule());
    }

    private void setupDayChips() {
        for (int i = 0; i < cgDays.getChildCount(); i++) {
            Chip chip = (Chip) cgDays.getChildAt(i);
            chip.setOnClickListener(v -> {
                String dayName = chip.getText().toString();
                if (chip.isChecked()) {
                    addTimeRow(dayName, "", "");
                } else {
                    removeTimeRow(dayName);
                }
            });
        }
    }

    private void addTimeRow(String day, String startTime, String endTime) {
        if (dayTimeRows.containsKey(day)) return;

        View rowView = getLayoutInflater().inflate(R.layout.item_day_time_row, llTimesContainer, false);
        TextView tvDayName = rowView.findViewById(R.id.tv_day_name);
        EditText etStart = rowView.findViewById(R.id.et_row_start_time);
        EditText etEnd = rowView.findViewById(R.id.et_row_end_time);

        tvDayName.setText(day);
        etStart.setText(startTime);
        etEnd.setText(endTime);

        etStart.setOnClickListener(v -> showTimePicker(etStart));
        etEnd.setOnClickListener(v -> showTimePicker(etEnd));

        llTimesContainer.addView(rowView);
        dayTimeRows.put(day, rowView);
    }

    private void removeTimeRow(String day) {
        View rowView = dayTimeRows.get(day);
        if (rowView != null) {
            llTimesContainer.removeView(rowView);
            dayTimeRows.remove(day);
        }
    }

    private void loadExistingData() {
        // Observe the schedule via LiveData (Repository handles threading)
        viewModel.getScheduleByIdLive(scheduleId).observe(this, s -> {
            if (s != null) {
                etCourseName.setText(s.getCourseName());
                etCourseCode.setText(s.getCourseCode());
                etLecturerName.setText(s.getLecturerName());
                etLocation.setText(s.getClassroomLocation());
                
                String dayStr = s.getDayOfWeek();
                if (dayStr != null) {
                    String[] selected = dayStr.split(", ");
                    for (String d : selected) {
                        String trimmedDay = d.trim();
                        for (int i = 0; i < cgDays.getChildCount(); i++) {
                            Chip chip = (Chip) cgDays.getChildAt(i);
                            if (chip.getText().toString().equalsIgnoreCase(trimmedDay)) {
                                chip.setChecked(true);
                                addTimeRow(chip.getText().toString(), s.getStartTime(), s.getEndTime());
                            }
                        }
                    }
                }
                
                selectedColorHex = s.getColorHex();
            }
        });
    }

    private void saveSchedule() {
        String course = etCourseName.getText().toString().trim();
        String code = etCourseCode.getText().toString().trim();
        String lecturer = etLecturerName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (course.isEmpty() || dayTimeRows.isEmpty()) {
            Toast.makeText(this, R.string.select_at_least_one_day, Toast.LENGTH_SHORT).show();
            return;
        }

        if (scheduleId != -1) {
            // Editing - Update current entry with first available row (usually only one in edit mode)
            Map.Entry<String, View> firstEntry = dayTimeRows.entrySet().iterator().next();
            String day = firstEntry.getKey();
            View row = firstEntry.getValue();
            String start = ((EditText)row.findViewById(R.id.et_row_start_time)).getText().toString().trim();
            String end = ((EditText)row.findViewById(R.id.et_row_end_time)).getText().toString().trim();

            ClassSchedule s = new ClassSchedule(course, code, lecturer, day, start, end, location, selectedColorHex);
            s.setUsername(currentUsername);
            s.setId(scheduleId);
            viewModel.update(s);
        } else {
            // New Entry - Save each row as a separate ClassSchedule
            for (Map.Entry<String, View> entry : dayTimeRows.entrySet()) {
                String day = entry.getKey();
                View row = entry.getValue();
                String start = ((EditText)row.findViewById(R.id.et_row_start_time)).getText().toString().trim();
                String end = ((EditText)row.findViewById(R.id.et_row_end_time)).getText().toString().trim();

                if (!start.isEmpty()) {
                    ClassSchedule s = new ClassSchedule(course, code, lecturer, day, start, end, location, selectedColorHex);
                    s.setUsername(currentUsername);
                    viewModel.insert(s);
                    scheduleNotification(course, day, start);
                }
            }
        }
        finish();
    }

    private void setupColorPickers() {
        View.OnClickListener l = v -> {
            resetColorDots();
            v.setAlpha(0.5f);
            int id = v.getId();
            if (id == R.id.color_blue) selectedColorHex = "#2196F3";
            else if (id == R.id.color_green) selectedColorHex = "#4CAF50";
            else if (id == R.id.color_orange) selectedColorHex = "#FF9800";
            else if (id == R.id.color_red) selectedColorHex = "#F44336";
            else if (id == R.id.color_purple) selectedColorHex = "#9C27B0";
        };
        findViewById(R.id.color_blue).setOnClickListener(l);
        findViewById(R.id.color_green).setOnClickListener(l);
        findViewById(R.id.color_orange).setOnClickListener(l);
        findViewById(R.id.color_red).setOnClickListener(l);
        findViewById(R.id.color_purple).setOnClickListener(l);
    }

    private void resetColorDots() {
        findViewById(R.id.color_blue).setAlpha(1.0f);
        findViewById(R.id.color_green).setAlpha(1.0f);
        findViewById(R.id.color_orange).setAlpha(1.0f);
        findViewById(R.id.color_red).setAlpha(1.0f);
        findViewById(R.id.color_purple).setAlpha(1.0f);
    }

    private void showTimePicker(EditText e) {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (v, h, m) -> e.setText(String.format(Locale.getDefault(), "%02d:%02d", h, m)), 
            c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void scheduleNotification(String name, String day, String time) {
        android.app.AlarmManager am = (android.app.AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(this, com.example.schoolschedulemanager.receiver.NotificationReceiver.class);
        i.putExtra("courseName", name);
        i.putExtra("username", currentUsername);
        android.app.PendingIntent pi = android.app.PendingIntent.getBroadcast(this, (int)System.currentTimeMillis(), i, 
            android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
        
        Calendar cal = Calendar.getInstance();
        try {
            String[] p = time.split(":");
            cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(p[0]));
            cal.set(Calendar.MINUTE, Integer.parseInt(p[1]));
            cal.set(Calendar.SECOND, 0);
            int d = getDayOfWeekInt(day);
            if (d != -1) cal.set(Calendar.DAY_OF_WEEK, d);
            
            if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
                cal.add(Calendar.DAY_OF_YEAR, 7);
            }
            
            android.util.Log.d("AddSchedule", "Scheduling alarm for: " + cal.getTime());

            if (am != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (am.canScheduleExactAlarms()) {
                        am.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
                    } else {
                        am.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
                        Toast.makeText(this, "Exact alarm permission missing. Notification might be slightly delayed.", Toast.LENGTH_LONG).show();
                    }
                } else {
                    am.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
                }
                Toast.makeText(this, "Reminder set for " + cal.getTime(), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception ex) {
            android.util.Log.e("AddSchedule", "Error scheduling notification", ex);
        }
    }

    private int getDayOfWeekInt(String d) {
        switch (d.toLowerCase()) {
            case "sunday": return Calendar.SUNDAY;
            case "monday": return Calendar.MONDAY;
            case "tuesday": return Calendar.TUESDAY;
            case "wednesday": return Calendar.WEDNESDAY;
            case "thursday": return Calendar.THURSDAY;
            case "friday": return Calendar.FRIDAY;
            case "saturday": return Calendar.SATURDAY;
            default: return -1;
        }
    }
}
