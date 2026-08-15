package com.example.homeworkouttrainer.ui.progress;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.homeworkouttrainer.databinding.ActivityProgressBinding;
import com.example.homeworkouttrainer.viewmodel.ProgressViewModel;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Shows all-time totals, weekly stats, current vs. previous calendar month
 * stats, streak with badge tier, and the full workout history.
 */
public class ProgressActivity extends AppCompatActivity {

    private ActivityProgressBinding binding;
    private HistoryAdapter historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProgressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        historyAdapter = new HistoryAdapter(new ArrayList<>());
        binding.recyclerHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerHistory.setAdapter(historyAdapter);

        ProgressViewModel viewModel = new ViewModelProvider(this).get(ProgressViewModel.class);

        viewModel.getTotalWorkouts().observe(this, count ->
                binding.textTotalWorkouts.setText(String.valueOf(count == null ? 0 : count)));

        viewModel.getTotalSets().observe(this, count ->
                binding.textTotalSets.setText(String.valueOf(count == null ? 0 : count)));

        viewModel.getTotalReps().observe(this, count ->
                binding.textTotalReps.setText(String.valueOf(count == null ? 0 : count)));

        viewModel.getTotalCalories().observe(this, calories ->
                binding.textTotalCalories.setText(String.format(Locale.getDefault(), "%.0f kcal", calories == null ? 0 : calories)));

        viewModel.getWeeklySessions().observe(this, sessions ->
                binding.textWeeklyCount.setText((sessions == null ? 0 : sessions.size()) + " workouts"));

        viewModel.getCurrentMonthSessions().observe(this, sessions ->
                binding.textThisMonthCount.setText((sessions == null ? 0 : sessions.size()) + " workouts"));

        viewModel.getPreviousMonthSessions().observe(this, sessions ->
                binding.textLastMonthCount.setText((sessions == null ? 0 : sessions.size()) + " workouts"));

        viewModel.getWorkoutStreak().observe(this, streak ->
                binding.textStreak.setText((streak == null ? 0 : streak) + " days"));

        viewModel.getStreakBadge().observe(this, badge -> {
            if (badge == null) {
                binding.textStreakBadge.setVisibility(View.GONE);
                return;
            }
            binding.textStreakBadge.setVisibility(View.VISIBLE);
            binding.textStreakBadge.setText(badge);

            int color;
            switch (badge) {
                case "Elite": color = Color.parseColor("#8E44AD"); break;
                case "Gold": color = Color.parseColor("#D4A017"); break;
                default: color = Color.parseColor("#9AA5B1"); // Silver
            }
            GradientDrawable background = (GradientDrawable) binding.textStreakBadge.getBackground().mutate();
            background.setColor(color);
        });

        viewModel.getAllSessions().observe(this, sessions -> {
            historyAdapter.submitList(sessions);
            boolean empty = sessions == null || sessions.isEmpty();
            binding.textEmptyHistory.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.recyclerHistory.setVisibility(empty ? View.GONE : View.VISIBLE);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
