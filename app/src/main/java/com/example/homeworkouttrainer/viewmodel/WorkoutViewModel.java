package com.example.homeworkouttrainer.viewmodel;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * Holds the live state of an in-progress workout: the overall timer, plus
 * type-specific progress — logged sets/reps, plank hold attempts, or
 * walking step count. Kept in a ViewModel so state survives rotation.
 *
 * Step counting itself happens in the Activity (it needs a SensorManager
 * tied to the Activity lifecycle) — this ViewModel just holds the running
 * total so it isn't lost on rotation.
 */
public class WorkoutViewModel extends ViewModel {

    // Overall workout timer (used by all exercise types).
    private final MutableLiveData<Long> elapsedSeconds = new MutableLiveData<>(0L);
    private final MutableLiveData<Boolean> isRunning = new MutableLiveData<>(false);

    // REPS type.
    private final MutableLiveData<Integer> totalSets = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> totalReps = new MutableLiveData<>(0);
    private final MutableLiveData<String> setLog = new MutableLiveData<>("");

    // DURATION type (Plank).
    private final MutableLiveData<Boolean> isHolding = new MutableLiveData<>(false);
    private final MutableLiveData<Long> currentHoldSeconds = new MutableLiveData<>(0L);
    private final MutableLiveData<Integer> bestHoldSeconds = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> holdAttempts = new MutableLiveData<>(0);
    private final MutableLiveData<String> holdLog = new MutableLiveData<>("");

    // DISTANCE type (Walking) — driven by the device's step counter sensor.
    private final MutableLiveData<Integer> stepCount = new MutableLiveData<>(0);

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            Long current = elapsedSeconds.getValue();
            elapsedSeconds.setValue((current == null ? 0 : current) + 1);
            handler.postDelayed(this, 1000);
        }
    };

    private final Runnable holdTicker = new Runnable() {
        @Override
        public void run() {
            Long current = currentHoldSeconds.getValue();
            currentHoldSeconds.setValue((current == null ? 0 : current) + 1);
            handler.postDelayed(this, 1000);
        }
    };

    public LiveData<Long> getElapsedSeconds() { return elapsedSeconds; }
    public LiveData<Boolean> getIsRunning() { return isRunning; }
    public LiveData<Integer> getTotalSets() { return totalSets; }
    public LiveData<Integer> getTotalReps() { return totalReps; }
    public LiveData<String> getSetLog() { return setLog; }
    public LiveData<Boolean> getIsHolding() { return isHolding; }
    public LiveData<Long> getCurrentHoldSeconds() { return currentHoldSeconds; }
    public LiveData<Integer> getBestHoldSeconds() { return bestHoldSeconds; }
    public LiveData<Integer> getHoldAttempts() { return holdAttempts; }
    public LiveData<String> getHoldLog() { return holdLog; }
    public LiveData<Integer> getStepCount() { return stepCount; }

    public void start() {
        if (Boolean.TRUE.equals(isRunning.getValue())) return;
        isRunning.setValue(true);
        handler.postDelayed(ticker, 1000);
    }

    public void pause() {
        isRunning.setValue(false);
        handler.removeCallbacks(ticker);
    }

    // ---------- REPS ----------

    public void addSet(int reps) {
        int newSetCount = (totalSets.getValue() == null ? 0 : totalSets.getValue()) + 1;
        int newRepCount = (totalReps.getValue() == null ? 0 : totalReps.getValue()) + reps;
        totalSets.setValue(newSetCount);
        totalReps.setValue(newRepCount);

        String previousLog = setLog.getValue() == null ? "" : setLog.getValue();
        String newLine = "Set " + newSetCount + ":  " + reps + " reps";
        setLog.setValue(previousLog.isEmpty() ? newLine : previousLog + "\n" + newLine);
    }

    // ---------- DURATION (Plank) ----------

    public void startHold() {
        if (Boolean.TRUE.equals(isHolding.getValue())) return;
        isHolding.setValue(true);
        currentHoldSeconds.setValue(0L);
        handler.postDelayed(holdTicker, 1000);
    }

    public void stopHold() {
        if (!Boolean.TRUE.equals(isHolding.getValue())) return;
        isHolding.setValue(false);
        handler.removeCallbacks(holdTicker);

        long thisHold = currentHoldSeconds.getValue() == null ? 0 : currentHoldSeconds.getValue();
        int previousBest = bestHoldSeconds.getValue() == null ? 0 : bestHoldSeconds.getValue();
        if (thisHold > previousBest) {
            bestHoldSeconds.setValue((int) thisHold);
        }

        int newAttemptCount = (holdAttempts.getValue() == null ? 0 : holdAttempts.getValue()) + 1;
        holdAttempts.setValue(newAttemptCount);

        String previousLog = holdLog.getValue() == null ? "" : holdLog.getValue();
        String newLine = "Attempt " + newAttemptCount + ":  " + formatSeconds(thisHold);
        holdLog.setValue(previousLog.isEmpty() ? newLine : previousLog + "\n" + newLine);
    }

    private String formatSeconds(long totalSeconds) {
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format(java.util.Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    // ---------- DISTANCE (Walking, via step counter) ----------

    // Called by the Activity's sensor listener with the number of NEW steps
    // detected since the last reading (only while the workout is running).
    public void addSteps(int newSteps) {
        if (newSteps <= 0) return;
        int current = stepCount.getValue() == null ? 0 : stepCount.getValue();
        stepCount.setValue(current + newSteps);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        handler.removeCallbacks(ticker);
        handler.removeCallbacks(holdTicker);
    }
}
