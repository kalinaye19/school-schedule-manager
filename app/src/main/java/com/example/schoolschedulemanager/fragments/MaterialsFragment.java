package com.example.schoolschedulemanager.fragments;

import android.content.Intent;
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

import com.example.schoolschedulemanager.AddMaterialActivity;
import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.adapter.MaterialAdapter;
import com.example.schoolschedulemanager.database.entity.StudyMaterial;
import com.example.schoolschedulemanager.viewmodel.MaterialsViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class MaterialsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ChipGroup chipGroup;
    private MaterialsViewModel viewModel;
    private MaterialAdapter adapter; // Reuse adapter instance
    private List<StudyMaterial> allMaterials = new ArrayList<>();
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_materials, container, false);

        android.content.SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(requireContext());
        currentUsername = prefs.getString("username", "Kali");

        recyclerView = view.findViewById(R.id.rv_materials);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        chipGroup = view.findViewById(R.id.chip_group_materials);
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            filterMaterials(checkedId);
        });

        viewModel = new ViewModelProvider(this).get(MaterialsViewModel.class);

        // Implement Swipe to Delete
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (adapter != null) {
                    StudyMaterial deletedItem = adapter.getItemAt(position);

                    // 1. Delete from database
                    viewModel.delete(deletedItem);

                    // 2. Show Undo Snackbar
                    Snackbar.make(recyclerView, "Material Deleted", Snackbar.LENGTH_LONG)
                            .setAction("UNDO", v -> viewModel.insert(deletedItem))
                            .show();
                }
            }
        }).attachToRecyclerView(recyclerView);

        // Observe LiveData for materials
        viewModel.getAllMaterialsLive(currentUsername).observe(getViewLifecycleOwner(), materials -> {
            if (materials != null) {
                allMaterials = new ArrayList<>(materials);
                updateChips();
                filterMaterials(chipGroup.getCheckedChipId());
            }
        });

        return view;
    }

    private void updateChips() {
        // Keep "All" chip, remove others
        int childCount = chipGroup.getChildCount();
        for (int i = childCount - 1; i >= 0; i--) {
            View child = chipGroup.getChildAt(i);
            if (child.getId() != R.id.chip_all_materials) {
                chipGroup.removeView(child);
            }
        }

        List<String> courses = new ArrayList<>();
        for (StudyMaterial m : allMaterials) {
            if (!courses.contains(m.courseName)) {
                courses.add(m.courseName);
                Chip chip = new Chip(getContext());
                chip.setText(m.courseName);
                chip.setCheckable(true);
                chip.setClickable(true);
                chip.setTag(m.courseName);
                chipGroup.addView(chip);
            }
        }
    }

    private void filterMaterials(int checkedId) {
        if (checkedId == R.id.chip_all_materials || checkedId == View.NO_ID) {
            updateList(allMaterials);
            return;
        }

        Chip chip = chipGroup.findViewById(checkedId);
        if (chip == null) return;
        
        String course = (String) chip.getTag();
        if (course == null) {
            updateList(allMaterials);
            return;
        }

        List<StudyMaterial> filtered = new ArrayList<>();
        for (StudyMaterial m : allMaterials) {
            if (m.courseName.equals(course)) {
                filtered.add(m);
            }
        }
        updateList(filtered);
    }

    private void updateList(List<StudyMaterial> list) {
        if (adapter == null) {
            adapter = new MaterialAdapter(getContext(), list);
            recyclerView.setAdapter(adapter);
        } else {
            // Update existing adapter instead of recreating it
            adapter.updateData(list);
        }
    }
}
