package com.example.homeworkouttrainer.data.entity;

/**
 * How an exercise is measured and tracked during a workout:
 * - REPS: standard sets x reps (Push-up, Squat, Dumbbell Curl, etc.)
 * - DURATION: a held position, tracked by how long it's held (Plank).
 * - DISTANCE: tracked automatically via step count (Walking).
 */
public enum ExerciseType {
    REPS,
    DURATION,
    DISTANCE
}
