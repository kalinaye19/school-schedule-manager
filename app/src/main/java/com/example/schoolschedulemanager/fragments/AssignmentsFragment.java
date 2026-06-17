package com.example.schoolschedulemanager.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.adapter.AssignmentAdapter;
import com.example.schoolschedulemanager.database.entity.Assignment;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.viewmodel.AssignmentViewModel;
import com.example.schoolschedulemanager.viewmodel.ScheduleViewModel;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignmentsFragment extends Fragment implements AssignmentAdapter.OnStatusChangeListener {
    private AssignmentViewModel viewModel;
    private RecyclerView recyclerView;
    private AssignmentAdapter adapter;
    private List<Assignment> allAssignments = new ArrayList<>();
    private Map<String, String> courseColors = new HashMap<>();
    private ScheduleViewModel scheduleViewModel;
    private int currentFilterChipId = R.id.chip_all_priority;
    private boolean isObserverInitialized = false;
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_assignments, container, false);

        android.content.SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(requireContext());
        currentUsername = prefs.getString("username", "Kali");

        recyclerView = view.findViewById(R.id.rv_assignments);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        ChipGroup chipGroup = view.findViewById(R.id.chip_group_priority);
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            currentFilterChipId = checkedId;
            applyFilter();
        });

        viewModel = new ViewModelProvider(this).get(AssignmentViewModel.class);
        scheduleViewModel = new ViewModelProvider(this).get(ScheduleViewModel.class);

        // Initialize adapter
        if (adapter == null) {
            adapter = new AssignmentAdapter(requireContext(), new ArrayList<>(), new HashMap<>());
            adapter.setOnStatusChangeListener(this);
            recyclerView.setAdapter(adapter);
        } else {
            if (recyclerView.getAdapter() != adapter) {
                recyclerView.setAdapter(adapter);
            }
        }

        setupSwipeToDelete();

        if (!isObserverInitialized) {
            setupObservers();
            isObserverInitialized = true;
        }

        return view;
    }

    // Handle checkbox status changes
    @Override
    public void onStatusChanged(Assignment assignment, boolean isChecked) {
        // Update the assignment status
        assignment.isCompleted = isChecked;

        // Update in database
        viewModel.update(assignment);

        // Show feedback
        String message = isChecked ? "✓ " + assignment.title + " completed!" : "↺ " + assignment.title + " marked as pending";
        Snackbar.make(recyclerView, message, Snackbar.LENGTH_SHORT).show();

        // Refresh filter to show updated list
        applyFilter();
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (adapter != null && position != RecyclerView.NO_POSITION) {
                    Assignment deletedItem = adapter.getItemAt(position);
                    if (deletedItem != null) {
                        // Delete from database
                        viewModel.delete(deletedItem);

                        // Show Undo Snackbar
                        Snackbar.make(recyclerView, "Assignment Deleted", Snackbar.LENGTH_LONG)
                                .setAction("UNDO", v -> viewModel.insert(deletedItem))
                                .show();
                    }
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    private void setupObservers() {
        // Observe assignments
        viewModel.getAllAssignmentsLive(currentUsername).observe(getViewLifecycleOwner(), assignments -> {
            if (assignments != null) {
                allAssignments = new ArrayList<>(assignments);
                applyFilter();
            }
        });

        // Observe course colors
        scheduleViewModel.getAllSchedulesLive(currentUsername).observe(getViewLifecycleOwner(), schedules -> {
            if (schedules != null) {
                courseColors.clear();
                for (ClassSchedule s : schedules) {
                    if (s.getCourseName() != null && s.getColorHex() != null) {
                        courseColors.put(s.getCourseName(), s.getColorHex());
                    }
                }
                if (adapter != null) {
                    adapter.updateColors(courseColors);
                }
            }
        });
    }

    private void applyFilter() {
        if (allAssignments == null || allAssignments.isEmpty()) {
            updateList(new ArrayList<>());
            return;
        }

        if (currentFilterChipId == R.id.chip_all_priority) {
            updateList(new ArrayList<>(allAssignments));
            return;
        }

        String priority;
        if (currentFilterChipId == R.id.chip_high) {
            priority = "High";
        } else if (currentFilterChipId == R.id.chip_medium) {
            priority = "Medium";
        } else if (currentFilterChipId == R.id.chip_low) {
            priority = "Low";
        } else {
            priority = "";
        }

        if (priority.isEmpty()) {
            updateList(new ArrayList<>(allAssignments));
            return;
        }

        List<Assignment> filtered = new ArrayList<>();
        for (Assignment a : allAssignments) {
            if (a.priority != null && a.priority.equalsIgnoreCase(priority)) {
                filtered.add(a);
            }
        }
        updateList(filtered);
    }

    private void updateList(List<Assignment> list) {
        if (adapter != null && list != null) {
            adapter.updateData(list);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        recyclerView = null;
    }
}


