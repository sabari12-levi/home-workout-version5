package com.example.homeworkouttrainer.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.homeworkouttrainer.data.entity.WorkoutSession;

import java.util.List;

/**
 * Data Access Object for the workout_sessions table.
 */
@Dao
public interface WorkoutSessionDao {

    @Insert
    void insert(WorkoutSession session);

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    void deleteById(int sessionId);

    @Query("DELETE FROM workout_sessions")
    void deleteAll();

    @Query("SELECT * FROM workout_sessions ORDER BY date_millis DESC")
    LiveData<List<WorkoutSession>> getAllSessions();

    @Query("SELECT * FROM workout_sessions WHERE date_millis BETWEEN :startMillis AND :endMillis ORDER BY date_millis DESC")
    LiveData<List<WorkoutSession>> getSessionsBetween(long startMillis, long endMillis);

    @Query("SELECT COUNT(*) FROM workout_sessions")
    LiveData<Integer> getTotalWorkoutCount();

    @Query("SELECT COALESCE(SUM(total_sets), 0) FROM workout_sessions")
    LiveData<Integer> getTotalSets();

    @Query("SELECT COALESCE(SUM(total_reps), 0) FROM workout_sessions")
    LiveData<Integer> getTotalReps();

    @Query("SELECT COALESCE(SUM(calories_burned), 0) FROM workout_sessions")
    LiveData<Double> getTotalCaloriesBurned();

    // Highest single-session rep count ever logged for a specific rep-based exercise.
    @Query("SELECT COALESCE(MAX(total_reps), 0) FROM workout_sessions WHERE exercise_name = :exerciseName AND exercise_type = 'REPS'")
    LiveData<Integer> getPersonalBestRepsForExercise(String exerciseName);

    // Highest single-session metric value (hold seconds or distance km) for a specific exercise.
    @Query("SELECT COALESCE(MAX(metric_value), 0) FROM workout_sessions WHERE exercise_name = :exerciseName AND exercise_type != 'REPS'")
    LiveData<Double> getPersonalBestMetricForExercise(String exerciseName);
}
