package com.example.reminderapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reminderapp.R;
import com.example.reminderapp.model.Reminder;

import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    private List<Reminder> reminders;
    private OnReminderClickListener listener;

    public interface OnReminderClickListener {
        void onDeleteClick(Reminder reminder);
        void onStatusChange(Reminder reminder, boolean isCompleted);
    }

    public ReminderAdapter(List<Reminder> reminders, OnReminderClickListener listener) {
        this.reminders = reminders;
        this.listener = listener;
    }

    public void setReminders(List<Reminder> reminders) {
        this.reminders = reminders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reminder, parent, false);
        return new ReminderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
        Reminder reminder = reminders.get(position);
        holder.tvTitle.setText(reminder.getTitle());
        String details = reminder.getTime() + " | " + reminder.getDate() + " | " + reminder.getCategory().toUpperCase() + " | " + reminder.getPriority();
        holder.tvDetails.setText(details);
        holder.cbDone.setChecked(reminder.isCompleted());

        // Priority color indicator
        int priorityColor;
        switch (reminder.getPriority()) {
            case "HIGH": priorityColor = holder.itemView.getContext().getColor(R.color.neon_magenta); break;
            case "MED": priorityColor = holder.itemView.getContext().getColor(R.color.neon_yellow); break;
            default: priorityColor = holder.itemView.getContext().getColor(R.color.neon_green); break;
        }
        holder.priorityIndicator.setBackgroundColor(priorityColor);

        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(reminder));
        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                listener.onStatusChange(reminder, isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reminders.size();
    }

    static class ReminderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetails;
        CheckBox cbDone;
        ImageButton btnDelete;
        View priorityIndicator;

        public ReminderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            cbDone = itemView.findViewById(R.id.cbDone);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            priorityIndicator = itemView.findViewById(R.id.priorityIndicator);
        }
    }
}
