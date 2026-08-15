package com.example.homeworkouttrainer.ui.exercise;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.homeworkouttrainer.R;
import com.example.homeworkouttrainer.data.entity.Exercise;
import com.example.homeworkouttrainer.data.entity.ExerciseType;

import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    public interface OnExerciseClickListener {
        void onExerciseClick(Exercise exercise);
    }

    private final List<Exercise> exercises;
    private final OnExerciseClickListener listener;

    public ExerciseAdapter(List<Exercise> exercises, OnExerciseClickListener listener) {
        this.exercises = exercises;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exercise, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        Exercise exercise = exercises.get(position);
        holder.bind(exercise, listener);
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        private final android.widget.TextView textName;
        private final android.widget.TextView textMeta;
        private final android.widget.TextView textDifficulty;

        ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textExerciseName);
            textMeta = itemView.findViewById(R.id.textExerciseMeta);
            textDifficulty = itemView.findViewById(R.id.textDifficulty);
        }

        void bind(Exercise exercise, OnExerciseClickListener listener) {
            textName.setText(exercise.getName());

            String meta;
            if (exercise.getType() == ExerciseType.DURATION) {
                meta = "Hold for time";
            } else if (exercise.getType() == ExerciseType.DISTANCE) {
                meta = "Tracked by steps";
            } else {
                meta = exercise.getRecommendedSets() + " sets x " + exercise.getRecommendedReps() + " reps";
            }
            textMeta.setText(meta);
            textDifficulty.setText(exercise.getDifficulty());

            int color;
            switch (exercise.getDifficulty()) {
                case "Advanced":
                    color = Color.parseColor("#FF5C5C");
                    break;
                case "Intermediate":
                    color = Color.parseColor("#FFC542");
                    break;
                default:
                    color = Color.parseColor("#3DDC84");
            }
            GradientDrawable background = (GradientDrawable) textDifficulty.getBackground().mutate();
            background.setColor(color);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onExerciseClick(exercise);
            });
        }
    }
}
