package com.example.homeworkouttrainer.ui.history;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.homeworkouttrainer.R;
import com.example.homeworkouttrainer.data.entity.WorkoutSession;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * Binds WorkoutSession rows for the Workout History screen, with a delete
 * button on each entry.
 */
public class DeletableHistoryAdapter extends RecyclerView.Adapter<DeletableHistoryAdapter.ViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(WorkoutSession session);
    }

    private List<WorkoutSession> sessions;
    private final OnDeleteClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());

    public DeletableHistoryAdapter(List<WorkoutSession> sessions, OnDeleteClickListener listener) {
        this.sessions = sessions;
        this.listener = listener;
    }

    public void submitList(List<WorkoutSession> newSessions) {
        this.sessions = newSessions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history_deletable, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WorkoutSession session = sessions.get(position);

        holder.textName.setText(session.getExerciseName());

        long minutes = session.getDurationSeconds() / 60;
        long seconds = session.getDurationSeconds() % 60;
        String duration = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        String date = dateFormat.format(session.getDateMillis());

        String meta;
        String type = session.getExerciseType();
        if ("DURATION".equals(type)) {
            int bestHold = (int) session.getMetricValue();
            meta = date + " \u2022 Best hold " + String.format(Locale.getDefault(), "%02d:%02d", bestHold / 60, bestHold % 60)
                    + " \u2022 " + duration;
        } else if ("DISTANCE".equals(type)) {
            meta = date + " \u2022 " + session.getStepCount() + " steps \u2022 "
                    + String.format(Locale.getDefault(), "%.2f km", session.getMetricValue())
                    + " \u2022 " + duration;
        } else {
            meta = date + " \u2022 " + session.getTotalSets() + " sets \u2022 "
                    + session.getTotalReps() + " reps \u2022 " + duration;
        }
        holder.textMeta.setText(meta);
        holder.textRating.setText(session.getRatingLabel());

        int color;
        switch (session.getRatingLabel()) {
            case "Good": color = Color.parseColor("#2E8BFF"); break;
            case "Great": color = Color.parseColor("#3DDC84"); break;
            case "Excellent": color = Color.parseColor("#FFC542"); break;
            case "Beast Mode": color = Color.parseColor("#FF5C5C"); break;
            default: color = Color.parseColor("#9AA5B1");
        }
        GradientDrawable background = (GradientDrawable) holder.textRating.getBackground().mutate();
        background.setColor(color);

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(session);
        });
    }

    @Override
    public int getItemCount() {
        return sessions == null ? 0 : sessions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textName;
        final TextView textMeta;
        final TextView textRating;
        final ImageButton buttonDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textHistoryName);
            textMeta = itemView.findViewById(R.id.textHistoryMeta);
            textRating = itemView.findViewById(R.id.textHistoryRating);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
