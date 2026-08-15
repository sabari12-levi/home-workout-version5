package com.example.homeworkouttrainer.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.homeworkouttrainer.data.entity.WorkoutSession;
import com.example.homeworkouttrainer.data.repository.WorkoutRepository;

/**
 * Saves a completed workout session into Room.
 */
public class WorkoutResultViewModel extends AndroidViewModel {

    private final WorkoutRepository repository;

    public WorkoutResultViewModel(@NonNull Application application) {
        super(application);
        repository = new WorkoutRepository(application);
    }

    public void saveSession(String exerciseName, String category, String exerciseType, long dateMillis,
                             long durationSeconds, int totalSets, int totalReps, double metricValue,
                             int stepCount, double caloriesBurned, String ratingLabel) {
        WorkoutSession session = new WorkoutSession(
                exerciseName, category, exerciseType, dateMillis, durationSeconds,
                totalSets, totalReps, metricValue, stepCount, caloriesBurned, ratingLabel);
        repository.insert(session);
    }
}
