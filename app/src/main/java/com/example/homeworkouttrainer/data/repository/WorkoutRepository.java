package com.example.homeworkouttrainer.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.homeworkouttrainer.data.dao.WorkoutSessionDao;
import com.example.homeworkouttrainer.data.db.AppDatabase;
import com.example.homeworkouttrainer.data.entity.WorkoutSession;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository layer (MVVM): ViewModels never talk to the DAO directly.
 * Writes run on a background thread since Room forbids main-thread access.
 */
public class WorkoutRepository {

    private final WorkoutSessionDao workoutSessionDao;
    private final LiveData<List<WorkoutSession>> allSessions;
    private final ExecutorService executorService;

    public WorkoutRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        workoutSessionDao = db.workoutSessionDao();
        allSessions = workoutSessionDao.getAllSessions();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<WorkoutSession>> getAllSessions() {
        return allSessions;
    }

    public LiveData<List<WorkoutSession>> getSessionsBetween(long startMillis, long endMillis) {
        return workoutSessionDao.getSessionsBetween(startMillis, endMillis);
    }

    public LiveData<Integer> getTotalWorkoutCount() {
        return workoutSessionDao.getTotalWorkoutCount();
    }

    public LiveData<Integer> getTotalSets() {
        return workoutSessionDao.getTotalSets();
    }

    public LiveData<Integer> getTotalReps() {
        return workoutSessionDao.getTotalReps();
    }

    public LiveData<Double> getTotalCaloriesBurned() {
        return workoutSessionDao.getTotalCaloriesBurned();
    }

    public LiveData<Integer> getPersonalBestRepsForExercise(String exerciseName) {
        return workoutSessionDao.getPersonalBestRepsForExercise(exerciseName);
    }

    public LiveData<Double> getPersonalBestMetricForExercise(String exerciseName) {
        return workoutSessionDao.getPersonalBestMetricForExercise(exerciseName);
    }

    public void insert(WorkoutSession session) {
        executorService.execute(() -> workoutSessionDao.insert(session));
    }

    public void deleteById(int sessionId) {
        executorService.execute(() -> workoutSessionDao.deleteById(sessionId));
    }

    public void deleteAll() {
        executorService.execute(() -> workoutSessionDao.deleteAll());
    }
}
