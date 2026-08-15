package com.example.homeworkouttrainer.ui.workout;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.homeworkouttrainer.R;
import com.example.homeworkouttrainer.data.entity.Exercise;
import com.example.homeworkouttrainer.data.entity.ExerciseType;
import com.example.homeworkouttrainer.data.repository.ExerciseRepository;
import com.example.homeworkouttrainer.databinding.ActivityWorkoutTrackerBinding;
import com.example.homeworkouttrainer.ui.exercise.ExerciseDetailActivity;
import com.example.homeworkouttrainer.utils.SoundHelper;
import com.example.homeworkouttrainer.utils.StepConverter;
import com.example.homeworkouttrainer.viewmodel.WorkoutViewModel;

import java.util.Locale;

/**
 * Lets the user run a live workout. UI and logic branch based on the
 * exercise's type:
 * - REPS: log sets/reps with a rest timer between sets.
 * - DURATION (Plank): start/stop a hold timer across multiple attempts.
 * - DISTANCE (Walking): steps and distance are tracked automatically via
 *   the device's step-counter sensor while the workout is running.
 */
public class WorkoutTrackerActivity extends AppCompatActivity implements SensorEventListener {

    private ActivityWorkoutTrackerBinding binding;
    private WorkoutViewModel viewModel;
    private Exercise exercise;
    private CountDownTimer restTimer;

    // Step-counter sensor state.
    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private Float lastRawStepValue = null;
    private boolean stepSensorRegistered = false;

