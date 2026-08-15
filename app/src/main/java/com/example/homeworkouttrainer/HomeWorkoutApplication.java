package com.example.homeworkouttrainer;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.homeworkouttrainer.utils.NotificationHelper;
import com.example.homeworkouttrainer.utils.SettingsPreferences;

/**
 * Custom Application class. Restores the user's saved Dark Mode preference
 * and creates the notification channel as soon as the app process starts.
 */
public class HomeWorkoutApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        SettingsPreferences preferences = new SettingsPreferences(this);
        AppCompatDelegate.setDefaultNightMode(preferences.isDarkModeEnabled()
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);

        NotificationHelper.createNotificationChannel(this);
    }
}
