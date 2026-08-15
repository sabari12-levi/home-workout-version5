package com.example.homeworkouttrainer.ui.progress;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.homeworkouttrainer.R;
import com.example.homeworkouttrainer.data.entity.WorkoutSession;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * Binds a list of past WorkoutSession rows into the Progress screen's history list.
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<WorkoutSession> sessions;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d", Locale.getDefault());

    public HistoryAdapter(List<WorkoutSession> sessions) {
        this.sessions = sessions;
    }

    public void submitList(List<WorkoutSession> newSessions) {
        this.sessions = newSessions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        WorkoutSession session = sessions.get(position);

        holder.textName.setText(session.getExerciseName());
        String date = dateFormat.format(session.getDateMillis());

        String meta;
        String type = session.getExerciseType();
        if ("DURATION".equals(type)) {
            int bestHold = (int) session.getMetricValue();
            meta = date + " \u2022 Best hold " + String.format(Locale.getDefault(), "%02d:%02d", bestHold / 60, bestHold % 60);
        } else if ("DISTANCE".equals(type)) {
            meta = date + " \u2022 " + session.getStepCount() + " steps \u2022 "
                    + String.format(Locale.getDefault(), "%.2f km", session.getMetricValue());
        } else {
            meta = date + " \u2022 " + session.getTotalSets() + " sets \u2022 " + session.getTotalReps() + " reps";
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
    }

    @Override
    public int getItemCount() {
        return sessions == null ? 0 : sessions.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        final TextView textName;
        final TextView textMeta;
        final TextView textRating;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textHistoryName);
            textMeta = itemView.findViewById(R.id.textHistoryMeta);
            textRating = itemView.findViewById(R.id.textHistoryRating);
        }
    }
}
