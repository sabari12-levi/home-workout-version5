package com.example.homeworkouttrainer.ui.exercise;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.homeworkouttrainer.R;
import com.example.homeworkouttrainer.data.entity.Exercise;
import com.example.homeworkouttrainer.data.entity.ExerciseType;
import com.example.homeworkouttrainer.data.repository.ExerciseRepository;
import com.example.homeworkouttrainer.databinding.ActivityExerciseDetailBinding;
import com.example.homeworkouttrainer.ui.workout.WorkoutTrackerActivity;
import com.example.homeworkouttrainer.viewmodel.ExerciseDetailViewModel;

import java.util.Locale;

/**
 * Shows every detail of a single exercise, including this exercise's
 * personal best read live from Room. From here the user starts a tracked
 * workout.
 */
public class ExerciseDetailActivity extends AppCompatActivity {

    public static final String EXTRA_EXERCISE_ID = "extra_exercise_id";

    private ActivityExerciseDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExerciseDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        int exerciseId = getIntent().getIntExtra(EXTRA_EXERCISE_ID, -1);
        Exercise exercise = ExerciseRepository.getById(exerciseId);

        if (exercise == null) {
            finish();
            return;
        }

        bindExercise(exercise);
        observePersonalBest(exercise);
    }

    private void bindExercise(Exercise exercise) {
        binding.toolbar.setTitle(exercise.getName());
        binding.imageExercise.setImageResource(exercise.getImageResId());
        binding.textName.setText(exercise.getName());
        binding.textDifficulty.setText(exercise.getDifficulty());
        binding.textDescription.setText(exercise.getDescription());
        binding.textMuscles.setText(exercise.getActiveMuscles());

        if (exercise.getType() == ExerciseType.DURATION) {
            binding.textLabelStat1.setText("Target");
            binding.textSets.setText("Hold");
            binding.textLabelStat2.setText("Attempts");
            binding.textReps.setText(String.valueOf(exercise.getRecommendedSets()));
            binding.textLabelStat3.setText("Rest");
            binding.textRest.setText(exercise.getRestTimeSeconds() + "s");
        } else if (exercise.getType() == ExerciseType.DISTANCE) {
            binding.textLabelStat1.setText("Type");
            binding.textSets.setText("Cardio");
            binding.textLabelStat2.setText("Tracking");
            binding.textReps.setText("Auto (steps)");
            binding.textLabelStat3.setText("Rest");
            binding.textRest.setText("As needed");
        } else {
            binding.textLabelStat1.setText(getString(R.string.label_sets));
            binding.textSets.setText(String.valueOf(exercise.getRecommendedSets()));
            binding.textLabelStat2.setText(getString(R.string.label_reps));
            binding.textReps.setText(String.valueOf(exercise.getRecommendedReps()));
            binding.textLabelStat3.setText(getString(R.string.label_rest));
            binding.textRest.setText(exercise.getRestTimeSeconds() + "s");
        }

        binding.textInstructions.setText(joinNumbered(exercise.getInstructions()));
        binding.textMistakes.setText(joinBulleted(exercise.getCommonMistakes()));
        binding.textSafety.setText(joinBulleted(exercise.getSafetyTips()));

        binding.buttonWatchVideo.setOnClickListener(v -> {
            if (binding.webViewTutorial.getVisibility() == View.VISIBLE) {
                binding.webViewTutorial.setVisibility(View.GONE);
                return;
            }
            binding.webViewTutorial.getSettings().setJavaScriptEnabled(true);
            binding.webViewTutorial.setWebViewClient(new android.webkit.WebViewClient());
            binding.webViewTutorial.loadUrl(exercise.getVideoUrl());
            binding.webViewTutorial.setVisibility(View.VISIBLE);
        });

        binding.buttonStartWorkout.setOnClickListener(v -> {
            Intent intent = new Intent(ExerciseDetailActivity.this, WorkoutTrackerActivity.class);
            intent.putExtra(EXTRA_EXERCISE_ID, exercise.getId());
            startActivity(intent);
        });
    }

    private void observePersonalBest(Exercise exercise) {
        ExerciseDetailViewModel viewModel = new ViewModelProvider(this).get(ExerciseDetailViewModel.class);

        if (exercise.getType() == ExerciseType.REPS) {
            viewModel.getPersonalBestReps(exercise.getName()).observe(this, best -> {
                if (best != null && best > 0) {
                    showPersonalBest(best + " reps in a single session");
                }
            });
        } else if (exercise.getType() == ExerciseType.DURATION) {
            viewModel.getPersonalBestMetric(exercise.getName()).observe(this, best -> {
                if (best != null && best > 0) {
                    int seconds = best.intValue();
                    showPersonalBest(String.format(Locale.getDefault(), "%02d:%02d held", seconds / 60, seconds % 60));
                }
            });
        } else if (exercise.getType() == ExerciseType.DISTANCE) {
            viewModel.getPersonalBestMetric(exercise.getName()).observe(this, best -> {
                if (best != null && best > 0) {
                    showPersonalBest(String.format(Locale.getDefault(), "%.2f km in one session", best));
                }
            });
        }
    }

    private void showPersonalBest(String text) {
        binding.textPersonalBestSection.setVisibility(View.VISIBLE);
        binding.textPersonalBest.setVisibility(View.VISIBLE);
        binding.textPersonalBest.setText(text);
    }

    private String joinNumbered(String[] lines) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            sb.append(i + 1).append(". ").append(lines[i]);
            if (i < lines.length - 1) sb.append("\n\n");
        }
        return sb.toString();
    }

    private String joinBulleted(String[] lines) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            sb.append("\u2022 ").append(lines[i]);
            if (i < lines.length - 1) sb.append("\n\n");
        }
        return sb.toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
