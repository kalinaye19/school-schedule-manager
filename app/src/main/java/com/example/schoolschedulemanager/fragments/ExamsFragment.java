package com.example.schoolschedulemanager.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolschedulemanager.AddExamActivity;
import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.adapter.ExamAdapter;
import com.example.schoolschedulemanager.database.entity.Exam;
import com.example.schoolschedulemanager.viewmodel.ExamViewModel;
import com.google.android.material.snackbar.Snackbar;

public class ExamsFragment extends Fragment implements ExamAdapter.OnExamClickListener {

    private ExamViewModel viewModel;
    private RecyclerView recyclerView;
    private ExamAdapter adapter;
    private View parentView;
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        parentView = inflater.inflate(R.layout.fragment_exams, container, false);

        android.content.SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(requireContext());
        currentUsername = prefs.getString("username", "Kali");

        recyclerView = parentView.findViewById(R.id.rv_exams);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new ExamAdapter(null);
        adapter.setOnExamClickListener(this);
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ExamViewModel.class);

        viewModel.getAllExamsLive(currentUsername).observe(getViewLifecycleOwner(), exams -> {
            if (exams != null) {
                adapter.updateData(exams);
            }
        });

        return parentView;
    }

    @Override
    public void onEditClick(Exam exam) {
        Intent intent = new Intent(getContext(), AddExamActivity.class);
        intent.putExtra("exam_id", exam.id);
        intent.putExtra("exam_subject", exam.subject);
        intent.putExtra("exam_date", exam.examDate);
        intent.putExtra("is_edit", true);
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Exam exam) {
        // Store exam data for potential undo
        final Exam deletedExam = new Exam(exam.subject, exam.examDate);
        deletedExam.id = exam.id;
        deletedExam.username = currentUsername;

        // Get the position before deletion
        final int position = adapter.getExamPosition(exam.id);

        // Delete the exam
        viewModel.delete(exam);

        // Show Snackbar with Undo option
        Snackbar snackbar = Snackbar.make(parentView,
                exam.subject + " deleted",
                Snackbar.LENGTH_LONG);

        snackbar.setAction("UNDO", v -> {
            // Restore the exam
            viewModel.insert(deletedExam);
            Toast.makeText(getContext(), "Exam restored", Toast.LENGTH_SHORT).show();
        });

        snackbar.setActionTextColor(getResources().getColor(android.R.color.holo_orange_dark));
        snackbar.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.getAllExamsLive(currentUsername).observe(getViewLifecycleOwner(), exams -> {
                if (exams != null) {
                    adapter.updateData(exams);
                }
            });
        }
    }
}
