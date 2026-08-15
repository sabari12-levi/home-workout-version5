package com.example.homeworkouttrainer.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity: one row = one completed workout session.
 * Supports three kinds of exercises: rep-based (sets/reps), duration-based
 * (best hold time, e.g. Plank), and distance-based (steps + km, e.g. Walking).
 */
@Entity(tableName = "workout_sessions")
public class WorkoutSession {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "exercise_name")
    private String exerciseName;

    @ColumnInfo(name = "category")
    private String category;

    @ColumnInfo(name = "exercise_type")
    private String exerciseType; // "REPS", "DURATION", or "DISTANCE"

    @ColumnInfo(name = "date_millis")
    private long dateMillis;

    @ColumnInfo(name = "duration_seconds")
    private long durationSeconds;

    @ColumnInfo(name = "total_sets")
    private int totalSets; // REPS type only

    @ColumnInfo(name = "total_reps")
    private int totalReps; // REPS type only

    @ColumnInfo(name = "metric_value")
    private double metricValue; // DURATION: best hold seconds. DISTANCE: km covered.

    @ColumnInfo(name = "step_count")
    private int stepCount; // DISTANCE type only — raw steps counted during the walk

    @ColumnInfo(name = "calories_burned")
    private double caloriesBurned;

    @ColumnInfo(name = "rating_label")
    private String ratingLabel;

    public WorkoutSession(String exerciseName, String category, String exerciseType, long dateMillis,
                           long durationSeconds, int totalSets, int totalReps, double metricValue,
                           int stepCount, double caloriesBurned, String ratingLabel) {
        this.exerciseName = exerciseName;
        this.category = category;
        this.exerciseType = exerciseType;
        this.dateMillis = dateMillis;
        this.durationSeconds = durationSeconds;
        this.totalSets = totalSets;
        this.totalReps = totalReps;
        this.metricValue = metricValue;
        this.stepCount = stepCount;
        this.caloriesBurned = caloriesBurned;
        this.ratingLabel = ratingLabel;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getExerciseType() { return exerciseType; }
    public void setExerciseType(String exerciseType) { this.exerciseType = exerciseType; }

    public long getDateMillis() { return dateMillis; }
    public void setDateMillis(long dateMillis) { this.dateMillis = dateMillis; }

    public long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(long durationSeconds) { this.durationSeconds = durationSeconds; }

    public int getTotalSets() { return totalSets; }
    public void setTotalSets(int totalSets) { this.totalSets = totalSets; }

    public int getTotalReps() { return totalReps; }
    public void setTotalReps(int totalReps) { this.totalReps = totalReps; }

    public double getMetricValue() { return metricValue; }
    public void setMetricValue(double metricValue) { this.metricValue = metricValue; }

    public int getStepCount() { return stepCount; }
    public void setStepCount(int stepCount) { this.stepCount = stepCount; }

    public double getCaloriesBurned() { return caloriesBurned; }
    public void setCaloriesBurned(double caloriesBurned) { this.caloriesBurned = caloriesBurned; }

    public String getRatingLabel() { return ratingLabel; }
    public void setRatingLabel(String ratingLabel) { this.ratingLabel = ratingLabel; }
}
