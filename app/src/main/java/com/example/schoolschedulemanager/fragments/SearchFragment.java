package com.example.schoolschedulemanager.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.SearchView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.lifecycle.ViewModelProvider;
import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.adapter.SearchAdapter;
import com.example.schoolschedulemanager.database.entity.Assignment;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.database.entity.Exam;
import com.example.schoolschedulemanager.database.entity.StudyMaterial;
import com.example.schoolschedulemanager.viewmodel.AssignmentViewModel;
import com.example.schoolschedulemanager.viewmodel.ExamViewModel;
import com.example.schoolschedulemanager.viewmodel.MaterialsViewModel;
import com.example.schoolschedulemanager.viewmodel.ScheduleViewModel;
import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private RecyclerView recyclerView;
    private SearchView searchView;
    private SearchAdapter adapter;
    private ScheduleViewModel scheduleViewModel;
    private AssignmentViewModel assignmentViewModel;
    private ExamViewModel examViewModel;
    private MaterialsViewModel materialsViewModel;
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        android.content.SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(requireContext());
        currentUsername = prefs.getString("username", "Kali");

        recyclerView = view.findViewById(R.id.rv_search_results);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        adapter = new SearchAdapter();
        recyclerView.setAdapter(adapter);

        scheduleViewModel = new ViewModelProvider(this).get(ScheduleViewModel.class);
        assignmentViewModel = new ViewModelProvider(this).get(AssignmentViewModel.class);
        examViewModel = new ViewModelProvider(this).get(ExamViewModel.class);
        materialsViewModel = new ViewModelProvider(this).get(MaterialsViewModel.class);

        searchView = view.findViewById(R.id.search_view);

        if (searchView != null) {
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    performSearch(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    if (newText.isEmpty()) {
                        adapter.updateData(new ArrayList<>());
                    } else {
                        performSearch(newText);
                    }
                    return true;
                }
            });
        }

        return view;
    }

    private void performSearch(String query) {
        List<SearchAdapter.SearchItem> combinedResults = new ArrayList<>();
        
        // Use a single update method to manage results from multiple sources
        scheduleViewModel.searchSchedulesLive(currentUsername, query).observe(getViewLifecycleOwner(), schedules -> {
            if (schedules != null) {
                // Clear and re-add to avoid duplicates if observer fires multiple times
                combinedResults.removeIf(item -> "Schedule".equals(item.type));
                for (ClassSchedule s : schedules) {
                    combinedResults.add(new SearchAdapter.SearchItem(s.getCourseName(), s.getCourseCode(), "Schedule"));
                }
                adapter.updateData(new ArrayList<>(combinedResults));
            }
        });

        assignmentViewModel.searchAssignmentsLive(currentUsername, query).observe(getViewLifecycleOwner(), assignments -> {
            if (assignments != null) {
                combinedResults.removeIf(item -> "Assignment".equals(item.type));
                for (Assignment a : assignments) {
                    combinedResults.add(new SearchAdapter.SearchItem(a.title, a.courseName, "Assignment"));
                }
                adapter.updateData(new ArrayList<>(combinedResults));
            }
        });

        examViewModel.searchExamsLive(currentUsername, query).observe(getViewLifecycleOwner(), exams -> {
            if (exams != null) {
                combinedResults.removeIf(item -> "Exam".equals(item.type));
                for (Exam e : exams) {
                    combinedResults.add(new SearchAdapter.SearchItem(e.subject, e.examDate, "Exam"));
                }
                adapter.updateData(new ArrayList<>(combinedResults));
            }
        });

        materialsViewModel.searchMaterialsLive(currentUsername, query).observe(getViewLifecycleOwner(), materials -> {
            if (materials != null) {
                combinedResults.removeIf(item -> "Material".equals(item.type));
                for (StudyMaterial m : materials) {
                    combinedResults.add(new SearchAdapter.SearchItem(m.title, m.courseName, "Material"));
                }
                adapter.updateData(new ArrayList<>(combinedResults));
            }
        });
    }
}
