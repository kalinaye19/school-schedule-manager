package com.example.schoolschedulemanager.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.schoolschedulemanager.R;
import java.util.ArrayList;
import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.SearchViewHolder> {

    private List<SearchItem> results = new ArrayList<>();

    public static class SearchItem {
        public String title;
        public String subTitle;
        public String type; // "Schedule" or "Assignment"

        public SearchItem(String title, String subTitle, String type) {
            this.title = title;
            this.subTitle = subTitle;
            this.type = type;
        }
    }

    public void updateData(List<SearchItem> newData) {
        this.results = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SearchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new SearchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchViewHolder holder, int position) {
        SearchItem item = results.get(position);
        holder.tvTitle.setText(item.title);
        holder.tvSubTitle.setText(item.subTitle);
        holder.tvType.setText(item.type);
        
        switch (item.type) {
            case "Schedule":
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_today);
                break;
            case "Assignment":
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_edit);
                break;
            case "Exam":
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_my_calendar);
                break;
            case "Material":
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_save);
                break;
            default:
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_search);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    static class SearchViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubTitle, tvType;
        ImageView ivIcon;

        public SearchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_notif_title);
            tvSubTitle = itemView.findViewById(R.id.tv_notif_message);
            tvType = itemView.findViewById(R.id.tv_notif_time);
            ivIcon = itemView.findViewById(R.id.iv_notif_icon);
        }
    }
}
