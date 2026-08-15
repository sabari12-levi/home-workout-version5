package com.example.homeworkouttrainer.utils;

/**
 * Converts a workout streak length into a badge tier:
 * 50+ days = Silver, 100+ days = Gold, 200+ days = Elite.
 * Below 50 days, no badge is earned yet.
 */
public class BadgeCalculator {

    // Returns null if no badge has been earned yet.
    public static String getStreakBadge(int streakDays) {
        if (streakDays >= 200) return "Elite";
        if (streakDays >= 100) return "Gold";
        if (streakDays >= 50) return "Silver";
        return null;
    }
}
