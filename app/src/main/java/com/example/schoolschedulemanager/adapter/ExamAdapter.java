package com.example.schoolschedulemanager.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.database.entity.Exam;
import java.util.ArrayList;
import java.util.List;

public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ExamViewHolder> {
    private List<Exam> exams;
    private OnExamClickListener listener;

    public interface OnExamClickListener {
        void onEditClick(Exam exam);
        void onDeleteClick(Exam exam);
    }

    public ExamAdapter(List<Exam> exams) {
        this.exams = exams != null ? exams : new ArrayList<>();
    }

    public void setOnExamClickListener(OnExamClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exam, parent, false);
        return new ExamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamViewHolder holder, int position) {
        Exam exam = exams.get(position);
        holder.tvSubject.setText(exam.subject);
        holder.tvDate.setText(exam.examDate);

        holder.ivEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(exam);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(exam);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return exams.size();
    }

    public void updateData(List<Exam> newExams) {
        this.exams = newExams != null ? newExams : new ArrayList<>();
        notifyDataSetChanged();
    }

    // Helper method to get position of exam by ID
    public int getExamPosition(int examId) {
        for (int i = 0; i < exams.size(); i++) {
            if (exams.get(i).id == examId) {
                return i;
            }
        }
        return -1;
    }

    static class ExamViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvDate;
        ImageView ivEdit;

        ExamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tv_exam_subject);
            tvDate = itemView.findViewById(R.id.tv_exam_date);
            ivEdit = itemView.findViewById(R.id.iv_edit_exam);
        }
    }
}
