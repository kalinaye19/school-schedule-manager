package com.example.schoolschedulemanager.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.schoolschedulemanager.AddAssignmentActivity;
import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.database.entity.Assignment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder> {

    private final Context context;
    private List<Assignment> assignmentList;
    private Map<String, String> courseColors;
    private OnStatusChangeListener statusChangeListener;

    public interface OnStatusChangeListener {
        void onStatusChanged(Assignment assignment, boolean isChecked);
    }

    public void setOnStatusChangeListener(OnStatusChangeListener listener) {
        this.statusChangeListener = listener;
    }

    public AssignmentAdapter(Context context, List<Assignment> assignmentList, Map<String, String> courseColors) {
        this.context = context;
        this.assignmentList = new ArrayList<>(assignmentList);
        this.courseColors = new HashMap<>(courseColors);
    }

    public Assignment getItemAt(int position) {
        if (position >= 0 && position < assignmentList.size()) {
            return assignmentList.get(position);
        }
        return null;
    }

    public void updateData(List<Assignment> newData) {
        if (newData == null) return;
        this.assignmentList = new ArrayList<>(newData);
        notifyDataSetChanged();
    }

    public void updateColors(Map<String, String> newColors) {
        if (newColors == null) return;
        this.courseColors = new HashMap<>(newColors);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assignment, parent, false);
        return new AssignmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignmentViewHolder holder, int position) {
        Assignment currentItem = assignmentList.get(position);

        holder.tvTitle.setText(currentItem.title);
        holder.tvCourse.setText(currentItem.courseName);
        holder.tvDueDate.setText("Due: " + currentItem.dueDate);

        // Apply strikethrough if completed
        if (currentItem.isCompleted) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(0.6f);
            holder.tvCourse.setAlpha(0.6f);
            holder.tvDueDate.setAlpha(0.6f);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTitle.setAlpha(1f);
            holder.tvCourse.setAlpha(1f);
            holder.tvDueDate.setAlpha(1f);
        }

        // Set checkbox state without triggering listener
        holder.cbCompleted.setOnCheckedChangeListener(null);
        holder.cbCompleted.setChecked(currentItem.isCompleted);

        // Set checkbox listener
        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (statusChangeListener != null) {
                statusChangeListener.onStatusChanged(currentItem, isChecked);
            }
        });

        if (courseColors.containsKey(currentItem.courseName)) {
            try {
                holder.tvCourse.setTextColor(Color.parseColor(courseColors.get(currentItem.courseName)));
            } catch (Exception e) {
                holder.tvCourse.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_purple));
            }
        }

        int color;
        String label;
        if (currentItem.isCompleted) {
            label = "COMPLETED";
            color = ContextCompat.getColor(holder.itemView.getContext(), R.color.status_low_green);
        } else if (currentItem.priority != null && !currentItem.priority.isEmpty()) {
            switch (currentItem.priority.toLowerCase().trim()) {
                case "high": label = "URGENT"; color = ContextCompat.getColor(holder.itemView.getContext(), R.color.status_high_red); break;
                case "medium": label = "NORMAL"; color = ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_purple); break;
                case "low": label = "LOW"; color = ContextCompat.getColor(holder.itemView.getContext(), R.color.text_grey); break;
                default: label = currentItem.priority.toUpperCase(); color = Color.GRAY; break;
            }
        } else {
            label = "PENDING";
            color = ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_purple);
        }

        holder.tvPriority.setText(label);
        holder.tvPriority.setBackgroundTintList(ColorStateList.valueOf(color));
        holder.ivIcon.setImageTintList(ColorStateList.valueOf(color));

        // Long press to edit
        holder.itemView.setOnLongClickListener(v -> {
            if (context != null) {
                Intent intent = new Intent(context, AddAssignmentActivity.class);
                intent.putExtra("ASSIGNMENT_ID", currentItem.id);
                context.startActivity(intent);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    static class AssignmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCourse, tvDueDate, tvPriority;
        ImageView ivIcon;
        CheckBox cbCompleted;

        public AssignmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_assignment_title);
            tvCourse = itemView.findViewById(R.id.tv_assignment_course);
            tvDueDate = itemView.findViewById(R.id.tv_assignment_due_date);
            tvPriority = itemView.findViewById(R.id.tv_assignment_priority);
            ivIcon = itemView.findViewById(R.id.iv_assignment_icon);
            cbCompleted = itemView.findViewById(R.id.cb_assignment_completed);
        }
    }
}
