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
import com.example.schoolschedulemanager.adapter.ScheduleAdapter;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import com.example.schoolschedulemanager.viewmodel.ScheduleViewModel;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class ScheduleListFragment extends Fragment {

    private RecyclerView recyclerView;
    private ScheduleViewModel viewModel;
    private ScheduleAdapter adapter;
    private List<ClassSchedule> allSchedules = new ArrayList<>();
    private int currentFilterChipId = R.id.chip_all;
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_schedule_list, container, false);

        android.content.SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(requireContext());
        currentUsername = prefs.getString("username", "Kali");

        recyclerView = view.findViewById(R.id.rv_schedules);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        ChipGroup chipGroup = view.findViewById(R.id.chip_group_days);
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            currentFilterChipId = checkedId;
            filterSchedules(checkedId);
        });

        viewModel = new ViewModelProvider(requireActivity()).get(ScheduleViewModel.class);

        // Initialize adapter ONCE (fix for double-tap bug)
        if (adapter == null) {
            adapter = new ScheduleAdapter(requireContext(), new ArrayList<>());
            recyclerView.setAdapter(adapter);
        } else {
            if (recyclerView.getAdapter() != adapter) {
                recyclerView.setAdapter(adapter);
            }
        }

        // Swipe to Delete
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (adapter != null && position != RecyclerView.NO_POSITION) {
                    ClassSchedule deletedItem = adapter.getItemAt(position);
                    if (deletedItem != null) {
                        viewModel.delete(deletedItem);
                        Snackbar.make(recyclerView, "Schedule Deleted", Snackbar.LENGTH_LONG)
                                .setAction("UNDO", v -> viewModel.insert(deletedItem))
                                .show();
                    }
                }
            }
        }).attachToRecyclerView(recyclerView);

        // Observe LiveData for schedules
        viewModel.getAllSchedulesLive(currentUsername).observe(getViewLifecycleOwner(), schedules -> {
            if (schedules != null) {
                allSchedules = new ArrayList<>(schedules);
                filterSchedules(chipGroup.getCheckedChipId());
            }
        });

        return view;
    }

    private void filterSchedules(int checkedId) {
        if (allSchedules == null || allSchedules.isEmpty()) {
            updateList(new ArrayList<>());
            return;
        }

        if (checkedId == R.id.chip_all) {
            updateList(new ArrayList<>(allSchedules));
            return;
        }

        String day;
        if (checkedId == R.id.chip_monday) day = "Monday";
        else if (checkedId == R.id.chip_tuesday) day = "Tuesday";
        else if (checkedId == R.id.chip_wednesday) day = "Wednesday";
        else if (checkedId == R.id.chip_thursday) day = "Thursday";
        else if (checkedId == R.id.chip_friday) day = "Friday";
        else day = "";

        if (day.isEmpty()) {
            updateList(new ArrayList<>(allSchedules));
            return;
        }

        List<ClassSchedule> filtered = new ArrayList<>();
        for (ClassSchedule s : allSchedules) {
            if (s.getDayOfWeek() != null && s.getDayOfWeek().toLowerCase().contains(day.toLowerCase())) {
                filtered.add(s);
            }
        }
        updateList(filtered);
    }

    private void updateList(List<ClassSchedule> list) {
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