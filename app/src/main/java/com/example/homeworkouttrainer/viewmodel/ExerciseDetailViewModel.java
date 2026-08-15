package com.example.homeworkouttrainer.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.homeworkouttrainer.data.repository.WorkoutRepository;

/**
 * Backs the Exercise Detail screen's "Personal Best" display — the best
 * result logged so far for this specific exercise.
 */
public class ExerciseDetailViewModel extends AndroidViewModel {

    private final WorkoutRepository repository;

    public ExerciseDetailViewModel(@NonNull Application application) {
        super(application);
        repository = new WorkoutRepository(application);
    }

    public LiveData<Integer> getPersonalBestReps(String exerciseName) {
        return repository.getPersonalBestRepsForExercise(exerciseName);
    }

    public LiveData<Double> getPersonalBestMetric(String exerciseName) {
        return repository.getPersonalBestMetricForExercise(exerciseName);
    }
}
