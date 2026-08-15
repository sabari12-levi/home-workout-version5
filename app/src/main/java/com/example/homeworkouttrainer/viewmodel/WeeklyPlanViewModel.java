package com.example.homeworkouttrainer.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.homeworkouttrainer.utils.WeeklyPlanPreferences;

/**
 * Backs the Weekly Plan screen. A thin wrapper around WeeklyPlanPreferences.
 */
public class WeeklyPlanViewModel extends AndroidViewModel {

    private final WeeklyPlanPreferences preferences;

    public WeeklyPlanViewModel(@NonNull Application application) {
        super(application);
        preferences = new WeeklyPlanPreferences(application);
    }

    public String getPlanForDay(String day) {
        return preferences.getPlanForDay(day);
    }

    public void setPlanForDay(String day, String planText) {
        preferences.setPlanForDay(day, planText);
    }
}
