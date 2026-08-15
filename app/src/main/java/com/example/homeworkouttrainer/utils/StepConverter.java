package com.example.homeworkouttrainer.utils;

/**
 * Converts step counts into walking distance, using an average adult
 * stride length. Not personalized to the user's height — a reasonable
 * general-purpose estimate.
 */
public class StepConverter {

    // Average adult stride length in meters (~30 inches).
    private static final double STRIDE_METERS = 0.762;

    public static double stepsToMeters(int steps) {
        return steps * STRIDE_METERS;
    }

    public static double stepsToKilometers(int steps) {
        return stepsToMeters(steps) / 1000.0;
    }
}