    private final ActivityResultLauncher<String> activityRecognitionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    registerStepSensor();
                } else {
                    binding.textStepSensorNote.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutTrackerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        int exerciseId = getIntent().getIntExtra(ExerciseDetailActivity.EXTRA_EXERCISE_ID, -1);
        exercise = ExerciseRepository.getById(exerciseId);
        binding.toolbar.setTitle(exercise != null ? exercise.getName() : "Workout");

        viewModel = new ViewModelProvider(this).get(WorkoutViewModel.class);
        observeTimer();

        viewModel.start();

        binding.buttonPauseResume.setOnClickListener(v -> {
            boolean running = Boolean.TRUE.equals(viewModel.getIsRunning().getValue());
            if (running) {
                viewModel.pause();
            } else {
                viewModel.start();
            }
        });

        binding.buttonFinish.setOnClickListener(v -> onFinishClicked());

        ExerciseType type = exercise != null ? exercise.getType() : ExerciseType.REPS;
        if (type == ExerciseType.DURATION) {
            setupHoldSection();
        } else if (type == ExerciseType.DISTANCE) {
            setupDistanceSection();
        } else {
            setupRepsSection();
        }
    }

    private void observeTimer() {
        viewModel.getElapsedSeconds().observe(this, seconds -> {
            long safeSeconds = seconds == null ? 0 : seconds;
            long minutes = safeSeconds / 60;
            long secs = safeSeconds % 60;
            binding.textTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, secs));
        });

        viewModel.getIsRunning().observe(this, running -> {
            boolean isRunning = Boolean.TRUE.equals(running);
            binding.buttonPauseResume.setText(isRunning ? getString(R.string.pause) : getString(R.string.resume));
            binding.buttonPauseResume.setIconResource(isRunning ? R.drawable.ic_pause : R.drawable.ic_play);
        });
    }

    // ---------- REPS ----------

    private void setupRepsSection() {
        binding.sectionReps.setVisibility(View.VISIBLE);
        binding.textLabelStat1.setText(getString(R.string.total_sets));
        binding.textLabelStat2.setText(getString(R.string.total_reps));

        viewModel.getTotalSets().observe(this, sets -> binding.textStat1.setText(String.valueOf(sets == null ? 0 : sets)));
        viewModel.getTotalReps().observe(this, reps -> binding.textStat2.setText(String.valueOf(reps == null ? 0 : reps)));
        viewModel.getSetLog().observe(this, log -> binding.textSetLog.setText(log));

        binding.buttonAddSet.setOnClickListener(v -> onAddSetClicked());
    }

    private void onAddSetClicked() {
        String repsText = binding.editReps.getText() != null ? binding.editReps.getText().toString().trim() : "";

        if (repsText.isEmpty()) {
            binding.inputRepsLayout.setError("Enter how many reps you completed");
            return;
        }

        int reps = Integer.parseInt(repsText);
        if (reps <= 0) {
            binding.inputRepsLayout.setError("Reps must be greater than 0");
            return;
        }

        binding.inputRepsLayout.setError(null);
        viewModel.addSet(reps);
        binding.editReps.setText("");
        SoundHelper.playConfirmTone(this);
        startRestTimer();
    }

    private void startRestTimer() {
        if (exercise == null) return;
        if (restTimer != null) restTimer.cancel();

        int restSeconds = exercise.getRestTimeSeconds();
        if (restSeconds <= 0) return;

        binding.layoutRestTimer.setVisibility(View.VISIBLE);

        restTimer = new CountDownTimer(restSeconds * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.textRestTimer.setText(String.valueOf((millisUntilFinished / 1000) + 1));
            }

            @Override
            public void onFinish() {
                binding.textRestTimer.setText("0");
                binding.layoutRestTimer.setVisibility(View.GONE);
                Toast.makeText(WorkoutTrackerActivity.this, "Rest over — next set!", Toast.LENGTH_SHORT).show();
            }
        }.start();
    }

    // ---------- DURATION (Plank) ----------

    private void setupHoldSection() {
        binding.sectionHold.setVisibility(View.VISIBLE);
        binding.textLabelStat1.setText(getString(R.string.best_hold));
        binding.textLabelStat2.setText(getString(R.string.attempts));

        viewModel.getBestHoldSeconds().observe(this, best -> binding.textStat1.setText(formatSeconds(best == null ? 0 : best)));
        viewModel.getHoldAttempts().observe(this, attempts -> binding.textStat2.setText(String.valueOf(attempts == null ? 0 : attempts)));
        viewModel.getHoldLog().observe(this, log -> binding.textHoldLog.setText(log));

        viewModel.getCurrentHoldSeconds().observe(this, seconds ->
                binding.textHoldTimer.setText(formatSeconds(seconds == null ? 0 : seconds.intValue())));

        viewModel.getIsHolding().observe(this, holding -> {
            boolean isHolding = Boolean.TRUE.equals(holding);
            binding.buttonToggleHold.setText(isHolding ? getString(R.string.stop_hold) : getString(R.string.start_hold));
            binding.buttonToggleHold.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            getResources().getColor(isHolding ? R.color.difficulty_advanced : R.color.accent_green)));
        });

        binding.buttonToggleHold.setOnClickListener(v -> {
            boolean isHolding = Boolean.TRUE.equals(viewModel.getIsHolding().getValue());
            if (isHolding) {
                viewModel.stopHold();
                SoundHelper.playConfirmTone(this);
            } else {
                viewModel.startHold();
            }
        });
    }

    private String formatSeconds(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    // ---------- DISTANCE (Walking, via step counter) ----------

    private void setupDistanceSection() {
        binding.sectionDistance.setVisibility(View.VISIBLE);
        binding.textLabelStat1.setText(getString(R.string.steps_walked));
        binding.textLabelStat2.setText(getString(R.string.distance_covered));

        viewModel.getStepCount().observe(this, steps -> {
            int safeSteps = steps == null ? 0 : steps;
            binding.textStepCount.setText(String.valueOf(safeSteps));
            binding.textStat1.setText(String.valueOf(safeSteps));

            double km = StepConverter.stepsToKilometers(safeSteps);
            double meters = StepConverter.stepsToMeters(safeSteps);
            String distanceText = meters < 1000
                    ? String.format(Locale.getDefault(), "%.0f m", meters)
                    : String.format(Locale.getDefault(), "%.2f km (%.0f m)", km, meters);
            binding.textDistanceLive.setText(distanceText);
            binding.textStat2.setText(String.format(Locale.getDefault(), "%.2f km", km));
        });

        initStepSensor();
    }

    private void initStepSensor() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        stepCounterSensor = sensorManager != null ? sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) : null;

        if (stepCounterSensor == null) {
            binding.textStepSensorNote.setVisibility(View.VISIBLE);
            return;
        }

        if (needsActivityRecognitionPermission()) {
            activityRecognitionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION);
        } else {
            registerStepSensor();
        }
    }

    private boolean needsActivityRecognitionPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false;
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                != PackageManager.PERMISSION_GRANTED;
    }

    private void registerStepSensor() {
        if (sensorManager == null || stepCounterSensor == null || stepSensorRegistered) return;
        sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_NORMAL);
        stepSensorRegistered = true;
        binding.textStepSensorNote.setVisibility(View.GONE);
    }

    private void unregisterStepSensor() {
        if (sensorManager != null && stepSensorRegistered) {
            sensorManager.unregisterListener(this);
            stepSensorRegistered = false;
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_STEP_COUNTER) return;

        float rawValue = event.values[0];
        if (lastRawStepValue != null) {
            int delta = (int) (rawValue - lastRawStepValue);

            // Sanity cap: a single sensor callback legitimately reporting more than
            // ~15 new steps almost never happens at SENSOR_DELAY_NORMAL. A jump that
            // large means the baseline got out of sync (e.g. the OS batched readings
            // after a long gap) — treat it as a re-sync point instead of adding it,
            // so one bad reading can't inflate the count.
            boolean plausible = delta > 0 && delta <= 15;

            if (plausible && Boolean.TRUE.equals(viewModel.getIsRunning().getValue())) {
                viewModel.addSteps(delta);
            }
        }
        lastRawStepValue = rawValue;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed for step counting.
    }

    // ---------- Finish ----------

    private void onFinishClicked() {
        ExerciseType type = exercise != null ? exercise.getType() : ExerciseType.REPS;

        if (type == ExerciseType.DURATION) {
            finishHoldWorkout();
        } else if (type == ExerciseType.DISTANCE) {
            finishDistanceWorkout();
        } else {
            finishRepsWorkout();
        }
    }

    private void finishRepsWorkout() {
        Integer totalSets = viewModel.getTotalSets().getValue();
        if (totalSets == null || totalSets == 0) {
            Toast.makeText(this, "Log at least one set before finishing", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.pause();

        Integer totalReps = viewModel.getTotalReps().getValue();
        Long elapsedSeconds = viewModel.getElapsedSeconds().getValue();

        Intent intent = new Intent(WorkoutTrackerActivity.this, WorkoutResultActivity.class);
        intent.putExtra(WorkoutResultActivity.EXTRA_EXERCISE_NAME, exercise != null ? exercise.getName() : "Workout");
        intent.putExtra(WorkoutResultActivity.EXTRA_CATEGORY, exercise != null ? exercise.getCategory().name() : "");
        intent.putExtra(WorkoutResultActivity.EXTRA_EXERCISE_TYPE, ExerciseType.REPS.name());
        intent.putExtra(WorkoutResultActivity.EXTRA_DURATION_SECONDS, elapsedSeconds == null ? 0 : elapsedSeconds);
        intent.putExtra(WorkoutResultActivity.EXTRA_TOTAL_SETS, totalSets);
        intent.putExtra(WorkoutResultActivity.EXTRA_TOTAL_REPS, totalReps == null ? 0 : totalReps);
        intent.putExtra(WorkoutResultActivity.EXTRA_METRIC_VALUE, 0.0);
        intent.putExtra(WorkoutResultActivity.EXTRA_STEP_COUNT, 0);
        startActivity(intent);
        finish();
    }

    private void finishHoldWorkout() {
        Integer attempts = viewModel.getHoldAttempts().getValue();
        if (attempts == null || attempts == 0) {
            Toast.makeText(this, "Log at least one hold attempt before finishing", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.pause();

        Integer bestHold = viewModel.getBestHoldSeconds().getValue();
        Long elapsedSeconds = viewModel.getElapsedSeconds().getValue();

        Intent intent = new Intent(WorkoutTrackerActivity.this, WorkoutResultActivity.class);
        intent.putExtra(WorkoutResultActivity.EXTRA_EXERCISE_NAME, exercise != null ? exercise.getName() : "Workout");
        intent.putExtra(WorkoutResultActivity.EXTRA_CATEGORY, exercise != null ? exercise.getCategory().name() : "");
        intent.putExtra(WorkoutResultActivity.EXTRA_EXERCISE_TYPE, ExerciseType.DURATION.name());
        intent.putExtra(WorkoutResultActivity.EXTRA_DURATION_SECONDS, elapsedSeconds == null ? 0 : elapsedSeconds);
        intent.putExtra(WorkoutResultActivity.EXTRA_TOTAL_SETS, attempts);
        intent.putExtra(WorkoutResultActivity.EXTRA_TOTAL_REPS, 0);
        intent.putExtra(WorkoutResultActivity.EXTRA_METRIC_VALUE, bestHold == null ? 0.0 : bestHold.doubleValue());
        intent.putExtra(WorkoutResultActivity.EXTRA_STEP_COUNT, 0);
        startActivity(intent);
        finish();
    }

    private void finishDistanceWorkout() {
        Integer steps = viewModel.getStepCount().getValue();
        if (steps == null || steps <= 0) {
            Toast.makeText(this, "No steps detected yet — keep walking a bit before finishing", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.pause();
        unregisterStepSensor();

        Long elapsedSeconds = viewModel.getElapsedSeconds().getValue();
        double km = StepConverter.stepsToKilometers(steps);

        Intent intent = new Intent(WorkoutTrackerActivity.this, WorkoutResultActivity.class);
        intent.putExtra(WorkoutResultActivity.EXTRA_EXERCISE_NAME, exercise != null ? exercise.getName() : "Workout");
        intent.putExtra(WorkoutResultActivity.EXTRA_CATEGORY, exercise != null ? exercise.getCategory().name() : "");
        intent.putExtra(WorkoutResultActivity.EXTRA_EXERCISE_TYPE, ExerciseType.DISTANCE.name());
        intent.putExtra(WorkoutResultActivity.EXTRA_DURATION_SECONDS, elapsedSeconds == null ? 0 : elapsedSeconds);
        intent.putExtra(WorkoutResultActivity.EXTRA_TOTAL_SETS, 0);
        intent.putExtra(WorkoutResultActivity.EXTRA_TOTAL_REPS, 0);
        intent.putExtra(WorkoutResultActivity.EXTRA_METRIC_VALUE, km);
        intent.putExtra(WorkoutResultActivity.EXTRA_STEP_COUNT, steps);
        startActivity(intent);
        finish();
    }

    // NOTE: the step-counter sensor is intentionally NOT unregistered/re-registered
    // in onPause()/onResume(). Those fire on every screen lock, brief backgrounding,
    // or system dialog — all of which happen constantly during a real walk with the
    // phone in a pocket. Tearing down and rebuilding the sensor baseline on each of
    // those caused both missed steps (right after re-registering) and occasional
    // inflated jumps (a batched reading landing on a stale baseline). Keeping the
    // listener registered for the whole life of this screen — exactly like other
    // fitness-tracking apps do — and gating counting purely on the user's own
    // Pause/Resume button (isRunning) fixes both.

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (restTimer != null) restTimer.cancel();
        unregisterStepSensor();
        binding = null;
    }
}
