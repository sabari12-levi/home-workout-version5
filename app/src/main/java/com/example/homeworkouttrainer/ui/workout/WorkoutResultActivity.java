package com.example.homeworkouttrainer.ui.workout;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.homeworkouttrainer.data.entity.ExerciseType;
import com.example.homeworkouttrainer.databinding.ActivityWorkoutResultBinding;
import com.example.homeworkouttrainer.ui.home.HomeActivity;
import com.example.homeworkouttrainer.utils.NotificationHelper;
import com.example.homeworkouttrainer.utils.RatingCalculator;
import com.example.homeworkouttrainer.utils.SoundHelper;
import com.example.homeworkouttrainer.viewmodel.WorkoutResultViewModel;

import java.util.Locale;

/**
 * Shown right after a workout is finished. Calculates the rating tier and
 * estimated calories based on the exercise's type, displays them, and
 * persists the session to Room.
 */
public class WorkoutResultActivity extends AppCompatActivity {

    public static final String EXTRA_EXERCISE_NAME = "extra_exercise_name";
    public static final String EXTRA_CATEGORY = "extra_category_result";
    public static final String EXTRA_EXERCISE_TYPE = "extra_exercise_type";
    public static final String EXTRA_DURATION_SECONDS = "extra_duration_seconds";
    public static final String EXTRA_TOTAL_SETS = "extra_total_sets";
    public static final String EXTRA_TOTAL_REPS = "extra_total_reps";
    public static final String EXTRA_METRIC_VALUE = "extra_metric_value";
    public static final String EXTRA_STEP_COUNT = "extra_step_count";

    private ActivityWorkoutResultBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String exerciseName = getIntent().getStringExtra(EXTRA_EXERCISE_NAME);
        String category = getIntent().getStringExtra(EXTRA_CATEGORY);
        String exerciseTypeName = getIntent().getStringExtra(EXTRA_EXERCISE_TYPE);
        ExerciseType exerciseType = exerciseTypeName != null ? ExerciseType.valueOf(exerciseTypeName) : ExerciseType.REPS;
        long durationSeconds = getIntent().getLongExtra(EXTRA_DURATION_SECONDS, 0);
        int totalSets = getIntent().getIntExtra(EXTRA_TOTAL_SETS, 0);
        int totalReps = getIntent().getIntExtra(EXTRA_TOTAL_REPS, 0);
        double metricValue = getIntent().getDoubleExtra(EXTRA_METRIC_VALUE, 0.0);
        int stepCount = getIntent().getIntExtra(EXTRA_STEP_COUNT, 0);

        String ratingLabel;
        double calories;

        if (exerciseType == ExerciseType.DURATION) {
            int bestHoldSeconds = (int) metricValue;
            ratingLabel = RatingCalculator.getPlankRatingLabel(bestHoldSeconds);
            calories = RatingCalculator.estimatePlankCalories(bestHoldSeconds);
        } else if (exerciseType == ExerciseType.DISTANCE) {
            ratingLabel = RatingCalculator.getWalkingRatingLabel(metricValue);
            calories = RatingCalculator.estimateWalkingCalories(metricValue);
        } else {
            ratingLabel = RatingCalculator.getRepsRatingLabel(totalReps);
            calories = RatingCalculator.estimateRepsCalories(totalReps, durationSeconds);
        }

        bindResult(exerciseType, exerciseName, ratingLabel, durationSeconds, totalSets, totalReps, metricValue, stepCount, calories);

        WorkoutResultViewModel viewModel = new ViewModelProvider(this).get(WorkoutResultViewModel.class);
        viewModel.saveSession(exerciseName, category, exerciseType.name(), System.currentTimeMillis(),
                durationSeconds, totalSets, totalReps, metricValue, stepCount, calories, ratingLabel);

        SoundHelper.playFinishTone(this);
        NotificationHelper.showWorkoutCompleteNotification(this, exerciseName, ratingLabel);

        binding.buttonBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(WorkoutResultActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void bindResult(ExerciseType type, String exerciseName, String ratingLabel, long durationSeconds,
                             int totalSets, int totalReps, double metricValue, int stepCount, double calories) {
        binding.textExerciseName.setText(exerciseName);
        binding.textRating.setText(ratingLabel);

        long minutes = durationSeconds / 60;
        long seconds = durationSeconds % 60;
        binding.textResultDuration.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
        binding.textResultCalories.setText(String.format(Locale.getDefault(), "%.0f kcal", calories));

        if (type == ExerciseType.DURATION) {
            binding.textLabelStat2.setText("Attempts");
            binding.textResultStat2.setText(String.valueOf(totalSets));
            binding.textLabelStat3.setText("Best Hold");
            int bestHoldSeconds = (int) metricValue;
            binding.textResultStat3.setText(String.format(Locale.getDefault(), "%02d:%02d",
                    bestHoldSeconds / 60, bestHoldSeconds % 60));
        } else if (type == ExerciseType.DISTANCE) {
            binding.textLabelStat2.setText("Steps");
            binding.textResultStat2.setText(String.valueOf(stepCount));
            binding.textLabelStat3.setText("Distance");
            binding.textResultStat3.setText(String.format(Locale.getDefault(), "%.2f km", metricValue));
        } else {
            binding.textLabelStat2.setText("Total Sets");
            binding.textResultStat2.setText(String.valueOf(totalSets));
            binding.textLabelStat3.setText("Total Reps");
            binding.textResultStat3.setText(String.valueOf(totalReps));
        }

        int color;
        switch (ratingLabel) {
            case "Good": color = Color.parseColor("#2E8BFF"); break;
            case "Great": color = Color.parseColor("#3DDC84"); break;
            case "Excellent": color = Color.parseColor("#FFC542"); break;
            case "Beast Mode": color = Color.parseColor("#FF5C5C"); break;
            default: color = Color.parseColor("#9AA5B1");
        }
        GradientDrawable background = (GradientDrawable) binding.textRating.getBackground().mutate();
        background.setColor(color);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
