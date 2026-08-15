package com.example.homeworkouttrainer.utils;

/**
 * Converts a workout's performance into a rating tier and an estimated
 * calorie burn. Three separate scales are used depending on exercise type.
 */
public class RatingCalculator {

    // ---------- REPS-based exercises ----------
    public static String getRepsRatingLabel(int totalReps) {
        if (totalReps <= 15) return "Beginner";
        if (totalReps <= 30) return "Good";
        if (totalReps <= 45) return "Great";
        if (totalReps <= 60) return "Excellent";
        return "Beast Mode";
    }

    public static double estimateRepsCalories(int totalReps, long durationSeconds) {
        double repsComponent = totalReps * 0.3;
        double timeComponent = (durationSeconds / 60.0) * 4.0;
        return round1(repsComponent + timeComponent);
    }

    // ---------- DURATION-based exercises (Plank) ----------
    public static String getPlankRatingLabel(int bestHoldSeconds) {
        if (bestHoldSeconds < 30) return "Beginner";
        if (bestHoldSeconds < 60) return "Good";
        if (bestHoldSeconds < 120) return "Great";
        if (bestHoldSeconds < 240) return "Excellent";
        return "Beast Mode";
    }

    public static double estimatePlankCalories(int bestHoldSeconds) {
        double minutes = bestHoldSeconds / 60.0;
        return round1(minutes * 5.0);
    }

    // ---------- DISTANCE-based exercises (Walking, tracked via steps) ----------
    public static String getWalkingRatingLabel(double distanceKm) {
        if (distanceKm < 1) return "Beginner";
        if (distanceKm < 3) return "Good";
        if (distanceKm < 5) return "Great";
        if (distanceKm < 8) return "Excellent";
        return "Beast Mode";
    }

    // Roughly 60 kcal burned per kilometer walked for an average adult.
    public static double estimateWalkingCalories(double distanceKm) {
        return round1(distanceKm * 60.0);
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
