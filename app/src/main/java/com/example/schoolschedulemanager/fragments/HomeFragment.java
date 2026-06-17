package com.example.schoolschedulemanager.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.adapter.AssignmentAdapter;
import com.example.schoolschedulemanager.adapter.ExamAdapter;
import com.example.schoolschedulemanager.adapter.ScheduleAdapter;
import com.example.schoolschedulemanager.database.entity.Assignment;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.database.entity.Exam;
import com.example.schoolschedulemanager.viewmodel.AssignmentViewModel;
import com.example.schoolschedulemanager.viewmodel.ExamViewModel;
import com.example.schoolschedulemanager.viewmodel.HomeViewModel;
import com.example.schoolschedulemanager.viewmodel.ScheduleViewModel;
import com.example.schoolschedulemanager.utils.SecurityUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    private ScheduleViewModel scheduleViewModel;
    private AssignmentViewModel assignmentViewModel;
    private ExamViewModel examViewModel;
    private String currentUsername;
    private HomeViewModel homeViewModel;
    
    private TextView tvUserName, tvClasses, tvAssignments, tvExams;
    private RecyclerView rvTodayClasses, rvUpcomingAssignments, rvUpcomingExams;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Header & Stats
        tvUserName = view.findViewById(R.id.tv_user_name_home);
        tvClasses = view.findViewById(R.id.tv_count_classes_top);
        tvAssignments = view.findViewById(R.id.tv_count_assignments_top);
        tvExams = view.findViewById(R.id.tv_count_exams_top);
        
        // Lists
        rvTodayClasses = view.findViewById(R.id.rv_today_classes);
        rvTodayClasses.setLayoutManager(new LinearLayoutManager(getContext()));
        
        rvUpcomingAssignments = view.findViewById(R.id.rv_upcoming_assignments);
        rvUpcomingAssignments.setLayoutManager(new LinearLayoutManager(getContext()));
        
        rvUpcomingExams = view.findViewById(R.id.rv_upcoming_exams);
        rvUpcomingExams.setLayoutManager(new LinearLayoutManager(getContext()));

        // Bottom Nav for "View all" buttons
        BottomNavigationView bottomNav = getActivity() != null ? getActivity().findViewById(R.id.bottom_nav) : null;

        view.findViewById(R.id.tv_view_all_classes).setOnClickListener(v -> {
            if (bottomNav != null) bottomNav.setSelectedItemId(R.id.nav_schedule);
        });

        view.findViewById(R.id.tv_view_all_assignments).setOnClickListener(v -> {
            if (bottomNav != null) bottomNav.setSelectedItemId(R.id.nav_assignments);
        });

        view.findViewById(R.id.tv_view_all_exams).setOnClickListener(v -> {
            if (bottomNav != null) bottomNav.setSelectedItemId(R.id.nav_exams);
        });

        view.findViewById(R.id.cv_profile_icon).setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new ProfileFragment())
                    .addToBackStack(null)
                    .commit();
        });

        view.findViewById(R.id.iv_notification_bell).setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new NotificationHistoryFragment())
                    .addToBackStack(null)
                    .commit();
        });

        scheduleViewModel = new ViewModelProvider(this).get(ScheduleViewModel.class);
        assignmentViewModel = new ViewModelProvider(this).get(AssignmentViewModel.class);
        examViewModel = new ViewModelProvider(this).get(ExamViewModel.class);

        SharedPreferences prefs = SecurityUtils.getEncryptedPrefs(requireContext());
        currentUsername = prefs.getString("username", "Kali");

        homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        homeViewModel.init(currentUsername);

        updateUserName();
        setupAdapters();
        observeDataAndPopulate();

        return view;
    }

    private void updateUserName() {
        tvUserName.setText(currentUsername + " 👋");
    }
    private void setupAdapters() {
        // Create single adapter instances and reuse them
        rvTodayClasses.setAdapter(new ScheduleAdapter(requireContext(), new ArrayList<>()));
        rvUpcomingAssignments.setAdapter(new AssignmentAdapter(requireContext(), new ArrayList<>(), new HashMap<>()));
        rvUpcomingExams.setAdapter(new ExamAdapter(new ArrayList<>()));
    }

    private void observeDataAndPopulate() {
        // Observe schedules via ViewModel LiveData
        scheduleViewModel.getAllSchedulesLive(currentUsername).observe(getViewLifecycleOwner(), schedules -> {
            // Update today's classes and course colors
            String today = Calendar.getInstance().getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.getDefault());
            List<ClassSchedule> todaySchedules = new ArrayList<>();
            if (schedules != null) {
                for (ClassSchedule s : schedules) {
                    if (s.getDayOfWeek() != null && s.getDayOfWeek().contains(today)) {
                        todaySchedules.add(s);
                    }
                }
            }
            // Update today's classes adapter
            ScheduleAdapter sa = (ScheduleAdapter) rvTodayClasses.getAdapter();
            if (sa != null) sa.updateData(todaySchedules);
        });

        homeViewModel.getTotalClassesLive().observe(getViewLifecycleOwner(), count -> {
            tvClasses.setText(String.valueOf(count));
        });

        // Observe assignments via ViewModel LiveData
        assignmentViewModel.getAllAssignmentsLive(currentUsername).observe(getViewLifecycleOwner(), assignments -> {
            // Update assignments adapter
            AssignmentAdapter aa = (AssignmentAdapter) rvUpcomingAssignments.getAdapter();
            if (aa != null) aa.updateData(assignments != null ? assignments : new ArrayList<>());
        });

        homeViewModel.getTotalAssignmentsLive().observe(getViewLifecycleOwner(), count -> {
            tvAssignments.setText(String.valueOf(count));
        });

        // Observe exams via ViewModel LiveData
        examViewModel.getAllExamsLive(currentUsername).observe(getViewLifecycleOwner(), exams -> {
            // Update exams adapter
            ExamAdapter ea = (ExamAdapter) rvUpcomingExams.getAdapter();
            if (ea != null) ea.updateData(exams != null ? exams : new ArrayList<>());
        });

        homeViewModel.getTotalExamsLive().observe(getViewLifecycleOwner(), count -> {
            tvExams.setText(String.valueOf(count));
        });
    }
}
