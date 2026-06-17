package com.example.schoolschedulemanager.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.schoolschedulemanager.AddScheduleActivity;
import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private final Context context;
    private final List<ClassSchedule> scheduleList;

    public ScheduleAdapter(Context context, List<ClassSchedule> scheduleList) {
        this.context = context;
        this.scheduleList = scheduleList;
    }

    public ClassSchedule getItemAt(int position) {
        return scheduleList.get(position);
    }

    public void updateData(List<ClassSchedule> newData) {
        if (newData != null) {
            scheduleList.clear();
            scheduleList.addAll(newData);
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_schedule, parent, false);
        return new ScheduleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        ClassSchedule currentSchedule = scheduleList.get(position);
        holder.tvCourseName.setText(currentSchedule.getCourseName());
        holder.tvDayTime.setText(currentSchedule.getDayOfWeek() + " • " + currentSchedule.getStartTime());
        holder.tvLocation.setText(currentSchedule.getClassroomLocation());

        if (currentSchedule.getColorHex() != null && !currentSchedule.getColorHex().isEmpty()) {
            try {
                int color = Color.parseColor(currentSchedule.getColorHex());
                holder.llIconContainer.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
                holder.ivIcon.setImageTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
            } catch (Exception e) {
                // Default color if parsing fails
            }
        }

        // EDIT FLOW: Long Press to Edit
        holder.itemView.setOnLongClickListener(v -> {
            Intent intent = new Intent(context, AddScheduleActivity.class);
            intent.putExtra("SCHEDULE_ID", currentSchedule.getId());
            context.startActivity(intent);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return scheduleList.size();
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseName, tvDayTime, tvLocation;
        LinearLayout llIconContainer;
        ImageView ivIcon;

        public ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseName = itemView.findViewById(R.id.tv_item_course_name);
            tvDayTime = itemView.findViewById(R.id.tv_item_day_time);
            tvLocation = itemView.findViewById(R.id.tv_item_location);
            llIconContainer = itemView.findViewById(R.id.ll_icon_container);
            ivIcon = itemView.findViewById(R.id.iv_schedule_icon);
        }
    }
}
