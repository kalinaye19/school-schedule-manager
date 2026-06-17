package com.example.schoolschedulemanager.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.schoolschedulemanager.R;
import com.example.schoolschedulemanager.adapter.NotificationAdapter;
import com.example.schoolschedulemanager.database.entity.NotificationItem;
import com.example.schoolschedulemanager.viewmodel.NotificationViewModel;
import com.google.android.material.snackbar.Snackbar;

public class NotificationHistoryFragment extends Fragment {

    private NotificationViewModel viewModel;
    private NotificationAdapter adapter;
    private String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notification_history, container, false);

        android.content.SharedPreferences prefs = com.example.schoolschedulemanager.utils.SecurityUtils.getEncryptedPrefs(requireContext());
        currentUsername = prefs.getString("username", "Kali");

        RecyclerView rv = view.findViewById(R.id.rv_notifications);
        View emptyStateView = view.findViewById(R.id.ll_empty_state);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NotificationAdapter();
        rv.setAdapter(adapter);

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                NotificationItem itemToDelete = adapter.getNotificationAt(position);
                if (itemToDelete != null) {
                    viewModel.delete(itemToDelete);
                    Snackbar.make(view, "Notification deleted", Snackbar.LENGTH_LONG)
                            .setAction("UNDO", v -> viewModel.insert(itemToDelete))
                            .show();
                }
            }
        }).attachToRecyclerView(rv);

        viewModel = new ViewModelProvider(this).get(NotificationViewModel.class);
        viewModel.getAllNotificationsLive(currentUsername).observe(getViewLifecycleOwner(), notifications -> {
            if (notifications != null) {
                adapter.updateData(notifications);
                boolean isEmpty = notifications.isEmpty();
                rv.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
                emptyStateView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            }
        });

        view.findViewById(R.id.iv_back_notif).setOnClickListener(v -> getParentFragmentManager().popBackStack());
        view.findViewById(R.id.tv_clear_all).setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.clear_all_title)
                    .setMessage(R.string.clear_all_message)
                    .setPositiveButton(R.string.clear, (dialog, which) -> viewModel.clearAll(currentUsername))
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });

        return view;
    }
}
