package com.example.homeworkouttrainer.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the user's weekly workout plan — one free-text label per day of
 * the week (e.g. "Leg Day", "Rest Day").
 */
public class WeeklyPlanPreferences {

    private static final String PREFS_NAME = "home_workout_trainer_weekly_plan";

    public static final String[] DAYS = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };

    private final SharedPreferences prefs;

    public WeeklyPlanPreferences(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getPlanForDay(String day) {
        return prefs.getString(day, "");
    }

    public void setPlanForDay(String day, String planText) {
        prefs.edit().putString(day, planText).apply();
    }
}
