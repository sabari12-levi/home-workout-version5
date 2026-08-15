package com.example.homeworkouttrainer.ui.settings;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import com.example.homeworkouttrainer.BuildConfig;
import com.example.homeworkouttrainer.R;
import com.example.homeworkouttrainer.databinding.ActivitySettingsBinding;
import com.example.homeworkouttrainer.utils.SettingsPreferences;

/**
 * Lets the user toggle Dark Mode, Notifications, and Sound, and view
 * About / Privacy Policy / Version information.
 */
public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private SettingsPreferences preferences;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    preferences.setNotificationsEnabled(true);
                } else {
                    preferences.setNotificationsEnabled(false);
                    binding.switchNotifications.setChecked(false);
                    Toast.makeText(this, "Notification permission is required to enable this", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferences = new SettingsPreferences(this);
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        binding.switchDarkMode.setChecked(preferences.isDarkModeEnabled());
        binding.switchNotifications.setChecked(preferences.isNotificationsEnabled());
        binding.switchSound.setChecked(preferences.isSoundEnabled());

        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.setDarkModeEnabled(isChecked);
            AppCompatDelegate.setDefaultNightMode(isChecked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
        });

        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && needsNotificationPermission()) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                preferences.setNotificationsEnabled(isChecked);
            }
        });

        binding.switchSound.setOnCheckedChangeListener((buttonView, isChecked) ->
                preferences.setSoundEnabled(isChecked));

        binding.rowAbout.setOnClickListener(v -> showAboutDialog());
        binding.rowPrivacyPolicy.setOnClickListener(v -> showPrivacyPolicyDialog());

        binding.textVersion.setText(BuildConfig.VERSION_NAME);
    }

    private boolean needsNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false;
        return ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED;
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.about))
                .setMessage("Home Workout Trainer v1.0\n\n"
                        + "Train Anytime, Anywhere.\n\n"
                        + "A simple, offline workout companion for bodyweight and "
                        + "dumbbell exercises, with built-in progress tracking.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPrivacyPolicyDialog() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.privacy_policy))
                .setMessage("Home Workout Trainer stores all of your workout data "
                        + "locally on your device using a private database. "
                        + "No workout data, personal information, or usage analytics "
                        + "are collected or sent to any server.")
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
