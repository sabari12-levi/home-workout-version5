package com.example.homeworkouttrainer.ui.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.homeworkouttrainer.data.entity.Category;
import com.example.homeworkouttrainer.databinding.ActivityHomeBinding;
import com.example.homeworkouttrainer.ui.exercise.ExerciseListActivity;
import com.example.homeworkouttrainer.ui.history.WorkoutHistoryActivity;
import com.example.homeworkouttrainer.ui.plan.WeeklyPlanActivity;
import com.example.homeworkouttrainer.ui.progress.ProgressActivity;
import com.example.homeworkouttrainer.ui.settings.SettingsActivity;

/**
 * HomeActivity is the app's main hub, with six navigation cards.
 */
public class HomeActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY = "extra_category";

    private ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.cardWithoutEquipment.setOnClickListener(v -> openExerciseList(Category.WITHOUT_EQUIPMENT));
        binding.cardWithEquipment.setOnClickListener(v -> openExerciseList(Category.WITH_EQUIPMENT));

        binding.cardProgress.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProgressActivity.class)));

        binding.cardHistory.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, WorkoutHistoryActivity.class)));

        binding.cardWeeklyPlan.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, WeeklyPlanActivity.class)));

        binding.cardSettings.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, SettingsActivity.class)));
    }

    private void openExerciseList(Category category) {
        Intent intent = new Intent(HomeActivity.this, ExerciseListActivity.class);
        intent.putExtra(EXTRA_CATEGORY, category.name());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
